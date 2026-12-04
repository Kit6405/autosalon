package ua.ntu.autosalon.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ua.ntu.autosalon.exception.AccessDeniedException;
import ua.ntu.autosalon.exception.NotFoundException;
import ua.ntu.autosalon.filter.AuthFilter;
import ua.ntu.autosalon.model.User;
import ua.ntu.autosalon.service.Services;
import ua.ntu.autosalon.util.Flash;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Common helpers for all controllers (servlets). Controllers contain no SQL and no business rules. */
public abstract class BaseServlet extends HttpServlet {
    private static final String VIEWS = "/WEB-INF/views/";

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            super.service(req, resp);
        } catch (AccessDeniedException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    protected Services services() {
        return (Services) getServletContext().getAttribute(Services.ATTR);
    }

    protected User currentUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (User) s.getAttribute(AuthFilter.USER_ATTR);
    }

    /** Forwards to /WEB-INF/views/{view}.jsp (the views are not directly reachable by URL). */
    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        Flash.consume(req);
        req.getRequestDispatcher(VIEWS + view + ".jsp").forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** Required numeric id: a missing or malformed value is treated as "not found". */
    protected long requireId(HttpServletRequest req, String name) {
        try {
            return Long.parseLong(req.getParameter(name).trim());
        } catch (RuntimeException e) {
            throw new NotFoundException("Parameter " + name);
        }
    }

    /** Raw (trimmed) values of the given parameters, used to refill a form after a validation error. */
    protected Map<String, String> formOf(HttpServletRequest req, String... names) {
        Map<String, String> form = new LinkedHashMap<>();
        for (String n : names) {
            String v = req.getParameter(n);
            form.put(n, v == null ? "" : v.trim());
        }
        return form;
    }

    protected static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    /** Only same-site relative paths are accepted as redirect targets (prevents open redirects). */
    protected static boolean isSafeLocalPath(String path) {
        return path != null && path.startsWith("/") && !path.startsWith("//") && !path.contains("\\")
                && !path.contains("\r") && !path.contains("\n");
    }
}
