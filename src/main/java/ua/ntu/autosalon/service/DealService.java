package ua.ntu.autosalon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.ntu.autosalon.dao.CarDao;
import ua.ntu.autosalon.dao.DealDao;
import ua.ntu.autosalon.dao.RequestDao;
import ua.ntu.autosalon.exception.*;
import ua.ntu.autosalon.model.*;
import ua.ntu.autosalon.util.DateUtil;
import ua.ntu.autosalon.util.Tx;
import ua.ntu.autosalon.util.Validator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Registration of deals. The whole operation runs in one transaction. */
public class DealService {
    private static final Logger log = LoggerFactory.getLogger(DealService.class);
    private static final BigDecimal MAX_PRICE = new BigDecimal("10000000");

    private final DealDao deals;
    private final RequestDao requests;
    private final CarDao cars;
    private final Tx tx;
    private final Clock clock;

    public DealService(DealDao deals, RequestDao requests, CarDao cars, Tx tx, Clock clock) {
        this.deals = deals;
        this.requests = requests;
        this.cars = cars;
        this.tx = tx;
        this.clock = clock;
    }

    public List<Deal> findBetween(LocalDate from, LocalDate to) {
        return deals.findBetween(DateUtil.toSqlDate(from), DateUtil.toSqlDate(to));
    }

    public java.util.Optional<Deal> findByRequest(long requestId) {
        return deals.findByRequestId(requestId);
    }

    public Deal get(long id) {
        return deals.findById(id).orElseThrow(() -> new NotFoundException("Угоду не знайдено"));
    }

    /**
     * Creates a deal for an approved purchase request: stores the deal, marks the car SOLD, completes
     * the request and rejects other open requests for this car. Returns the id of the new deal.
     */
    public long create(User actor, long requestId, BigDecimal finalPrice, PaymentMethod payment,
                       LocalDate dealDate, String note) {
        if (!actor.isStaff()) {
            throw new AccessDeniedException("Угоди оформлює лише персонал");
        }
        LocalDate today = LocalDate.now(clock);
        Validator v = new Validator();
        v.check(finalPrice != null && finalPrice.signum() > 0 && finalPrice.compareTo(MAX_PRICE) <= 0,
                "finalPrice", "Вкажіть остаточну ціну більшу за 0.");
        v.check(payment != null, "paymentMethod", "Оберіть спосіб оплати.");
        v.check(dealDate != null && !dealDate.isAfter(today) && !dealDate.isBefore(today.minusYears(1)),
                "dealDate", "Дата угоди не може бути в майбутньому або старшою за рік.");
        v.maxLength("note", note, 500, "Примітка надто довга (максимум 500 символів).");
        v.throwIfAny();

        return tx.execute(c -> {
            CarRequest r = requests.findByIdForUpdate(c, requestId)
                    .orElseThrow(() -> new NotFoundException("Заявку не знайдено"));
            if (r.getType() != RequestType.PURCHASE || r.getStatus() != RequestStatus.APPROVED) {
                throw new BusinessRuleException("Угоду можна оформити лише для підтвердженої заявки на купівлю.");
            }
            if (r.getManager() != null && !r.getManager().getId().equals(actor.getId())
                    && actor.getRole() != Role.ADMIN) {
                throw new AccessDeniedException("Цю заявку веде інший менеджер");
            }
            long carId = r.getCar().getId();
            Car car = cars.findByIdForUpdate(c, carId)
                    .orElseThrow(() -> new NotFoundException("Автомобіль не знайдено"));
            if (car.getStatus() != CarStatus.RESERVED) {
                throw new BusinessRuleException("Автомобіль має бути зарезервованим за цією заявкою.");
            }
            Deal d = new Deal();
            d.setRequest(r);
            d.setFinalPrice(finalPrice);
            d.setPaymentMethod(payment);
            d.setDealDate(DateUtil.toSqlDate(dealDate));
            d.setNote(note == null || note.isBlank() ? null : note.trim());
            long dealId = deals.insert(c, d);

            cars.updateStatus(c, carId, CarStatus.SOLD);
            requests.updateProcessing(c, requestId, RequestStatus.COMPLETED, null, "Угоду укладено.");
            int rejected = requests.rejectOtherOpenRequests(c, carId, requestId, "Автомобіль продано.");
            log.info("Deal id={} created for request id={}, car id={}, other requests rejected: {}",
                    dealId, requestId, carId, rejected);
            return dealId;
        });
    }
}
