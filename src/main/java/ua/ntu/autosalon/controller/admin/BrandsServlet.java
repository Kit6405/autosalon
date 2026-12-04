package ua.ntu.autosalon.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.Brand;
import ua.ntu.autosalon.util.Flash;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Dictionary of brands: list + add/edit form on one page; POST action=save|delete. */
@WebServlet(name = "BrandsServlet", urlPatterns = "/admin/brands")
public class BrandsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        Map<String, String> form = new LinkedHashMap<>();
        if (id != null) {
            Brand b = services().dictionaries().brand(id);
            form.put("name", b.getName());
            form.put("country", b.getCountry());
        }
        show(req, resp, id, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        var form = formOf(req, "name", "country");
        try {
            if ("delete".equals(req.getParameter("action"))) {
                services().dictionaries().deleteBrand(requireId(req, "id"));
                Flash.success(req, "Марку видалено.");
            } else {
                services().dictionaries().saveBrand(id, form.get("name"), form.get("country"));
                Flash.success(req, "Марку збережено.");
            }
            redirect(req, resp, "/admin/brands");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp, id, form);
        } catch (BusinessRuleException e) {
            Flash.error(req, e.getMessage());
            redirect(req, resp, "/admin/brands");
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Long id, Map<String, String> form)
            throws ServletException, IOException {
        req.setAttribute("brands", services().dictionaries().brands());
        req.setAttribute("editId", id);
        req.setAttribute("form", form);
        render(req, resp, "admin/brands");
    }
}
