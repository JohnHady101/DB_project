package com.team84.lost_and_found_db.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "location")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Integer locationId;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "street", length = 150)
    private String street;

    @Column(name = "landmark", length = 150)
    private String landmark;

    @OneToMany(mappedBy = "lostLocation")
    private List<Item> lostItems = new ArrayList<>();

    @OneToMany(mappedBy = "foundLocation")
    private List<Item> foundItems = new ArrayList<>();

    @OneToMany(mappedBy = "deliveryLocation")
    private List<Claim> deliveries = new ArrayList<>();

    public Location() {}

    public Location(String city, String street, String landmark) {
        this.city = city;
        this.street = street;
        this.landmark = landmark;
    }

    public Integer getLocationId() { return locationId; }
    public void setLocationId(Integer locationId) { this.locationId = locationId; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public List<Item> getLostItems() { return lostItems; }
    public void setLostItems(List<Item> lostItems) { this.lostItems = lostItems; }

    public List<Item> getFoundItems() { return foundItems; }
    public void setFoundItems(List<Item> foundItems) { this.foundItems = foundItems; }

    public List<Claim> getDeliveries() { return deliveries; }
    public void setDeliveries(List<Claim> deliveries) { this.deliveries = deliveries; }
}