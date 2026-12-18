package com.demo.filter;

import java.io.IOException;
import java.util.UUID;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.demo.model.User;

/** UTF-8, login checks, role-based access control and CSRF protection. */
@WebFilter(urlPatterns = {"/login", "/register", "/logout", "/vehicles/*", "/admin/*", "/user/*"})
public class RequestFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        res.setHeader("Cache-Control", "no-store");

        String route = req.getServletPath();
        boolean publicPage = "/login".equals(route) || "/register".equals(route);
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        if (!publicPage && user == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (session == null) session = req.getSession(true);
        String token;
        synchronized (session) {
            token = (String) session.getAttribute("csrfToken");
            if (token == null) {
                token = UUID.randomUUID().toString();
                session.setAttribute("csrfToken", token);
            }
        }

        // Check permissions on the server before accepting or forwarding a request.
        if (user != null) {
            String action = req.getPathInfo();
            boolean vehicleRoute = "/vehicles".equals(route);
            boolean userVehicleAction = vehicleRoute && ("/new".equals(action) || "/create".equals(action));
            boolean adminVehicleAction = vehicleRoute && ("/review".equals(action) || "/edit".equals(action) || "/update".equals(action)
                    || "/delete".equals(action) || "/schedule".equals(action));
            if ((("/admin".equals(route) || adminVehicleAction) && !user.isAdmin())
                    || (("/user".equals(route) || userVehicleAction) && user.isAdmin())) {
                forbidden(req, res, "You do not have permission to access this page.");
                return;
            }
        }

        if ("POST".equals(req.getMethod()) && !token.equals(req.getParameter("csrfToken"))) {
            forbidden(req, res, "Your form has expired. Return to the application and try again.");
            return;
        }

        chain.doFilter(request, response);
    }

    private void forbidden(HttpServletRequest req, HttpServletResponse res, String message)
            throws ServletException, IOException {
        res.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.setAttribute("error", message);
        req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, res);
    }
}
