package ua.ntu.autosalon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.ntu.autosalon.dao.CarDao;
import ua.ntu.autosalon.dao.TrimDao;
import ua.ntu.autosalon.exception.*;
import ua.ntu.autosalon.model.*;
import ua.ntu.autosalon.util.Validator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Year;
import java.util.List;

/** Car catalog: search for everybody, CRUD for staff. */
public class CarService {
    private static final Logger log = LoggerFactory.getLogger(CarService.class);
    private static final BigDecimal MAX_PRICE = new BigDecimal("10000000");

    private final CarDao cars;
    private final TrimDao trims;
    private final Clock clock;

    public CarService(CarDao cars, TrimDao trims, Clock clock) {
        this.cars = cars;
        this.trims = trims;
        this.clock = clock;
    }

    /** Public catalog: only cars that are in stock. */
    public Page<Car> searchPublic(CarFilter filter) {
        filter.setStatus(CarStatus.AVAILABLE);
        return cars.search(filter);
    }

    /** Staff catalog: every status. */
    public Page<Car> searchAll(CarFilter filter) {
        return cars.search(filter);
    }

    public List<Car> latest(int limit) {
        return cars.findLatestAvailable(limit);
    }

    public Car get(long id) {
        return cars.findById(id).orElseThrow(() -> new NotFoundException("Автомобіль не знайдено"));
    }

    /** Creates (car.id == null) or updates a car after validation. */
    public Car save(Car car, Long trimId) {
        int maxYear = Year.now(clock).getValue() + 1;
        Validator v = new Validator();
        v.check(trimId != null, "trimId", "Оберіть комплектацію.");
        v.check(Validator.isVin(car.getVin()), "vin",
                "VIN має складатися з 17 символів (великі латинські літери, крім I, O, Q, та цифри).");
        v.check(car.getProductionYear() >= 1990 && car.getProductionYear() <= maxYear, "year",
                "Рік випуску має бути від 1990 до " + maxYear + ".");
        v.required("color", car.getColor(), "Вкажіть колір.");
        v.maxLength("color", car.getColor(), 30, "Назва кольору надто довга.");
        v.check(car.getMileage() >= 0 && car.getMileage() <= 1_000_000, "mileage",
                "Пробіг має бути від 0 до 1 000 000 км.");
        v.check(car.getPrice() != null && car.getPrice().signum() > 0 && car.getPrice().compareTo(MAX_PRICE) <= 0,
                "price", "Вкажіть ціну більшу за 0 і не більшу за 10 000 000.");
        v.check(car.getStatus() != null, "status", "Оберіть статус.");
        v.check(isSafeImageUrl(car.getImageUrl()), "imageUrl",
                "Посилання на фото має починатися з https://, http:// або /img/.");
        v.maxLength("imageUrl", car.getImageUrl(), 255, "Посилання надто довге.");
        v.maxLength("description", car.getDescription(), 2000, "Опис надто довгий (максимум 2000 символів).");
        v.throwIfAny();

        car.setTrim(trims.findById(trimId)
                .orElseThrow(() -> new ValidationException("trimId", "Комплектацію не знайдено.")));
        car.setVin(car.getVin().trim());
        long excludeId = car.getId() == null ? 0 : car.getId();
        if (cars.vinExists(car.getVin(), excludeId)) {
            throw new ValidationException("vin", "Автомобіль з таким VIN уже є в базі.");
        }
        try {
            if (car.getId() == null) {
                car.setId(cars.insert(car));
                log.info("Car created: id={}", car.getId());
            } else {
                Car existing = get(car.getId());
                if (existing.getStatus() == CarStatus.SOLD && car.getStatus() != CarStatus.SOLD) {
                    throw new BusinessRuleException("Статус проданого автомобіля змінювати не можна.");
                }
                if (existing.getStatus() != CarStatus.SOLD && car.getStatus() == CarStatus.SOLD) {
                    throw new BusinessRuleException("Статус «Продано» встановлюється лише при оформленні угоди.");
                }
                cars.update(car);
                log.info("Car updated: id={}", car.getId());
            }
        } catch (DuplicateEntryException e) {
            throw new ValidationException("vin", "Автомобіль з таким VIN уже є в базі.");
        }
        return car;
    }

    public void delete(long id) {
        try {
            cars.delete(id);
            log.info("Car deleted: id={}", id);
        } catch (ReferenceException e) {
            throw new BusinessRuleException(
                    "Неможливо видалити автомобіль, для якого є заявки або угоди.");
        }
    }

    static boolean isSafeImageUrl(String url) {
        if (url == null || url.isBlank()) {
            return true;
        }
        String u = url.trim().toLowerCase();
        return u.startsWith("https://") || u.startsWith("http://") || u.startsWith("/img/");
    }
}
