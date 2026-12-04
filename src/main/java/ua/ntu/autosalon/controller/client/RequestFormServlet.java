package ua.ntu.autosalon.controller.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.Car;
import ua.ntu.autosalon.model.RequestType;
import ua.ntu.autosalon.util.DateUtil;
import ua.ntu.autosalon.util.Flash;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;
import java.util.Map;

/** A client submits a request for a test drive or a purchase of a car. */
@WebServlet(name = "RequestFormServlet", urlPatterns = "/client/request")
public class RequestFormServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Car car = services().cars().get(requireId(req, "carId"));
        RequestType type = Params.parseEnum(RequestType.class, req.getParameter("type"));
        req.setAttribute("car", car);
        req.setAttribute("form", Map.of("type", type == null ? "TEST_DRIVE" : type.name(),
                "preferredAt", "", "comment", ""));
        showForm(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long carId = requireId(req, "carId");
        var form = formOf(req, "type", "preferredAt", "comment");
        try {
            RequestType type = Params.parseEnum(RequestType.class, form.get("type"));
            var created = services().requests().create(currentUser(req), carId, type,
                    DateUtil.parseDateTimeLocal(form.get("preferredAt")), form.get("comment"));
            Flash.success(req, "Заявку №" + created.getId() + " створено. Менеджер зв'яжеться з вами.");
            redirect(req, resp, "/client/requests");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            req.setAttribute("car", services().cars().get(carId));
            req.setAttribute("form", form);
            showForm(req, resp);
        } catch (BusinessRuleException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("car", services().cars().get(carId));
            req.setAttribute("form", form);
            showForm(req, resp);
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("types", RequestType.values());
        render(req, resp, "client/request-form");
    }
}
