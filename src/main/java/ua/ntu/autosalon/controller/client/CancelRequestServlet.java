package ua.ntu.autosalon.controller.client;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.util.Flash;

import java.io.IOException;

/** The client cancels his own request (ownership is verified in the service). */
@WebServlet(name = "CancelRequestServlet", urlPatterns = "/client/request-cancel")
public class CancelRequestServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            services().requests().cancel(currentUser(req), requireId(req, "id"));
            Flash.success(req, "Заявку скасовано.");
        } catch (BusinessRuleException e) {
            Flash.error(req, e.getMessage());
        }
        redirect(req, resp, "/client/requests");
    }
}
