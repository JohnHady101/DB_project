package com.team84.lost_and_found_db.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.ColumnDefault;
import java.time.LocalDate;

@Entity
@Table(name = "report")
@Check(constraints = "report_type IN ('lost', 'found')")
public class Report {

    @EmbeddedId
    private ReportId id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @MapsId("itemId")
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ColumnDefault("CURRENT_DATE")
    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate = LocalDate.now();

    public Report() {}

    public Report(User user, Item item, String reportType, LocalDate reportDate) {
        this.user = user;
        this.item = item;
        this.reportDate = (reportDate != null) ? reportDate : LocalDate.now();
        this.id = new ReportId(user.getUserId(), item.getItemId(), reportType);
    }

    public ReportId getId() { return id; }
    public void setId(ReportId id) { this.id = id; }

    public String getReportType() { return (id != null) ? id.getReportType() : null; }
    public void setReportType(String reportType) {
        if (id == null) {
            id = new ReportId();
        }
        id.setReportType(reportType);
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }
}
