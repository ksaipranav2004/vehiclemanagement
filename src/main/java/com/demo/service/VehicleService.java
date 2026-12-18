package com.demo.service;

import java.util.List;

import com.demo.exceptions.VehicleException;
import com.demo.model.Vehicle;

public interface VehicleService {
    void addVehicle(Vehicle vehicle) throws VehicleException;

    List<Vehicle> getVehiclesByUser(int userId) throws VehicleException;

    void scheduleVehicle(int id, String date, String time, String status) throws VehicleException;

    List<Vehicle> getAllVehicles() throws VehicleException;

    Vehicle getVehicleById(int id) throws VehicleException;

    void updateVehicle(Vehicle vehicle) throws VehicleException;

    void deleteVehicle(int id) throws VehicleException;
}
