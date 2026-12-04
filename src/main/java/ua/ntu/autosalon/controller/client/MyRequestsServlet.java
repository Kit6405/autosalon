package ua.ntu.autosalon.controller.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;

import java.io.IOException;

@WebServlet(name = "MyRequestsServlet", urlPatterns = "/client/requests")
public class MyRequestsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("requests", services().requests().forClient(currentUser(req).getId()));
        render(req, resp, "client/requests");
    }
}
