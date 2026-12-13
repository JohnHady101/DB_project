package com.team84.lost_and_found_db.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.ColumnDefault;
import java.time.LocalDate;

@Entity
@Table(name = "claim")
@Check(constraints = "status IN ('pending', 'approved', 'rejected')")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "claim_id")
    private Integer claimId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;

    @ManyToOne
    @JoinColumn(name = "delivery_location_id", nullable = false)
    private Location deliveryLocation;

    @ColumnDefault("CURRENT_DATE")
    @Column(name = "claim_date", nullable = false)
    private LocalDate claimDate = LocalDate.now();

    @ColumnDefault("'pending'")
    @Column(name = "status", length = 20, nullable = false)
    private String status = "pending";

    @Column(name = "proof", columnDefinition = "TEXT")
    private String proof;

    public Claim() {}

    public Claim(User user, Item item, Location deliveryLocation, LocalDate claimDate,
                 String status, String proof) {
        this.user = user;
        this.item = item;
        this.deliveryLocation = deliveryLocation;
        this.claimDate = (claimDate != null) ? claimDate : LocalDate.now();
        this.status = (status != null) ? status : "pending";
        this.proof = proof;
    }

    public Integer getClaimId() { return claimId; }
    public void setClaimId(Integer claimId) { this.claimId = claimId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }

    public Location getDeliveryLocation() { return deliveryLocation; }
    public void setDeliveryLocation(Location deliveryLocation) { this.deliveryLocation = deliveryLocation; }

    public LocalDate getClaimDate() { return claimDate; }
    public void setClaimDate(LocalDate claimDate) { this.claimDate = claimDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getProof() { return proof; }
    public void setProof(String proof) { this.proof = proof; }
}
