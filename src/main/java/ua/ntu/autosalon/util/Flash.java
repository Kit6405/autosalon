package ua.ntu.autosalon.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** One-shot messages that survive a redirect (Post/Redirect/Get). */
public final class Flash {
    private static final String SUCCESS = "flashSuccess";
    private static final String ERROR = "flashError";

    private Flash() {
    }

    public static void success(HttpServletRequest req, String message) {
        req.getSession().setAttribute(SUCCESS, message);
    }

    public static void error(HttpServletRequest req, String message) {
        req.getSession().setAttribute(ERROR, message);
    }

    /** Moves pending messages from the session to the request so a JSP can show them once. */
    public static void consume(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) {
            return;
        }
        for (String key : new String[]{SUCCESS, ERROR}) {
            Object v = s.getAttribute(key);
            if (v != null) {
                req.setAttribute(key, v);
                s.removeAttribute(key);
            }
        }
    }
}
