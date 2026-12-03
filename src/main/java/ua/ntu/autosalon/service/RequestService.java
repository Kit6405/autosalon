package ua.ntu.autosalon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.ntu.autosalon.dao.CarDao;
import ua.ntu.autosalon.dao.RequestDao;
import ua.ntu.autosalon.exception.*;
import ua.ntu.autosalon.model.*;
import ua.ntu.autosalon.util.DateUtil;
import ua.ntu.autosalon.util.Tx;
import ua.ntu.autosalon.util.Validator;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Client requests (test drive / purchase) and their processing by managers. */
public class RequestService {
    private static final Logger log = LoggerFactory.getLogger(RequestService.class);
    static final LocalTime OPEN_FROM = LocalTime.of(9, 0);
    static final LocalTime LAST_START = LocalTime.of(17, 0);
    static final int MAX_DAYS_AHEAD = 30;

    private final RequestDao requests;
    private final CarDao cars;
    private final Tx tx;
    private final Clock clock;

    public RequestService(RequestDao requests, CarDao cars, Tx tx, Clock clock) {
        this.requests = requests;
        this.cars = cars;
        this.tx = tx;
        this.clock = clock;
    }

    // ---- queries --------------------------------------------------------------------------------

    public CarRequest get(long id) {
        return requests.findById(id).orElseThrow(() -> new NotFoundException("Заявку не знайдено"));
    }

    /** A client may only see his own request; staff may see any. */
    public CarRequest getFor(User actor, long id) {
        CarRequest r = get(id);
        if (!actor.isStaff() && !r.getClient().getId().equals(actor.getId())) {
            throw new AccessDeniedException("Це не ваша заявка");
        }
        return r;
    }

    public List<CarRequest> forClient(long clientId) {
        return requests.findByClient(clientId);
    }

    public List<CarRequest> search(RequestStatus status, RequestType type) {
        return requests.search(status, type);
    }

    // ---- client operations ----------------------------------------------------------------------

    public CarRequest create(User client, long carId, RequestType type, LocalDateTime preferredAt, String comment) {
        if (client.getRole() != Role.CLIENT) {
            throw new AccessDeniedException("Заявки можуть подавати лише клієнти");
        }
        Validator v = new Validator();
        v.check(type != null, "type", "Оберіть тип заявки.");
        v.maxLength("comment", comment, 500, "Коментар надто довгий (максимум 500 символів).");
        if (type == RequestType.TEST_DRIVE) {
            validateTestDriveTime(v, preferredAt);
        }
        v.throwIfAny();

        Car car = cars.findById(carId).orElseThrow(() -> new NotFoundException("Автомобіль не знайдено"));
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException("Цей автомобіль наразі недоступний для заявок.");
        }
        if (requests.hasActiveRequest(client.getId(), carId, type)) {
            throw new BusinessRuleException("У вас уже є активна заявка такого типу на цей автомобіль.");
        }
        if (type == RequestType.TEST_DRIVE) {
            LocalDateTime t = preferredAt;
            int conflicts = requests.countTestDrivesBetween(carId,
                    DateUtil.toDate(t.minusHours(1)), DateUtil.toDate(t.plusHours(1)));
            if (conflicts > 0) {
                throw new BusinessRuleException("На цей час автомобіль уже заброньовано для тест-драйву. Оберіть інший час.");
            }
        }
        CarRequest r = new CarRequest();
        r.setClient(client);
        r.setCar(car);
        r.setType(type);
        r.setPreferredAt(type == RequestType.TEST_DRIVE ? DateUtil.toDate(preferredAt) : null);
        r.setComment(comment == null || comment.isBlank() ? null : comment.trim());
        r.setId(requests.insert(r));
        log.info("Request created: id={}, type={}, car={}", r.getId(), type, carId);
        return r;
    }

    private void validateTestDriveTime(Validator v, LocalDateTime t) {
        if (t == null) {
            v.check(false, "preferredAt", "Вкажіть бажані дату й час тест-драйву.");
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        v.check(!t.isBefore(now.plusHours(2)), "preferredAt", "Тест-драйв можна замовити не раніше ніж за 2 години.");
        v.check(!t.isAfter(now.plusDays(MAX_DAYS_AHEAD)), "preferredAt",
                "Тест-драйв можна замовити не далі ніж на " + MAX_DAYS_AHEAD + " днів уперед.");
        LocalTime time = t.toLocalTime();
        v.check(!time.isBefore(OPEN_FROM) && !time.isAfter(LAST_START), "preferredAt",
                "Тест-драйви проводяться з 09:00 до 18:00 (останній старт о 17:00).");
    }

    // ---- processing -----------------------------------------------------------------------------

    /** Client cancels his own request; staff may cancel any open request. */
    public void cancel(User actor, long requestId) {
        apply(actor, requestId, RequestAction.CANCEL, null);
    }

    public void apply(User actor, long requestId, RequestAction action, String comment) {
        if (comment != null && comment.length() > 500) {
            throw new ValidationException("comment", "Коментар надто довгий (максимум 500 символів).");
        }
        String note = comment == null || comment.isBlank() ? null : comment.trim();
        if (action == RequestAction.REJECT && note == null) {
            throw new ValidationException("comment", "Вкажіть причину відхилення.");
        }
        tx.execute(c -> {
            CarRequest r = requests.findByIdForUpdate(c, requestId)
                    .orElseThrow(() -> new NotFoundException("Заявку не знайдено"));
            authorize(actor, r, action);
            RequestStatus target = action.getTarget();
            if (!r.getStatus().canTransitionTo(target)) {
                throw new BusinessRuleException("Неможливо змінити статус «" + r.getStatus().getLabel()
                        + "» на «" + target.getLabel() + "».");
            }
            if (action == RequestAction.COMPLETE && r.getType() != RequestType.TEST_DRIVE) {
                throw new BusinessRuleException("Заявку на купівлю завершує оформлення угоди.");
            }
            // the first staff member who touches a request becomes its responsible manager
            Long managerId = (action == RequestAction.TAKE || (actor.isStaff() && r.getManager() == null))
                    ? actor.getId() : null;
            long carId = r.getCar().getId();
            if (r.getType() == RequestType.PURCHASE) {
                if (action == RequestAction.APPROVE) {
                    Car car = cars.findByIdForUpdate(c, carId)
                            .orElseThrow(() -> new NotFoundException("Автомобіль не знайдено"));
                    if (car.getStatus() != CarStatus.AVAILABLE) {
                        throw new BusinessRuleException("Автомобіль уже зарезервовано або продано.");
                    }
                    cars.updateStatus(c, carId, CarStatus.RESERVED);
                } else if (r.getStatus() == RequestStatus.APPROVED && action == RequestAction.CANCEL) {
                    cars.updateStatus(c, carId, CarStatus.AVAILABLE); // release the reservation
                }
            }
            requests.updateProcessing(c, requestId, target, managerId, note);
            log.info("Request id={} {} -> {} by user id={}", requestId, r.getStatus(), target, actor.getId());
            return null;
        });
    }

    private static void authorize(User actor, CarRequest r, RequestAction action) {
        if (actor.getRole() == Role.CLIENT) {
            if (action != RequestAction.CANCEL || !r.getClient().getId().equals(actor.getId())) {
                throw new AccessDeniedException("Клієнт може лише скасувати власну заявку");
            }
            return;
        }
        if (r.getManager() != null && !r.getManager().getId().equals(actor.getId())
                && actor.getRole() != Role.ADMIN && action != RequestAction.TAKE) {
            throw new AccessDeniedException("Цю заявку веде інший менеджер");
        }
    }
}
