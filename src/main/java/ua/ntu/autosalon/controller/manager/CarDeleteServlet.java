package ua.ntu.autosalon.controller.manager;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.util.Flash;

import java.io.IOException;

/** Delete a car (D of CRUD). Only POST, protected by the CSRF token. */
@WebServlet(name = "CarDeleteServlet", urlPatterns = "/manager/car-delete")
public class CarDeleteServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            services().cars().delete(requireId(req, "id"));
            Flash.success(req, "Автомобіль видалено.");
        } catch (BusinessRuleException e) {
            Flash.error(req, e.getMessage());
        }
        redirect(req, resp, "/manager/cars");
    }
}
