package com.demo.model;

/** JavaBean used by the DAO, service and JSP views. */
public class Vehicle {
    private int id;
    private Integer userId;
    private String ownerName;
    private String registrationTime;
    private String status;
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getRegistrationTime() { return registrationTime; }
    public String getRegistrationTime12() {
        return registrationTime == null ? "" : java.time.LocalTime.parse(registrationTime)
                .format(java.time.format.DateTimeFormatter.ofPattern("hh:mm", java.util.Locale.ENGLISH));
    }
    public String getRegistrationPeriod() {
        return registrationTime == null ? "" : java.time.LocalTime.parse(registrationTime).getHour() < 12 ? "AM" : "PM";
    }
    public String getRegistrationTimeDisplay() {
        return registrationTime == null ? null : getRegistrationTime12() + " " + getRegistrationPeriod();
    }
    public void setRegistrationTime(String registrationTime) { this.registrationTime = registrationTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    private String vehicleNumber;
    private String brand;
    private String model;
    private String type;
    private String registrationDate; // yyyy-MM-dd (MySQL DATE)

    public Vehicle() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }
}
