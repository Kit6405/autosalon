package ua.ntu.autosalon.controller.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.*;
import ua.ntu.autosalon.util.Flash;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Dictionary of trim levels (комплектації). */
@WebServlet(name = "TrimsServlet", urlPatterns = "/admin/trims")
public class TrimsServlet extends BaseServlet {
    private static final String[] FIELDS = {"modelId", "name", "engineVolume", "powerHp", "fuelType",
            "transmission", "driveType", "equipment"};

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        Map<String, String> form = new LinkedHashMap<>();
        if (id != null) {
            Trim t = services().dictionaries().trim(id);
            form.put("modelId", String.valueOf(t.getModel().getId()));
            form.put("name", t.getName());
            form.put("engineVolume", t.getEngineVolume() == null ? "" : t.getEngineVolume().toPlainString());
            form.put("powerHp", String.valueOf(t.getPowerHp()));
            form.put("fuelType", t.getFuelType().name());
            form.put("transmission", t.getTransmission().name());
            form.put("driveType", t.getDriveType().name());
            form.put("equipment", t.getEquipment() == null ? "" : t.getEquipment());
        }
        show(req, resp, id, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = Params.parseLong(req.getParameter("id"));
        var form = formOf(req, FIELDS);
        try {
            if ("delete".equals(req.getParameter("action"))) {
                services().dictionaries().deleteTrim(requireId(req, "id"));
                Flash.success(req, "Комплектацію видалено.");
            } else {
                services().dictionaries().saveTrim(id, Params.parseLong(form.get("modelId")), form.get("name"),
                        Params.parseDecimal(form.get("engineVolume")), Params.parseInt(form.get("powerHp")),
                        Params.parseEnum(FuelType.class, form.get("fuelType")),
                        Params.parseEnum(Transmission.class, form.get("transmission")),
                        Params.parseEnum(DriveType.class, form.get("driveType")), form.get("equipment"));
                Flash.success(req, "Комплектацію збережено.");
            }
            redirect(req, resp, "/admin/trims");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp, id, form);
        } catch (BusinessRuleException e) {
            Flash.error(req, e.getMessage());
            redirect(req, resp, "/admin/trims");
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, Long id, Map<String, String> form)
            throws ServletException, IOException {
        req.setAttribute("trims", services().dictionaries().trims());
        req.setAttribute("models", services().dictionaries().models());
        req.setAttribute("fuelTypes", FuelType.values());
        req.setAttribute("transmissions", Transmission.values());
        req.setAttribute("driveTypes", DriveType.values());
        req.setAttribute("editId", id);
        req.setAttribute("form", form);
        render(req, resp, "admin/trims");
    }
}
