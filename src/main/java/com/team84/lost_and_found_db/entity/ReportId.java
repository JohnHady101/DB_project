package com.team84.lost_and_found_db.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ReportId implements Serializable {

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "item_id")
    private Integer itemId;

    @Column(name = "report_type", length = 10)
    private String reportType;

    public ReportId() {}

    public ReportId(Integer userId, Integer itemId, String reportType) {
        this.userId = userId;
        this.itemId = itemId;
        this.reportType = reportType;
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReportId that)) return false;
        return Objects.equals(userId, that.userId) &&
               Objects.equals(itemId, that.itemId) &&
               Objects.equals(reportType, that.reportType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, itemId, reportType);
    }
}