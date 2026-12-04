package ua.ntu.autosalon.filter;

import jakarta.servlet.*;

import java.io.IOException;

/** Forces UTF-8 for request parameters and responses. */
public class EncodingFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        chain.doFilter(req, res);
    }
}
