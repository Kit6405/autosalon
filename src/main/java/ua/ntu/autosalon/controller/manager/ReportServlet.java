package ua.ntu.autosalon.controller.manager;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.ntu.autosalon.controller.BaseServlet;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.Deal;
import ua.ntu.autosalon.model.SalesReport;
import ua.ntu.autosalon.util.DateUtil;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** Sales report for a period; {@code format=csv} downloads it as a CSV file. */
@WebServlet(name = "ReportServlet", urlPatterns = "/manager/report")
public class ReportServlet extends BaseServlet {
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
        try {
            SalesReport report = services().reports().salesReport(from, to);
            if ("csv".equals(req.getParameter("format"))) {
                writeCsv(resp, report, from, to);
                return;
            }
            req.setAttribute("report", report);
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
        }
        render(req, resp, "manager/report");
    }

    private void writeCsv(HttpServletResponse resp, SalesReport report, LocalDate from, LocalDate to)
            throws IOException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"sales_" + from + "_" + to + ".csv\"");
        PrintWriter w = new PrintWriter(new java.io.OutputStreamWriter(resp.getOutputStream(), StandardCharsets.UTF_8));
        w.print('﻿'); // BOM so that Excel opens UTF-8 correctly
        w.println("Угода;Дата;Автомобіль;VIN;Клієнт;Менеджер;Оплата;Сума");
        for (Deal d : report.getDeals()) {
            var r = d.getRequest();
            w.println(String.join(";",
                    String.valueOf(d.getId()), String.valueOf(d.getDealDate()),
                    csv(r.getCar().getTitle()), csv(r.getCar().getVin()),
                    csv(r.getClient().getFullName()), csv(r.getManager().getFullName()),
                    d.getPaymentMethod().getLabel(), d.getFinalPrice().toPlainString()));
        }
        w.flush();
    }

    /** Quotes a text cell and neutralizes spreadsheet formulas (CSV injection). */
    static String csv(String s) {
        if (s == null) {
            return "";
        }
        String v = s;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
