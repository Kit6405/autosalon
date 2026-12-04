package ua.ntu.autosalon.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.util.Flash;

import java.io.IOException;

@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
public class RegisterServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("form", formOf(req));
        render(req, resp, "register");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var form = formOf(req, "email", "fullName", "phone");
        try {
            services().auth().register(form.get("email"), form.get("fullName"), form.get("phone"),
                    req.getParameter("password"), req.getParameter("confirm"));
            Flash.success(req, "Реєстрацію завершено. Тепер увійдіть у систему.");
            redirect(req, resp, "/login");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            req.setAttribute("form", form);
            render(req, resp, "register");
        }
    }
}
