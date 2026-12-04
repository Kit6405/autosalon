package ua.ntu.autosalon.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.filter.AuthFilter;
import ua.ntu.autosalon.model.User;
import ua.ntu.autosalon.util.Flash;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Own profile: name, phone and password (any authenticated user). */
@WebServlet(name = "ProfileServlet", urlPatterns = "/profile")
public class ProfileServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = currentUser(req);
        Map<String, String> form = new LinkedHashMap<>();
        form.put("fullName", u.getFullName());
        form.put("phone", u.getPhone());
        req.setAttribute("form", form);
        render(req, resp, "profile");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = currentUser(req);
        String action = req.getParameter("action");
        try {
            if ("password".equals(action)) {
                services().users().changePassword(u.getId(), req.getParameter("current"),
                        req.getParameter("newPassword"), req.getParameter("confirm"));
                Flash.success(req, "Пароль змінено.");
            } else {
                User updated = services().users().updateProfile(u.getId(),
                        req.getParameter("fullName"), req.getParameter("phone"));
                req.getSession().setAttribute(AuthFilter.USER_ATTR, updated);
                Flash.success(req, "Профіль оновлено.");
            }
            redirect(req, resp, "/profile");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            req.setAttribute("errorForm", "password".equals(action) ? "password" : "profile");
            req.setAttribute("form", "password".equals(action)
                    ? Map.of("fullName", u.getFullName(), "phone", u.getPhone())
                    : formOf(req, "fullName", "phone"));
            render(req, resp, "profile");
        }
    }
}
