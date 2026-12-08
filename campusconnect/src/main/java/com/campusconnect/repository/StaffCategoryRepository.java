
package com.campusconnect.repository;

import com.campusconnect.entity.StaffCategory;
import com.campusconnect.entity.StaffCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StaffCategoryRepository
        extends JpaRepository<StaffCategory, StaffCategoryId> {

    List<StaffCategory> findByCategory(String category);

    List<StaffCategory> findByStaffId(Long staffId);

    void deleteByStaffIdAndCategory(Long staffId, String category);
}

