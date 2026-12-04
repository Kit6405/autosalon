package ua.ntu.autosalon.controller.manager;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.Car;
import ua.ntu.autosalon.model.CarStatus;
import ua.ntu.autosalon.util.Flash;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Create / edit a car (C and U of the CRUD for the main entity "car"). */
@WebServlet(name = "CarFormServlet", urlPatterns = "/manager/car-form")
public class CarFormServlet extends BaseServlet {
    private static final String[] FIELDS = {"trimId", "vin", "year", "color", "mileage", "price",
            "status", "imageUrl", "description"};

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        Map<String, String> form = new LinkedHashMap<>();
        if (id == null) {
            form.put("status", "AVAILABLE");
            form.put("mileage", "0");
        } else {
            Car c = services().cars().get(id);
            form.put("trimId", String.valueOf(c.getTrim().getId()));
            form.put("vin", c.getVin());
            form.put("year", String.valueOf(c.getProductionYear()));
            form.put("color", c.getColor());
            form.put("mileage", String.valueOf(c.getMileage()));
            form.put("price", c.getPrice().toPlainString());
            form.put("status", c.getStatus().name());
            form.put("imageUrl", c.getImageUrl() == null ? "" : c.getImageUrl());
            form.put("description", c.getDescription() == null ? "" : c.getDescription());
            req.setAttribute("car", c);
        }
        show(req, resp, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        var form = formOf(req, FIELDS);
        try {
            Car car = new Car();
            car.setId(id);
            car.setVin(form.get("vin").toUpperCase());
            car.setProductionYear(Params.parseInt(form.get("year")) == null ? 0 : Params.parseInt(form.get("year")));
            car.setColor(form.get("color"));
            Integer mileage = Params.parseInt(form.get("mileage"));
            car.setMileage(mileage == null ? -1 : mileage);
            car.setPrice(Params.parseDecimal(form.get("price")));
            car.setStatus(Params.parseEnum(CarStatus.class, form.get("status")));
            car.setImageUrl(Params.blankToNull(form.get("imageUrl")));
            car.setDescription(Params.blankToNull(form.get("description")));
            services().cars().save(car, Params.parseLong(form.get("trimId")));
            Flash.success(req, id == null ? "Автомобіль додано." : "Зміни збережено.");
            redirect(req, resp, "/manager/cars");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp, form);
        } catch (BusinessRuleException e) {
            req.setAttribute("error", e.getMessage());
            show(req, resp, form);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Map<String, String> form)
            throws ServletException, IOException {
        req.setAttribute("form", form);
        req.setAttribute("carId", Params.parseLong(req.getParameter("id")));
        req.setAttribute("trims", services().dictionaries().trims());
        req.setAttribute("statuses", CarStatus.values());
        render(req, resp, "manager/car-form");
    }
}
