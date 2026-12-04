package ua.ntu.autosalon.controller.manager;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.model.CarFilter;
import ua.ntu.autosalon.model.CarStatus;

import java.io.IOException;

/** Staff view of the whole stock (all statuses) with search and paging. */
@WebServlet(name = "ManagerCarsServlet", urlPatterns = "/manager/cars")
public class ManagerCarsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CarFilter filter = CarFilter.parse(req::getParameter);
        filter.setPageSize(15);
        req.setAttribute("filter", filter);
        req.setAttribute("carPage", services().cars().searchAll(filter));
        req.setAttribute("baseQuery", ua.ntu.autosalon.controller.CatalogServlet.queryWithoutPage(filter) + (filter.getStatus() == null ? "" : "&status=" + filter.getStatus()));
        req.setAttribute("statuses", CarStatus.values());
        req.setAttribute("brands", services().dictionaries().brands());
        render(req, resp, "manager/cars");
    }
}
