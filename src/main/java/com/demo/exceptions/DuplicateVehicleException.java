package com.demo.exceptions;

public class DuplicateVehicleException extends VehicleException {
    private static final long serialVersionUID = 1L;

    public DuplicateVehicleException(String message) {
        super(message);
    }
}
