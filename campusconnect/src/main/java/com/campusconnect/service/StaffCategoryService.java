
package com.campusconnect.service;

import com.campusconnect.entity.StaffCategory;
import com.campusconnect.entity.User;
import com.campusconnect.repository.StaffCategoryRepository;
import com.campusconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnect.dto.StaffSummaryResponse;

import java.util.List;
import java.util.Set;

@Service
public class StaffCategoryService {

    private static final Set<String> VALID_CATEGORIES = Set.of(
            "HOSTEL",
            "ACADEMIC",
            "INFRASTRUCTURE",
            "TRANSPORT",
            "OTHER"
    );

    private final StaffCategoryRepository staffCategoryRepository;
    private final UserRepository userRepository;

    public StaffCategoryService(
            StaffCategoryRepository staffCategoryRepository,
            UserRepository userRepository) {
        this.staffCategoryRepository = staffCategoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public StaffCategory addCategory(Long staffId, String category) {

        String normalizedCategory = category.trim().toUpperCase();

        if (!VALID_CATEGORIES.contains(normalizedCategory)) {
            throw new IllegalArgumentException("Invalid complaint category");
        }

        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff member not found"));

        if (!"STAFF".equals(staff.getRole())) {
            throw new IllegalArgumentException("Only staff members can have expertise categories");
        }

        if (staffCategoryRepository.existsById(
                new com.campusconnect.entity.StaffCategoryId(
                        staffId, normalizedCategory))) {
            throw new IllegalArgumentException("Category already assigned to this staff member");
        }

        return staffCategoryRepository.save(
                new StaffCategory(staffId, normalizedCategory)
        );
    }

    public List<StaffCategory> getStaffCategories(Long staffId) {

        return staffCategoryRepository.findByStaffId(staffId);
    }

    @Transactional
    public void removeCategory(Long staffId, String category) {

        String normalizedCategory = category.trim().toUpperCase();

        staffCategoryRepository.deleteByStaffIdAndCategory(
                staffId, normalizedCategory
        );
    }

    public List<StaffSummaryResponse> getAllStaff() {

        return userRepository.findByRole("STAFF")
                .stream()
                .map(staff -> new StaffSummaryResponse(
                        staff.getId(),
                        staff.getName(),
                        staff.getEmail()
                ))
                .toList();
    }
}

