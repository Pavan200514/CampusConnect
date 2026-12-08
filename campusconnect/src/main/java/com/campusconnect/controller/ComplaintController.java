package com.campusconnect.controller;

import com.campusconnect.dto.ComplaintRequest;
import com.campusconnect.dto.ComplaintResponse;
import com.campusconnect.dto.StatusUpdateRequest;
import com.campusconnect.entity.Complaint;
import com.campusconnect.entity.ComplaintStatusHistory;
import org.springframework.web.bind.annotation.RequestBody;
import com.campusconnect.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnect.service.ComplaintStatusHistoryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.campusconnect.dto.DuplicateCheckRequest;
import com.campusconnect.dto.DuplicateCheckResponse;

@RestController
@RequestMapping("/api/complaints")
@SecurityRequirement(name = "bearerAuth")
public class ComplaintController {
    private final ComplaintService complaintService;
    private final ComplaintStatusHistoryService historyService;

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComplaintResponse createComplaint(
            @Valid @RequestBody ComplaintRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Complaint complaint = new Complaint();

        complaint.setTitle(request.getTitle());
        complaint.setDescription(request.getDescription());
        complaint.setCategory(request.getCategory());

        Complaint savedComplaint = complaintService.createComplaint(
                complaint, userDetails.getUsername()
        );

        ComplaintResponse response = new ComplaintResponse(
                savedComplaint.getId(),
                savedComplaint.getTitle(),
                savedComplaint.getDescription(),
                savedComplaint.getCategory(),
                savedComplaint.getPriority(),
                savedComplaint.getStatus()
        );

        response.setAiSummary(savedComplaint.getAiSummary());

        return response;
    }
    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/my")
    public List<Complaint> getMyComplaints(
            @AuthenticationPrincipal UserDetails userDetails) {

        return complaintService.getMyComplaints(
                userDetails.getUsername()
        );
    }


    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    @GetMapping
    public List<Complaint> getAllComplaints(){
        return complaintService.getAllComplaints();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ComplaintResponse updateComplaintStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails){
        Complaint updated=complaintService.updateComplaintStatus(
                id,request,userDetails.getUsername());
        ComplaintResponse response = new ComplaintResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getDescription(),
                updated.getCategory(),
                updated.getPriority(),
                updated.getStatus()
        );

        response.setAiSummary(updated.getAiSummary());

        return response;
    }
    public ComplaintController(
            ComplaintService complaintService,
            ComplaintStatusHistoryService historyService){
        this.complaintService=complaintService;
        this.historyService=historyService;
    }
    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('STUDENT', 'STAFF', 'ADMIN')")
    public List<ComplaintStatusHistory> getComplaintHistory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        boolean isStudent = userDetails.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_STUDENT"));

        if (isStudent &&
                !complaintService.isComplaintOwnedByStudent(
                        id, userDetails.getUsername())) {

            throw new AccessDeniedException(
                    "You cannot access another student's complaint history");
        }

        return historyService.getHistoryByComplaintId(id);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/duplicates/check")
    public DuplicateCheckResponse checkDuplicates(
            @Valid @RequestBody DuplicateCheckRequest request) {

        return complaintService.checkForDuplicates(
                request.getTitle(),
                request.getDescription()
        );
    }

}
