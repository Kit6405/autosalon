package ua.ntu.autosalon.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ua.ntu.autosalon.exception.AuthenticationException;
import ua.ntu.autosalon.filter.AuthFilter;
import ua.ntu.autosalon.model.Role;
import ua.ntu.autosalon.model.User;
import ua.ntu.autosalon.util.Csrf;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;

@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (currentUser(req) != null) {
            redirect(req, resp, "/");
            return;
        }
        req.setAttribute("next", Params.str(req, "next"));
        render(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Params.str(req, "email");
        String next = Params.str(req, "next");
        try {
            User user = services().auth().login(email, req.getParameter("password"));
            req.getSession(true);
            req.changeSessionId(); // protection against session fixation
            HttpSession session = req.getSession();
            session.setAttribute(AuthFilter.USER_ATTR, user);
            session.setAttribute(Csrf.SESSION_ATTR, Csrf.newToken());
            redirect(req, resp, isSafeLocalPath(next) ? next : homeFor(user));
        } catch (AuthenticationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email);
            req.setAttribute("next", next);
            render(req, resp, "login");
        }
    }

    private static String homeFor(User user) {
        return user.getRole() == Role.CLIENT ? "/client/requests" : "/manager/requests";
    }
}
