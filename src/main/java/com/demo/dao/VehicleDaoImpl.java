package com.demo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalTime;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.demo.model.Vehicle;
import com.demo.util.DBConnection;

public class VehicleDaoImpl implements VehicleDao {
    private static final String SELECT =
            "SELECT v.*, u.name AS owner_name FROM vehicles v LEFT JOIN users u ON v.user_id=u.id";

    private Vehicle mapVehicle(ResultSet rs) throws SQLException {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(rs.getInt("id"));
        vehicle.setVehicleNumber(rs.getString("vehicle_number"));
        vehicle.setBrand(rs.getString("brand"));
        vehicle.setModel(rs.getString("model"));
        vehicle.setType(rs.getString("type"));
        vehicle.setUserId(rs.getObject("user_id", Integer.class));
        vehicle.setOwnerName(rs.getString("owner_name"));
        Date date = rs.getDate("registration_date");
        Time time = rs.getTime("registration_time");
        vehicle.setRegistrationDate(date == null ? null : date.toLocalDate().toString());
        vehicle.setRegistrationTime(time == null ? null : time.toLocalTime().toString());
        vehicle.setStatus(rs.getString("status"));
        return vehicle;
    }

    private void setVehicleFields(PreparedStatement ps, Vehicle vehicle) throws SQLException {
        ps.setString(1, vehicle.getVehicleNumber());
        ps.setString(2, vehicle.getBrand());
        ps.setString(3, vehicle.getModel());
        ps.setString(4, vehicle.getType());

    }

    @Override
    public boolean addVehicle(Vehicle vehicle) throws SQLException {
        String sql = "INSERT INTO vehicles(vehicle_number, brand, model, type, user_id, status, registration_date, registration_time)"
                + " VALUES(?, ?, ?, ?, ?, 'Pending', NULL, NULL)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setVehicleFields(ps, vehicle);
            ps.setInt(5, vehicle.getUserId());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY v.id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                vehicles.add(mapVehicle(rs));
            }
        }
        return vehicles;
    }

    @Override
    public List<Vehicle> getVehiclesByUser(int userId) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE v.user_id=? ORDER BY v.id DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) vehicles.add(mapVehicle(rs));
            }
        }
        return vehicles;
    }

    @Override
    public boolean scheduleVehicle(int id, String date, String time, String status) throws SQLException {
        // Atomic transition: completion keeps the stored appointment, never accepts a new one.
        if ("Completed".equals(status)) {
            String complete = "UPDATE vehicles SET status='Completed' WHERE id=? AND status='Approved'"
                    + " AND registration_date IS NOT NULL AND registration_time IS NOT NULL";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(complete)) {
                ps.setInt(1, id);
                return ps.executeUpdate() == 1;
            }
        }
        String sql = "UPDATE vehicles SET registration_date=?, registration_time=?, status=? WHERE id=? AND status<>'Completed'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, date == null ? null : Date.valueOf(date));
            ps.setTime(2, time == null ? null : Time.valueOf(LocalTime.parse(time)));
            ps.setString(3, status);
            ps.setInt(4, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public Vehicle getVehicleById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE v.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapVehicle(rs) : null;
            }
        }
    }

    @Override
    public boolean updateVehicle(Vehicle vehicle) throws SQLException {
        String sql = "UPDATE vehicles SET vehicle_number=?, brand=?, model=?, type=?"
                + " WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setVehicleFields(ps, vehicle);
            ps.setInt(5, vehicle.getId());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteVehicle(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM vehicles WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
