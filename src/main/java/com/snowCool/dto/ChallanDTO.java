package com.snowCool.dto;

import java.util.List;
import com.snowCool.model.ChallanType;

public class ChallanDTO {
    private int id;
    private int customerId;
    private String customerName;
    private String contactNumber;
    private String siteLocation;
    private String vehicleNumber;
    private String driverName;
    private String transporter;
    private String challanNumber;
    private List<ChallanItemDTO> items;
    private ChallanType challanType = ChallanType.RECEIVE; // default

    // Getters and setters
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

    public String getTransporter() { return transporter; }
    public void setTransporter(String transporter) { this.transporter = transporter; }

    public String getChallanNumber() { return challanNumber; }
    public void setChallanNumber(String challanNumber) { this.challanNumber = challanNumber; }

    public List<ChallanItemDTO> getItems() { return items; }
    public void setItems(List<ChallanItemDTO> items) { this.items = items; }

    public ChallanType getChallanType() { return challanType; }
    public void setChallanType(ChallanType challanType) { this.challanType = challanType; }
}
