package com.snowCool.dto;

public class CustomerDTO {
	
	private int id;
	private String name;
    private String address;
    private String contactNumber;
    private String email;

    // Getters and setters
    public int getId() {return id;}
  	public void setId(int id) {this.id = id;}
  	
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}

