
package com.campusconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "staff_categories")
@IdClass(StaffCategoryId.class)
public class StaffCategory {

    @Id
    @Column(name = "staff_id")
    private Long staffId;

    @Id
    @Column(name = "category", length = 30)
    private String category;

    public StaffCategory() {
    }

    public StaffCategory(Long staffId, String category) {
        this.staffId = staffId;
        this.category = category;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
