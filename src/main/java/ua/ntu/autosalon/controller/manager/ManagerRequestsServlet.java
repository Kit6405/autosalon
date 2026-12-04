package ua.ntu.autosalon.controller.manager;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.model.RequestStatus;
import ua.ntu.autosalon.model.RequestType;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;

/** List of all requests with filtering by status and type. */
@WebServlet(name = "ManagerRequestsServlet", urlPatterns = "/manager/requests")
public class ManagerRequestsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RequestStatus status = Params.parseEnum(RequestStatus.class, req.getParameter("status"));
        RequestType type = Params.parseEnum(RequestType.class, req.getParameter("type"));
        req.setAttribute("requests", services().requests().search(status, type));
        req.setAttribute("status", status);
        req.setAttribute("type", type);
        req.setAttribute("statuses", RequestStatus.values());
        req.setAttribute("types", RequestType.values());
        render(req, resp, "manager/requests");
    }
}
