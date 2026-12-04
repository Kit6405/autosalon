package ua.ntu.autosalon.controller.manager;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.CarRequest;
import ua.ntu.autosalon.model.RequestAction;
import ua.ntu.autosalon.model.RequestType;
import ua.ntu.autosalon.util.Flash;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/** Request details and processing: take into work, approve, reject, complete a test drive, cancel. */
@WebServlet(name = "ManagerRequestServlet", urlPatterns = "/manager/request")
public class ManagerRequestServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        show(req, resp, requireId(req, "id"));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long id = requireId(req, "id");
        RequestAction action = Params.parseEnum(RequestAction.class, req.getParameter("action"));
        if (action == null) {
            throw new ua.ntu.autosalon.exception.NotFoundException("action");
        }
        try {
            services().requests().apply(currentUser(req), id, action, req.getParameter("comment"));
            Flash.success(req, "Дію «" + action.getLabel() + "» виконано.");
            redirect(req, resp, "/manager/request?id=" + id);
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp, id);
        } catch (BusinessRuleException e) {
            Flash.error(req, e.getMessage());
            redirect(req, resp, "/manager/request?id=" + id);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, long id) throws ServletException, IOException {
        CarRequest r = services().requests().get(id);
        List<RequestAction> actions = Arrays.stream(RequestAction.values())
                .filter(a -> r.getStatus().canTransitionTo(a.getTarget()))
                .filter(a -> !(a == RequestAction.COMPLETE && r.getType() != RequestType.TEST_DRIVE))
                .toList();
        req.setAttribute("r", r);
        req.setAttribute("actions", actions);
        services().deals().findByRequest(id).ifPresent(d -> req.setAttribute("deal", d));
        render(req, resp, "manager/request");
    }
}
