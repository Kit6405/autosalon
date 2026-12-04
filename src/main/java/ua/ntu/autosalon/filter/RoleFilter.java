package ua.ntu.autosalon.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.ntu.autosalon.model.Role;
import ua.ntu.autosalon.model.User;

import java.io.IOException;

/**
 * Authorization by URL prefix: /admin/* – ADMIN, /manager/* – MANAGER or ADMIN, /client/* – CLIENT.
 * Runs after {@link AuthFilter}. Hiding a button in a JSP is never the only protection.
 */
public class RoleFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(RoleFilter.class);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(AuthFilter.USER_ATTR);
        if (user == null || !isAllowed(request.getServletPath(), user.getRole())) {
            log.warn("Access denied: path={}, user={}", request.getServletPath(), user == null ? null : user.getId());
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, res);
    }

    /** Pure function – easy to unit test. */
    public static boolean isAllowed(String path, Role role) {
        if (path.startsWith("/admin/")) {
            return role == Role.ADMIN;
        }
        if (path.startsWith("/manager/")) {
            return role == Role.MANAGER || role == Role.ADMIN;
        }
        if (path.startsWith("/client/")) {
            return role == Role.CLIENT;
        }
        return true; // other protected URLs (e.g. /profile) need only authentication
    }
}
