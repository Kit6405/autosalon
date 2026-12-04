package ua.ntu.autosalon.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.Role;
import ua.ntu.autosalon.model.User;
import ua.ntu.autosalon.util.Flash;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Administrator creates or edits a user account (any role). */
@WebServlet(name = "UserFormServlet", urlPatterns = "/admin/user-form")
public class UserFormServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        Map<String, String> form = new LinkedHashMap<>();
        if (id == null) {
            form.put("role", Role.MANAGER.name());
            form.put("enabled", "true");
        } else {
            User u = services().users().get(id);
            form.put("email", u.getEmail());
            form.put("fullName", u.getFullName());
            form.put("phone", u.getPhone());
            form.put("role", u.getRole().name());
            form.put("enabled", String.valueOf(u.isEnabled()));
        }
        show(req, resp, id, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        var form = formOf(req, "email", "fullName", "phone", "role");
        form.put("enabled", req.getParameter("enabled") != null ? "true" : "false");
        Role role = Params.parseEnum(Role.class, form.get("role"));
        String password = req.getParameter("password");
        try {
            if (id == null) {
                services().users().create(form.get("email"), form.get("fullName"), form.get("phone"), role, password);
                Flash.success(req, "Користувача створено.");
            } else {
                services().users().update(currentUser(req), id, form.get("fullName"), form.get("phone"), role,
                        "true".equals(form.get("enabled")), password);
                Flash.success(req, "Зміни збережено.");
            }
            redirect(req, resp, "/admin/users");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp, id, form);
        } catch (BusinessRuleException e) {
            req.setAttribute("error", e.getMessage());
            show(req, resp, id, form);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Long id, Map<String, String> form)
            throws ServletException, IOException {
        req.setAttribute("userId", id);
        req.setAttribute("form", form);
        req.setAttribute("roles", Role.values());
        render(req, resp, "admin/user-form");
    }
}
