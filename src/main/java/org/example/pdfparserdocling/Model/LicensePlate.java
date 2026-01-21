package org.example.pdfparserdocling.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;

@Entity
@Table(name="license_plates")
public class LicensePlate {

    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long Id;

    public String licensePlate;
    public String owner;


    public LicensePlate(String licenPlate, String owner) {
        this.licensePlate = licenPlate;
        this.owner = owner;
    }

    public LicensePlate() {

    }

    public Long getId() {
        return Id;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getOwner() {
        return owner;
    }

    public void setId(Long id) {
        Id = id;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }
}
