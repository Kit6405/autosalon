package ua.ntu.autosalon.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.BodyType;
import ua.ntu.autosalon.model.CarModel;
import ua.ntu.autosalon.util.Flash;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Dictionary of car models. */
@WebServlet(name = "ModelsServlet", urlPatterns = "/admin/models")
public class ModelsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        Map<String, String> form = new LinkedHashMap<>();
        if (id != null) {
            CarModel m = services().dictionaries().model(id);
            form.put("brandId", String.valueOf(m.getBrand().getId()));
            form.put("name", m.getName());
            form.put("bodyType", m.getBodyType().name());
        }
        show(req, resp, id, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        var form = formOf(req, "brandId", "name", "bodyType");
        try {
            if ("delete".equals(req.getParameter("action"))) {
                services().dictionaries().deleteModel(requireId(req, "id"));
                Flash.success(req, "Модель видалено.");
            } else {
                services().dictionaries().saveModel(id, Params.parseLong(form.get("brandId")), form.get("name"),
                        Params.parseEnum(BodyType.class, form.get("bodyType")));
                Flash.success(req, "Модель збережено.");
            }
            redirect(req, resp, "/admin/models");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp, id, form);
        } catch (BusinessRuleException e) {
            Flash.error(req, e.getMessage());
            redirect(req, resp, "/admin/models");
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Long id, Map<String, String> form)
            throws ServletException, IOException {
        req.setAttribute("models", services().dictionaries().models());
        req.setAttribute("brands", services().dictionaries().brands());
        req.setAttribute("bodyTypes", BodyType.values());
        req.setAttribute("editId", id);
        req.setAttribute("form", form);
        render(req, resp, "admin/models");
    }
}
