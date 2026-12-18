package com.demo.controller;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.demo.exceptions.DuplicateVehicleException;
import com.demo.exceptions.VehicleException;
import com.demo.exceptions.VehicleNotFoundException;
import com.demo.model.Vehicle;
import com.demo.model.User;
import com.demo.service.VehicleService;
import com.demo.service.VehicleServiceImpl;

@WebServlet("/vehicles/*")
public class VehicleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final VehicleService service = new VehicleServiceImpl();

    private void view(HttpServletRequest request, HttpServletResponse response, String page)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(request, response);
    }

    private void error(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("error", message);
        view(request, response, "error");
    }

    private int readId(HttpServletRequest request) {
        int id = Integer.parseInt(request.getParameter("id"));
        if (id <= 0) {
            throw new NumberFormatException("Invalid ID");
        }
        return id;
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private void listVehicles(HttpServletRequest request, HttpServletResponse response)
            throws VehicleException, ServletException, IOException {
        User user = (User) request.getSession().getAttribute("currentUser");
        List<Vehicle> all = user.isAdmin() ? service.getAllVehicles() : service.getVehiclesByUser(user.getId());
        String statusFilter = clean(request.getParameter("status"));
        final String selectedStatus = List.of("Pending", "Approved", "Rejected", "Completed").contains(statusFilter) ? statusFilter : "";
        request.setAttribute("selectedStatus", selectedStatus);
        String search = clean(request.getParameter("search"));
        String type = clean(request.getParameter("type"));
        if (!VehicleServiceImpl.TYPES.contains(type)) {
            type = "";
        }
        final String selectedType = type;
        final String query = search.toLowerCase(Locale.ROOT);
        final String compactQuery = query.replaceAll("[ -]+", "");
        List<Vehicle> filtered = all.stream()
                .filter(v -> selectedStatus.isEmpty() || selectedStatus.equals(v.getStatus()))
                .filter(v -> selectedType.isEmpty() || selectedType.equals(v.getType()))
                .filter(v -> query.isEmpty()
                        || (!compactQuery.isEmpty() && v.getVehicleNumber().toLowerCase(Locale.ROOT).contains(compactQuery))
                        || v.getBrand().toLowerCase(Locale.ROOT).contains(query)
                        || v.getModel().toLowerCase(Locale.ROOT).contains(query)
                        || v.getType().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        request.setAttribute("vehicles", filtered);
        request.setAttribute("total", all.size());
        for (String status : List.of("Pending", "Approved", "Rejected", "Completed")) {
            request.setAttribute(status.toLowerCase(Locale.ROOT),
                    all.stream().filter(v -> status.equals(v.getStatus())).count());
        }
        request.setAttribute("shown", filtered.size());
        request.setAttribute("search", search);
        request.setAttribute("selectedType", type);
        Object flash = request.getSession().getAttribute("flash");
        if (flash != null) {
            request.setAttribute("success", flash);
            request.getSession().removeAttribute("flash");
        }
        view(request, response, "vehicle-list");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null || "/".equals(action)) {
            action = "/list";
        }
        request.setAttribute("types", VehicleServiceImpl.TYPES);
        try {
            switch (action) {
                case "/list":
                    listVehicles(request, response);
                    break;
                case "/new":
                    request.setAttribute("vehicle", new Vehicle());
                    view(request, response, "vehicle-form");
                    break;
                case "/review":
                    request.setAttribute("vehicle", service.getVehicleById(readId(request)));
                    view(request, response, "vehicle-review");
                    break;
                case "/edit":
                    request.setAttribute("vehicle", service.getVehicleById(readId(request)));
                    request.setAttribute("editing", true);
                    view(request, response, "vehicle-form");
                    break;
                default:
                    error(request, response, 404, "This page does not exist.");
            }
        } catch (NumberFormatException e) {
            error(request, response, 400, "Invalid vehicle ID.");
        } catch (VehicleNotFoundException e) {
            error(request, response, 404, e.getMessage());
        } catch (VehicleException e) {
            log("Unable to load vehicle page", e);
            error(request, response, 500, e.getMessage());
        }
    }

    private Vehicle readVehicle(HttpServletRequest request) {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber(request.getParameter("vehicleNumber"));
        vehicle.setBrand(request.getParameter("brand"));
        vehicle.setModel(request.getParameter("model"));
        vehicle.setType(request.getParameter("type"));

        return vehicle;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        boolean editing = "/update".equals(action);
        boolean saving = editing || "/create".equals(action);
        Vehicle vehicle = null;

        try {
            if (saving) {
                vehicle = readVehicle(request);
                if (editing) {
                    vehicle.setId(readId(request));
                    service.updateVehicle(vehicle);
                } else {
                    User user = (User) request.getSession().getAttribute("currentUser");
                    vehicle.setUserId(user.getId()); // Never trust a user_id or schedule from the browser.
                    service.addVehicle(vehicle);
                }
                request.getSession().setAttribute("flash",
                        editing ? "Vehicle updated successfully." : "Registration request submitted. Awaiting admin approval.");
            } else if ("/schedule".equals(action)) {
                String status = request.getParameter("status");
                String time = "Approved".equals(status)
                        ? VehicleServiceImpl.to24Hour(request.getParameter("registrationTime12"), request.getParameter("period"))
                        : null;
                service.scheduleVehicle(readId(request), request.getParameter("registrationDate"), time, status);
                request.getSession().setAttribute("flash", "Completed".equals(status)
                        ? "Registration completed. The user can collect their RC and documents."
                        : "Registration decision saved.");
            } else if ("/delete".equals(action)) {
                service.deleteVehicle(readId(request));
                request.getSession().setAttribute("flash", "Vehicle deleted successfully.");
            } else {
                error(request, response, 404, "This operation does not exist.");
                return;
            }
            // Post/Redirect/Get prevents repeated inserts on browser refresh.
            response.sendRedirect(request.getContextPath() + "/vehicles/list");
        } catch (NumberFormatException e) {
            error(request, response, 400, "Invalid vehicle ID.");
        } catch (VehicleNotFoundException e) {
            error(request, response, 404, e.getMessage());
        } catch (VehicleException e) {
            if (e.getCause() != null) {
                log("Vehicle operation failed", e);
            }
            if (saving) {
                response.setStatus(e instanceof DuplicateVehicleException ? 409
                        : e.getCause() != null ? 500 : 400);
                request.setAttribute("vehicle", vehicle);
                request.setAttribute("editing", editing);
                request.setAttribute("types", VehicleServiceImpl.TYPES);
                request.setAttribute("error", e.getMessage());
                view(request, response, "vehicle-form");
            } else if ("/schedule".equals(action) && e.getCause() == null) {
                try {
                    Vehicle existing = service.getVehicleById(readId(request));
                    request.setAttribute("vehicle", existing);
                    request.setAttribute("error", e.getMessage());
                    response.setStatus(400);
                    view(request, response, "vehicle-review");
                } catch (VehicleException loadError) {
                    error(request, response, 500, loadError.getMessage());
                }
            } else {
                error(request, response, e.getCause() != null ? 500 : 400, e.getMessage());
            }
        }
    }
}
