package ua.ntu.autosalon.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ua.ntu.autosalon.util.Csrf;

import java.io.IOException;

/**
 * Synchronizer-token protection: every session gets a random token; every POST must send it back in
 * the hidden field "_csrf" (see tag file csrf.tag), otherwise the request is rejected with 403.
 */
public class CsrfFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if ("POST".equals(request.getMethod())) {
            HttpSession session = request.getSession(false);
            String expected = session == null ? null : (String) session.getAttribute(Csrf.SESSION_ATTR);
            if (!Csrf.matches(expected, request.getParameter(Csrf.PARAM))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
                return;
            }
        } else if (!isStatic(request)) {
            HttpSession session = request.getSession(true);
            if (session.getAttribute(Csrf.SESSION_ATTR) == null) {
                session.setAttribute(Csrf.SESSION_ATTR, Csrf.newToken());
            }
        }
        chain.doFilter(req, res);
    }

    private static boolean isStatic(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/css/") || path.startsWith("/img/") || path.equals("/favicon.ico");
    }
}
