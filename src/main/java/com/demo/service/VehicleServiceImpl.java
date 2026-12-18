package com.demo.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import com.demo.dao.VehicleDao;
import com.demo.dao.VehicleDaoImpl;
import com.demo.exceptions.DuplicateVehicleException;
import com.demo.exceptions.VehicleException;
import com.demo.exceptions.VehicleNotFoundException;
import com.demo.model.Vehicle;

public class VehicleServiceImpl implements VehicleService {
    public static final List<String> TYPES = List.of(
            "Car", "Bike", "Scooter", "Truck", "Bus", "Van", "Other");

    private final VehicleDao dao;

    public VehicleServiceImpl() {
        this(new VehicleDaoImpl());
    }

    public VehicleServiceImpl(VehicleDao dao) {
        this.dao = dao;
    }

    private void validate(Vehicle vehicle) throws VehicleException {
        String number = clean(vehicle.getVehicleNumber()).toUpperCase(Locale.ROOT)
                .replaceAll("[ -]+", "");
        if (!number.matches("[A-Z0-9]{3,20}")) {
            throw new VehicleException("Enter a valid vehicle number (3–20 letters or digits).");
        }
        String brand = clean(vehicle.getBrand());
        if (brand.isEmpty() || brand.length() > 60) {
            throw new VehicleException("Enter a brand (1–60 characters).");
        }
        String model = clean(vehicle.getModel());
        if (model.isEmpty() || model.length() > 60) {
            throw new VehicleException("Enter a model (1–60 characters).");
        }
        if (!TYPES.contains(clean(vehicle.getType()))) {
            throw new VehicleException("Select a valid vehicle type.");
        }
        vehicle.setVehicleNumber(number);
        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setType(clean(vehicle.getType()));

    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private void validateId(int id) throws VehicleException {
        if (id <= 0) {
            throw new VehicleException("Invalid vehicle ID.");
        }
    }

    private VehicleException databaseError(String message, SQLException e) {
        // MySQL error 1062 is a duplicate unique key.
        if (e.getErrorCode() == 1062) {
            return new DuplicateVehicleException("This vehicle number is already registered.");
        }
        return new VehicleException(message + " Check your MySQL connection and database setup.", e);
    }

    @Override
    public void addVehicle(Vehicle vehicle) throws VehicleException {
        validate(vehicle);
        if (vehicle.getUserId() == null || vehicle.getUserId() <= 0) {
            throw new VehicleException("A signed-in user is required.");
        }
        try {
            if (!dao.addVehicle(vehicle)) {
                throw new VehicleException("Unable to add vehicle.");
            }
        } catch (SQLException e) {
            throw databaseError("Unable to add vehicle.", e);
        }
    }

    @Override
    public List<Vehicle> getAllVehicles() throws VehicleException {
        try {
            return dao.getAllVehicles();
        } catch (SQLException e) {
            throw databaseError("Unable to load vehicles.", e);
        }
    }

    @Override
    public List<Vehicle> getVehiclesByUser(int userId) throws VehicleException {
        validateId(userId);
        try {
            return dao.getVehiclesByUser(userId);
        } catch (SQLException e) {
            throw databaseError("Unable to load your requests.", e);
        }
    }

    /** Convert the explicit 12-hour form values to the SQL TIME representation. */
    public static String to24Hour(String time, String period) throws VehicleException {
        if (time == null || !time.matches("(0?[1-9]|1[0-2]):[0-5][0-9]")
                || (!"AM".equals(period) && !"PM".equals(period))) {
            throw new VehicleException("Enter a valid time (HH:MM) and choose AM or PM.");
        }
        String[] parts = time.split(":");
        int hour = Integer.parseInt(parts[0]) % 12 + ("PM".equals(period) ? 12 : 0);
        return String.format(Locale.ROOT, "%02d:%s", hour, parts[1]);
    }

    @Override
    public void scheduleVehicle(int id, String date, String time, String status) throws VehicleException {
        validateId(id);
        if ("Approved".equals(status)) {
            date = clean(date);
            time = clean(time);
            try {
                if (!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") || !time.matches("[0-9]{2}:[0-9]{2}")) {
                    throw new DateTimeParseException("Invalid schedule", date + " " + time, 0);
                }
                LocalDateTime appointment = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time));
                if (appointment.isBefore(LocalDateTime.now(ZoneId.of("Asia/Kolkata")))) {
                    throw new VehicleException("Choose a future registration date and time (IST).");
                }
            } catch (DateTimeParseException e) {
                throw new VehicleException("Enter a valid registration date and time.");
            }
        } else if ("Rejected".equals(status) || "Completed".equals(status)) {
            date = null;
            time = null;
        } else {
            throw new VehicleException("Choose Approve, Reject or Mark completed.");
        }
        try {
            if (!dao.scheduleVehicle(id, date, time, status)) {
                Vehicle current = dao.getVehicleById(id);
                if (current == null) throw new VehicleNotFoundException("Vehicle not found.");
                if ("Completed".equals(status)) {
                    throw new VehicleException("Only an approved request with a saved appointment can be completed.");
                }
                throw new VehicleException("Completed registrations cannot be rescheduled or rejected.");
            }
        } catch (SQLException e) {
            throw databaseError("Unable to update registration schedule.", e);
        }
    }

    @Override
    public Vehicle getVehicleById(int id) throws VehicleException {
        validateId(id);
        try {
            Vehicle vehicle = dao.getVehicleById(id);
            if (vehicle == null) {
                throw new VehicleNotFoundException("Vehicle not found.");
            }
            return vehicle;
        } catch (SQLException e) {
            throw databaseError("Unable to load vehicle.", e);
        }
    }

    @Override
    public void updateVehicle(Vehicle vehicle) throws VehicleException {
        validateId(vehicle.getId());
        validate(vehicle);
        try {
            if (!dao.updateVehicle(vehicle)) {
                throw new VehicleNotFoundException("Vehicle not found.");
            }
        } catch (SQLException e) {
            throw databaseError("Unable to update vehicle.", e);
        }
    }

    @Override
    public void deleteVehicle(int id) throws VehicleException {
        validateId(id);
        try {
            if (!dao.deleteVehicle(id)) {
                throw new VehicleNotFoundException("Vehicle not found.");
            }
        } catch (SQLException e) {
            throw databaseError("Unable to delete vehicle.", e);
        }
    }
}
