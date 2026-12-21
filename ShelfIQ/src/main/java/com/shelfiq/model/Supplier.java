
package com.shelfiq.model;

public class Supplier {

    private int supplierId;
    private String fullName;
    private String email;
    private String phoneNumber;

    public Supplier(
            int supplierId,
            String fullName,
            String email,
            String phoneNumber) {

        this.supplierId = supplierId;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
