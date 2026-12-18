package com.demo.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.demo.exceptions.AccountException;
import com.demo.service.UserService;
import com.demo.service.UserServiceImpl;

/** Admin-only endpoints guarded by RequestFilter. Vehicle CRUD is handled by VehicleServlet. */
@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserService users = new UserServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || "/".equals(path) || "/dashboard".equals(path)) {
            res.sendRedirect(req.getContextPath() + "/vehicles/list");
        } else if ("/users".equals(path)) {
            try {
                req.setAttribute("users", users.getRegisteredUsers());
                req.getRequestDispatcher("/WEB-INF/views/user-list.jsp").forward(req, res);
            } catch (AccountException e) {
                log("Unable to load registered users", e);
                res.setStatus(500);
                req.setAttribute("error", e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, res);
            }
        } else {
            res.sendError(404);
        }
    }
}
