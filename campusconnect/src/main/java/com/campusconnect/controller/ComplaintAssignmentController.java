package com.campusconnect.controller;
import com.campusconnect.dto.AssignmentRequest;
import com.campusconnect.dto.AssignmentResponse;
import com.campusconnect.entity.ComplaintAssignment;
import com.campusconnect.service.ComplaintAssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.campusconnect.service.StaffRecommendationService;
import com.campusconnect.dto.StaffRecommendationResponse;
import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@SecurityRequirement(name = "bearerAuth")
public class ComplaintAssignmentController {
    private final ComplaintAssignmentService assignmentService;
    private final StaffRecommendationService recommendationService;
    public ComplaintAssignmentController(
            ComplaintAssignmentService assignmentService,
            StaffRecommendationService recommendationService) {

        this.assignmentService = assignmentService;
        this.recommendationService = recommendationService;
    }

    @PostMapping("/{complaintId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse assignComplaint(
            @PathVariable Long complaintId,
            @Valid @RequestBody AssignmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        ComplaintAssignment assignment =
                assignmentService.assignComplaint(
                        complaintId,
                        request,
                        userDetails.getUsername()
                );

        return assignmentService.mapToResponse(assignment);
    }


    @GetMapping("/my")
    @PreAuthorize("hasRole('STAFF')")
    public List<AssignmentResponse> getMyAssignments(
            @AuthenticationPrincipal UserDetails userDetails) {

        return assignmentService.getMyAssignments(
                userDetails.getUsername()
        );
    }

    @PutMapping("/{complaintId}/reassign")
    @PreAuthorize("hasRole('ADMIN')")
    public AssignmentResponse reassignComplaint(
            @PathVariable Long complaintId,
            @Valid @RequestBody AssignmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        ComplaintAssignment assignment =
                assignmentService.reassignComplaint(
                        complaintId,
                        request,
                        userDetails.getUsername());

        return assignmentService.mapToResponse(assignment);
    }
    @GetMapping("/{complaintId}/recommendation")
    @PreAuthorize("hasRole('ADMIN')")
    public StaffRecommendationResponse recommendStaff(
            @PathVariable Long complaintId) {

        return recommendationService.recommendStaff(complaintId);
    }


}
