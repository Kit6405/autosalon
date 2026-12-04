package ua.ntu.autosalon.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;

import java.io.IOException;

@WebServlet(name = "UsersServlet", urlPatterns = "/admin/users")
public class UsersServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("users", services().users().findAll());
        render(req, resp, "admin/users");
    }
}
