package ua.ntu.autosalon.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ua.ntu.autosalon.model.User;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Authentication: protected URLs require a logged-in user in the session, otherwise redirect to /login. */
public class AuthFilter implements Filter {
    public static final String USER_ATTR = "user";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(USER_ATTR);
        if (user == null) {
            String target = request.getServletPath();
            if ("GET".equals(request.getMethod()) && request.getQueryString() != null) {
                target += "?" + request.getQueryString();
            }
            String next = "GET".equals(request.getMethod())
                    ? "?next=" + URLEncoder.encode(target, StandardCharsets.UTF_8) : "";
            response.sendRedirect(request.getContextPath() + "/login" + next);
            return;
        }
        // Protected pages must not be cached: after logout the browser "Back" button
        // has to request the page again (and get redirected to /login) instead of showing a copy
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        chain.doFilter(req, res);
    }
}
