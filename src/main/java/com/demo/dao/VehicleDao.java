package com.demo.dao;

import java.sql.SQLException;
import java.util.List;

import com.demo.model.Vehicle;

public interface VehicleDao {
    boolean addVehicle(Vehicle vehicle) throws SQLException;

    List<Vehicle> getVehiclesByUser(int userId) throws SQLException;

    boolean scheduleVehicle(int id, String date, String time, String status) throws SQLException;

    List<Vehicle> getAllVehicles() throws SQLException;

    Vehicle getVehicleById(int id) throws SQLException;

    boolean updateVehicle(Vehicle vehicle) throws SQLException;

    boolean deleteVehicle(int id) throws SQLException;
}
