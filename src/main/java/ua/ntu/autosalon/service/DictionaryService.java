package ua.ntu.autosalon.service;

import ua.ntu.autosalon.dao.BrandDao;
import ua.ntu.autosalon.dao.ModelDao;
import ua.ntu.autosalon.dao.TrimDao;
import ua.ntu.autosalon.exception.*;
import ua.ntu.autosalon.model.*;
import ua.ntu.autosalon.util.Validator;

import java.math.BigDecimal;
import java.util.List;

/** Reference data: brands, models and trim levels (administrator). */
public class DictionaryService {
    private static final String IN_USE = "Неможливо видалити: є пов'язані записи.";

    private final BrandDao brands;
    private final ModelDao models;
    private final TrimDao trims;

    public DictionaryService(BrandDao brands, ModelDao models, TrimDao trims) {
        this.brands = brands;
        this.models = models;
        this.trims = trims;
    }

    // ---- brands ---------------------------------------------------------------------------------

    public List<Brand> brands() { return brands.findAll(); }

    public Brand brand(long id) {
        return brands.findById(id).orElseThrow(() -> new NotFoundException("Марку не знайдено"));
    }

    public void saveBrand(Long id, String name, String country) {
        Validator v = new Validator();
        v.required("name", name, "Вкажіть назву марки.");
        v.maxLength("name", name, 50, "Назва надто довга (максимум 50 символів).");
        v.required("country", country, "Вкажіть країну.");
        v.maxLength("country", country, 50, "Назва країни надто довга.");
        v.throwIfAny();
        Brand b = new Brand();
        b.setId(id);
        b.setName(name.trim());
        b.setCountry(country.trim());
        try {
            if (id == null) {
                brands.insert(b);
            } else {
                brand(id);
                brands.update(b);
            }
        } catch (DuplicateEntryException e) {
            throw new ValidationException("name", "Марка з такою назвою вже існує.");
        }
    }

    public void deleteBrand(long id) {
        try {
            brands.delete(id);
        } catch (ReferenceException e) {
            throw new BusinessRuleException(IN_USE + " Спочатку видаліть моделі цієї марки.");
        }
    }

    // ---- models ---------------------------------------------------------------------------------

    public List<CarModel> models() { return models.findAll(); }

    public CarModel model(long id) {
        return models.findById(id).orElseThrow(() -> new NotFoundException("Модель не знайдено"));
    }

    public void saveModel(Long id, Long brandId, String name, BodyType bodyType) {
        Validator v = new Validator();
        v.check(brandId != null, "brandId", "Оберіть марку.");
        v.required("name", name, "Вкажіть назву моделі.");
        v.maxLength("name", name, 50, "Назва надто довга (максимум 50 символів).");
        v.check(bodyType != null, "bodyType", "Оберіть тип кузова.");
        v.throwIfAny();
        CarModel m = new CarModel();
        m.setId(id);
        m.setBrand(brand(brandId));
        m.setName(name.trim());
        m.setBodyType(bodyType);
        try {
            if (id == null) {
                models.insert(m);
            } else {
                model(id);
                models.update(m);
            }
        } catch (DuplicateEntryException e) {
            throw new ValidationException("name", "У цієї марки вже є модель з такою назвою.");
        }
    }

    public void deleteModel(long id) {
        try {
            models.delete(id);
        } catch (ReferenceException e) {
            throw new BusinessRuleException(IN_USE + " Спочатку видаліть комплектації цієї моделі.");
        }
    }

    // ---- trims ----------------------------------------------------------------------------------

    public List<Trim> trims() { return trims.findAll(); }

    public Trim trim(long id) {
        return trims.findById(id).orElseThrow(() -> new NotFoundException("Комплектацію не знайдено"));
    }

    public void saveTrim(Long id, Long modelId, String name, BigDecimal engineVolume, Integer powerHp,
                         FuelType fuel, Transmission transmission, DriveType drive, String equipment) {
        Validator v = new Validator();
        v.check(modelId != null, "modelId", "Оберіть модель.");
        v.required("name", name, "Вкажіть назву комплектації.");
        v.maxLength("name", name, 60, "Назва надто довга (максимум 60 символів).");
        v.check(fuel != null, "fuelType", "Оберіть тип пального.");
        if (fuel != FuelType.ELECTRIC) {
            v.check(engineVolume != null && engineVolume.signum() > 0
                    && engineVolume.compareTo(new BigDecimal("10")) < 0, "engineVolume",
                    "Вкажіть об'єм двигуна (від 0.1 до 9.9 л).");
        }
        v.check(powerHp != null && powerHp > 0 && powerHp < 2000, "powerHp", "Вкажіть потужність (1–1999 к.с.).");
        v.check(transmission != null, "transmission", "Оберіть коробку передач.");
        v.check(drive != null, "driveType", "Оберіть привід.");
        v.maxLength("equipment", equipment, 2000, "Опис надто довгий (максимум 2000 символів).");
        v.throwIfAny();

        Trim t = new Trim();
        t.setId(id);
        t.setModel(model(modelId));
        t.setName(name.trim());
        t.setEngineVolume(fuel == FuelType.ELECTRIC ? null : engineVolume);
        t.setPowerHp(powerHp);
        t.setFuelType(fuel);
        t.setTransmission(transmission);
        t.setDriveType(drive);
        t.setEquipment(equipment == null || equipment.isBlank() ? null : equipment.trim());
        try {
            if (id == null) {
                trims.insert(t);
            } else {
                trim(id);
                trims.update(t);
            }
        } catch (DuplicateEntryException e) {
            throw new ValidationException("name", "У цієї моделі вже є комплектація з такою назвою.");
        }
    }

    public void deleteTrim(long id) {
        try {
            trims.delete(id);
        } catch (ReferenceException e) {
            throw new BusinessRuleException(IN_USE + " Спочатку видаліть автомобілі цієї комплектації.");
        }
    }
}
