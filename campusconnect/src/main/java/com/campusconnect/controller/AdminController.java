package com.campusconnect.controller;

import com.campusconnect.dto.StaffCreateRequest;
import com.campusconnect.dto.UserResponse;
import com.campusconnect.service.AdminService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {
    private  final AdminService adminService;
    public AdminController(AdminService adminService){
        this.adminService=adminService;
    }
    @PostMapping("/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse createStaff(
            @Valid @RequestBody StaffCreateRequest request){
        return adminService.createStaff(request);
    }
    @GetMapping("/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllStaff() {
        return adminService.getAllStaff();
    }
}
