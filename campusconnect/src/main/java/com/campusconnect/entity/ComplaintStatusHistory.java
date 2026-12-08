package com.campusconnect.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="complaint_status_history")
public class ComplaintStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="complaint_id",nullable = false)
    private Complaint complaint;

    @Column(name = "old_status",length=30)
    private String oldStatus;

    @Column(name="new_status",nullable = false,length = 30)
    private String newStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by")
    private User changedBy;

    @Column(name = "remarks")
    private String remark;

    @Column(name = "changed_at",insertable = false,updatable = false)
    private LocalDateTime changedAt;

    public ComplaintStatusHistory(){
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public void setComplaint(Complaint complaint) {
        this.complaint = complaint;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getId() {
        return id;
    }

    public Complaint getComplaint() {
        return complaint;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public String getRemark() {
        return remark;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
