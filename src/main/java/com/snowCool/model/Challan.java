package com.snowCool.model;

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

    private String siteLocation;
    private String vehicleNumber;
    private String driverName;
    private String transporter;

     private String challanNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "challan_type")
    private ChallanType challanType;

    @OneToMany(mappedBy = "challan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChallanItem> items;


    public Challan() {

    }

    public Challan(int id, Customer customer, String siteLocation, String vehicleNumber, String driverName, String transporter, String challanNumber, List<ChallanItem> items) {
        this.id = id;
        this.customer = customer;
        this.siteLocation = siteLocation;
        this.vehicleNumber = vehicleNumber;
        this.driverName = driverName;
        this.transporter = transporter;
        this.challanNumber = challanNumber;
        this.items = items;
    }

    // Getters and setters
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
    public void setItems(List<ChallanItem> items) { this.items = items; }
}