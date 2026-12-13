package com.team84.lost_and_found_db.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "item")
@Check(constraints = "status IN ('open', 'found', 'claimed', 'returned') AND (lost_date IS NULL OR found_date IS NULL OR lost_date <= found_date)")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Integer itemId;

    @Column(name = "type", length = 50, nullable = false)
    private String type;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "color", columnDefinition = "varchar(30)[]")
    private String[] color;

    @ColumnDefault("'open'")
    @Column(name = "status", length = 20, nullable = false)
    private String status = "open";

    @Column(name = "lost_date")
    private LocalDate lostDate;

    @Column(name = "found_date")
    private LocalDate foundDate;

    @ManyToOne
    @JoinColumn(name = "lost_location_id", nullable = false)
    private Location lostLocation;

    @ManyToOne
    @JoinColumn(name = "found_location_id", nullable = false)
    private Location foundLocation;

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL)
    private List<Report> reports = new ArrayList<>();

    @OneToMany(mappedBy = "item")
    private List<Claim> claims = new ArrayList<>();

    public Item() {}

    public Item(String type, String[] color, String status, LocalDate lostDate,
                LocalDate foundDate, Location lostLocation, Location foundLocation) {
        this.type = type;
        this.color = color;
        this.status = (status != null) ? status : "open";
        this.lostDate = lostDate;
        this.foundDate = foundDate;
        this.lostLocation = lostLocation;
        this.foundLocation = foundLocation;
    }

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String[] getColor() { return color; }
    public void setColor(String[] color) { this.color = color; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getLostDate() { return lostDate; }
    public void setLostDate(LocalDate lostDate) { this.lostDate = lostDate; }

    public LocalDate getFoundDate() { return foundDate; }
    public void setFoundDate(LocalDate foundDate) { this.foundDate = foundDate; }

    public Location getLostLocation() { return lostLocation; }
    public void setLostLocation(Location lostLocation) { this.lostLocation = lostLocation; }

    public Location getFoundLocation() { return foundLocation; }
    public void setFoundLocation(Location foundLocation) { this.foundLocation = foundLocation; }

    public List<Report> getReports() { return reports; }
    public void setReports(List<Report> reports) { this.reports = reports; }

    public List<Claim> getClaims() { return claims; }
    public void setClaims(List<Claim> claims) { this.claims = claims; }
}
