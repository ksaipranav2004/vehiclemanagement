package com.demo.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** User-only dashboard and account profile. */
@WebServlet("/user/*")
public class UserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String path = req.getPathInfo();
        if (path == null || "/".equals(path) || "/dashboard".equals(path)) {
            res.sendRedirect(req.getContextPath() + "/vehicles/list");
        } else if ("/profile".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, res);
        } else {
            res.sendError(404);
        }
    }
}
