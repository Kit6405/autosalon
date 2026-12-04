package ua.ntu.autosalon.controller.manager;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.CarRequest;
import ua.ntu.autosalon.model.PaymentMethod;
import ua.ntu.autosalon.util.DateUtil;
import ua.ntu.autosalon.util.Flash;
import ua.ntu.autosalon.util.Params;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Registration of a deal for an approved purchase request. */
@WebServlet(name = "DealFormServlet", urlPatterns = "/manager/deal")
public class DealFormServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CarRequest r = services().requests().get(requireId(req, "requestId"));
        Map<String, String> form = new LinkedHashMap<>();
        form.put("finalPrice", r.getCar().getPrice().toPlainString());
        form.put("paymentMethod", "CARD");
        form.put("dealDate", LocalDate.now().toString());
        form.put("note", "");
        show(req, resp, r, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long requestId = requireId(req, "requestId");
        var form = formOf(req, "finalPrice", "paymentMethod", "dealDate", "note");
        try {
            long dealId = services().deals().create(currentUser(req), requestId,
                    Params.parseDecimal(form.get("finalPrice")),
                    Params.parseEnum(PaymentMethod.class, form.get("paymentMethod")),
                    DateUtil.parseDate(form.get("dealDate")), form.get("note"));
            Flash.success(req, "Угоду №" + dealId + " оформлено, автомобіль позначено як проданий.");
            redirect(req, resp, "/manager/deals");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            show(req, resp, services().requests().get(requestId), form);
        } catch (BusinessRuleException e) {
            Flash.error(req, e.getMessage());
            redirect(req, resp, "/manager/request?id=" + requestId);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, CarRequest r, Map<String, String> form)
            throws ServletException, IOException {
        req.setAttribute("r", r);
        req.setAttribute("form", form);
        req.setAttribute("payments", PaymentMethod.values());
        render(req, resp, "manager/deal-form");
    }
}
