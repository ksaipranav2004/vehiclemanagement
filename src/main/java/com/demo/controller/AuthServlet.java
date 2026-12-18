package com.demo.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.demo.exceptions.AccountException;
import com.demo.model.User;
import com.demo.service.UserService;
import com.demo.service.UserServiceImpl;

@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserService service = new UserServiceImpl();

    private void view(HttpServletRequest req, HttpServletResponse res, String page)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(req, res);
    }

    private String dashboard(User user) {
        return user.isAdmin() ? "/admin/dashboard" : "/user/dashboard";
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            res.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        User current = (User) req.getSession().getAttribute("currentUser");
        if (current != null) {
            res.sendRedirect(req.getContextPath() + dashboard(current));
            return;
        }
        Object message = req.getSession().getAttribute("authFlash");
        if (message != null) {
            req.setAttribute("success", message);
            req.getSession().removeAttribute("authFlash");
        }
        view(req, res, "/register".equals(req.getServletPath()) ? "register" : "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getServletPath();
        if ("/logout".equals(action)) {
            req.getSession().invalidate();
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        User current = (User) req.getSession().getAttribute("currentUser");
        if (current != null) {
            res.sendRedirect(req.getContextPath() + dashboard(current));
            return;
        }
        boolean registering = "/register".equals(action);
        String username = req.getParameter("username");
        String name = req.getParameter("name");
        try {
            if (registering) {
                service.register(name, username, req.getParameter("password"),
                        req.getParameter("confirmPassword"));
                req.getSession().setAttribute("authFlash", "Account created. Sign in to continue.");
                res.sendRedirect(req.getContextPath() + "/login");
            } else {
                User user = service.login(username, req.getParameter("password"));
                // Replace the pre-login session so an old session ID cannot be reused.
                req.getSession().invalidate();
                HttpSession session = req.getSession(true);
                session.setAttribute("currentUser", user);
                res.sendRedirect(req.getContextPath() + dashboard(user));
            }
        } catch (AccountException e) {
            if (e.getCause() != null) log("Account operation failed", e);
            res.setStatus(e.getCause() != null ? 500 : registering ? 400 : 401);
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("name", name);
            view(req, res, registering ? "register" : "login");
        }
    }
}
