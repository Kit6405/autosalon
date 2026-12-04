package ua.ntu.autosalon.controller.manager;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.util.DateUtil;

import java.io.IOException;
import java.time.LocalDate;

/** Deal register for a period (default: the current month). */
@WebServlet(name = "DealsServlet", urlPatterns = "/manager/deals")
public class DealsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate today = LocalDate.now();
        LocalDate from = DateUtil.parseDate(req.getParameter("from"));
        LocalDate to = DateUtil.parseDate(req.getParameter("to"));
        if (from == null) {
            from = today.withDayOfMonth(1);
        }
        if (to == null) {
            to = today;
        }
        req.setAttribute("from", from.toString());
        req.setAttribute("to", to.toString());
        req.setAttribute("deals", services().deals().findBetween(from, to));
        render(req, resp, "manager/deals");
    }
}
