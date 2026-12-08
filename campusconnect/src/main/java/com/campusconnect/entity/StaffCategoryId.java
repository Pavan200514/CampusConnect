
package com.campusconnect.entity;

import java.io.Serializable;
import java.util.Objects;

public class StaffCategoryId implements Serializable {

    private Long staffId;
    private String category;

    public StaffCategoryId() {
    }

    public StaffCategoryId(Long staffId, String category) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StaffCategoryId)) return false;
        StaffCategoryId that = (StaffCategoryId) o;
        return Objects.equals(staffId, that.staffId)
                && Objects.equals(category, that.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(staffId, category);
    }
}

