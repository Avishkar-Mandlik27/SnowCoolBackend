package com.snowCool.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.snowCool.model.ChallanType;
import jakarta.validation.constraints.*;

import java.util.List;

public class ChallanDTO {

    private int id;

    @Positive(message = "Customer ID must be a positive number")
    private int customerId;

    @NotBlank(message = "Customer name cannot be empty")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Customer name must contain only letters and spaces")
    private String customerName;

    @NotBlank(message = "Customer contact number cannot be empty")
    @Pattern(regexp = "^[0-9]{10}$", message = "Customer contact number must be a valid 10-digit number")
    private String contactNumber;

    @NotBlank(message = "Site location cannot be empty")
    @Size(max = 100, message = "Site location cannot exceed 100 characters")
    private String siteLocation;

    @NotBlank(message = "Vehicle number cannot be empty")
    @Pattern(
        regexp = "(^[A-Z]{2}[0-9]{1,2}[A-Z]{1,2}[0-9]{4}$)|(^[0-9]{2}BH[0-9]{4}[A-Z]{1,2}$)",
        message = "Vehicle number must be valid (e.g., MH12AB1234 or 22BH1234AA)"
    )
    private String vehicleNumber;

    @NotBlank(message = "Driver name cannot be empty")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Driver name must contain only letters and spaces")
    private String driverName;

    @NotBlank(message = "Driver number cannot be empty")
    @Pattern(regexp = "^[0-9]{10}$", message = "Driver number must be a valid 10-digit number")
    private String driverNumber;

    @NotBlank(message = "Transporter name cannot be empty")
    @Size(max = 50, message = "Transporter name cannot exceed 50 characters")
    private String transporter;

    @NotBlank(message = "Challan number cannot be empty")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Challan number must contain only letters, digits, underscores or hyphens")
    private String challanNumber;

    @NotNull(message = "Challan items cannot be null")
    @Size(min = 1, message = "At least one challan item must be provided")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<ChallanItemDTO> items;

    @NotNull(message = "Challan type cannot be null")
    private ChallanType challanType = ChallanType.RECEIVE;

    // DATE ADDED AS STRING (yyyy-MM-dd)
    @NotBlank(message = "Date is required")
    @Pattern(
        regexp = "^\\d{4}-\\d{2}-\\d{2}$",
        message = "Date must be in format yyyy-MM-dd (e.g., 2025-11-03)"
    )
    private String date;

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getSiteLocation() { return siteLocation; }
    public void setSiteLocation(String siteLocation) { this.siteLocation = siteLocation; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getDriverNumber() { return driverNumber; }
    public void setDriverNumber(String driverNumber) { this.driverNumber = driverNumber; }

    public String getTransporter() { return transporter; }
    public void setTransporter(String transporter) { this.transporter = transporter; }

    public String getChallanNumber() { return challanNumber; }
    public void setChallanNumber(String challanNumber) { this.challanNumber = challanNumber; }

    public List<ChallanItemDTO> getItems() { return items; }
    public void setItems(List<ChallanItemDTO> items) { this.items = items; }

    public ChallanType getChallanType() { return challanType; }
    public void setChallanType(ChallanType challanType) { this.challanType = challanType; }

    // DATE GETTER & SETTER
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}