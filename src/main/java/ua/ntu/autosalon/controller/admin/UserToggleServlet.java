package ua.ntu.autosalon.controller.admin;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.util.Flash;

import java.io.IOException;

/** Block / unblock an account (accounts are never deleted: they are referenced by requests and deals). */
@WebServlet(name = "UserToggleServlet", urlPatterns = "/admin/user-toggle")
public class UserToggleServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean enable = "true".equals(req.getParameter("enabled"));
        try {
            services().users().setEnabled(currentUser(req), requireId(req, "id"), enable);
            Flash.success(req, enable ? "Користувача розблоковано." : "Користувача заблоковано.");
        } catch (BusinessRuleException e) {
            Flash.error(req, e.getMessage());
        }
        redirect(req, resp, "/admin/users");
    }
}
