package com.demo.exceptions;

public class VehicleNotFoundException extends VehicleException {
    private static final long serialVersionUID = 1L;

    public VehicleNotFoundException(String message) {
        super(message);
    }
}
