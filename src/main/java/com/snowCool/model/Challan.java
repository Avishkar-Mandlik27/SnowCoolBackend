package com.snowCool.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "challan")
public class Challan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "site_location")
    private String siteLocation;

    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "driver_name")
    private String driverName;

    // private long driverPhoneNo; // commented out in original
    
    @Column(name = "driver_phone_no")
    private String driverNumber;

	private String transporter;

    @Column(name = "challan_number")
    private String challanNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "challan_type")
    private ChallanType challanType;

    @OneToMany(mappedBy = "challan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChallanItem> items;

    // Map exactly to DB column and allow nulls; accept JSON alias "mobileNumber"
    @Column(name = "customer_phone_no", nullable = false)
    @JsonAlias({"mobileNumber", "customerPhoneNo"})
    private String customerPhoneNo;
    
    private String date;

   

	public Challan() {
    }

    public Challan(int id,
                   Customer customer,
                   String siteLocation,
                   String vehicleNumber,
                   String driverName,
                   String transporter,
                   String challanNumber,
                   List<ChallanItem> items,
                   String customerPhoneNo) {
        this.id = id;
        this.customer = customer;
        this.siteLocation = siteLocation;
        this.vehicleNumber = vehicleNumber;
        this.driverName = driverName;
        this.transporter = transporter;
        this.challanNumber = challanNumber;
        this.items = items;
        this.customerPhoneNo = customerPhoneNo;
    }

    // --- Getters and setters ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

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

    public ChallanType getChallanType() { return challanType; }
    public void setChallanType(ChallanType challanType) { this.challanType = challanType; }

    public List<ChallanItem> getItems() { return items; }
    public void setItems(List<ChallanItem> items) {
        this.items = items;
        if (items != null) {
            for (ChallanItem item : items) {
                item.setChallan(this); // ensure bidirectional link if needed
            }
        }
    }

    public String getCustomerPhoneNo() { return customerPhoneNo; }
    public void setCustomerPhoneNo(String customerPhoneNo) { this.customerPhoneNo = customerPhoneNo; }

  
    @JsonProperty("mobileNumber")
    public void setMobileNumber(String mobileNumber) {
        if (mobileNumber == null) {
            this.customerPhoneNo = null;
            return;
        }
        String digits = mobileNumber.replaceAll("\\D", "");
        this.customerPhoneNo = digits.isEmpty() ? null : digits;
    }
    public String getDriverNumber() {return driverNumber;}

	public void setDriverNumber(String driverNumber) {this.driverNumber = driverNumber;}
	
	public String getDate() {return date;}

	public void setDate(String date) {this.date = date;}
}