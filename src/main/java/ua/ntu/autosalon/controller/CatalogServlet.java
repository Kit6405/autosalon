package ua.ntu.autosalon.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.model.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Public catalog: search (GET parameters), filtering, sorting and paging. */
@WebServlet(name = "CatalogServlet", urlPatterns = "/cars")
public class CatalogServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CarFilter filter = CarFilter.parse(req::getParameter);
        Page<Car> page = services().cars().searchPublic(filter);
        req.setAttribute("filter", filter);
        req.setAttribute("carPage", page);
        req.setAttribute("baseQuery", queryWithoutPage(filter));
        req.setAttribute("brands", services().dictionaries().brands());
        req.setAttribute("fuelTypes", FuelType.values());
        req.setAttribute("transmissions", Transmission.values());
        req.setAttribute("bodyTypes", BodyType.values());
        render(req, resp, "catalog");
    }

    /** Query string of the current filter without "page" – used to build pagination links. */
    public static String queryWithoutPage(CarFilter f) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("q", f.getQ());
        m.put("brandId", f.getBrandId());
        m.put("priceFrom", f.getPriceFrom());
        m.put("priceTo", f.getPriceTo());
        m.put("yearFrom", f.getYearFrom());
        m.put("yearTo", f.getYearTo());
        m.put("fuelType", f.getFuelType());
        m.put("transmission", f.getTransmission());
        m.put("bodyType", f.getBodyType());
        m.put("sort", f.getSort());
        StringBuilder sb = new StringBuilder();
        m.forEach((k, v) -> {
            if (v != null) {
                if (sb.length() > 0) {
                    sb.append('&');
                }
                sb.append(k).append('=').append(encode(v.toString()));
            }
        });
        return sb.toString();
    }
}
