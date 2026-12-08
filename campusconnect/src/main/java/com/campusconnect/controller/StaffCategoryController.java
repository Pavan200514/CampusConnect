
package com.campusconnect.controller;

import com.campusconnect.entity.StaffCategory;
import com.campusconnect.service.StaffCategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.campusconnect.dto.StaffSummaryResponse;
import java.util.List;

@RestController
@RequestMapping("/api/staff-categories")
@PreAuthorize("hasRole('ADMIN')")
public class StaffCategoryController {

    private final StaffCategoryService staffCategoryService;

    public StaffCategoryController(StaffCategoryService staffCategoryService) {
        this.staffCategoryService = staffCategoryService;
    }

    @GetMapping("/staff")
    public List<StaffSummaryResponse> getAllStaff() {
        return staffCategoryService.getAllStaff();
    }

    @GetMapping("/{staffId}")
    public List<StaffCategory> getStaffCategories(
            @PathVariable Long staffId) {
        return staffCategoryService.getStaffCategories(staffId);
    }

    @PostMapping("/{staffId}/{category}")
    @ResponseStatus(HttpStatus.CREATED)
    public StaffCategory addCategory(
            @PathVariable Long staffId,
            @PathVariable String category) {
        return staffCategoryService.addCategory(staffId, category);
    }

    @DeleteMapping("/{staffId}/{category}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCategory(
            @PathVariable Long staffId,
            @PathVariable String category) {
        staffCategoryService.removeCategory(staffId, category);
    }
}
