
package com.campusconnect.service;

import com.campusconnect.dto.AssignmentResponse;
import com.campusconnect.entity.ComplaintAssignment;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.repository.ComplaintAssignmentRepository;
import com.campusconnect.repository.ComplaintRepository;
import com.campusconnect.repository.ComplaintStatusHistoryRepository;
import com.campusconnect.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import com.campusconnect.entity.Complaint;
import com.campusconnect.entity.ComplaintStatusHistory;
import com.campusconnect.entity.User;
import com.campusconnect.dto.AssignmentRequest;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnect.service.NotificationService;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ComplaintAssignmentService {
    @PersistenceContext
    private EntityManager entityManager;

    private final ComplaintAssignmentRepository assignmentRepository;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    public ComplaintAssignmentService(
            ComplaintAssignmentRepository assignmentRepository,
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            ComplaintStatusHistoryRepository complaintStatusHistoryRepository,
            AuditLogService auditLogService,
            NotificationService notificationService) {

        this.assignmentRepository = assignmentRepository;
        this.complaintRepository=complaintRepository;
        this.userRepository=userRepository;
        this.complaintStatusHistoryRepository=complaintStatusHistoryRepository;
        this.auditLogService=auditLogService;
        this.notificationService=notificationService;
    }

    public ComplaintAssignment createAssignment(
            ComplaintAssignment assignment) {
        return assignmentRepository.save(assignment);
    }

    public List<ComplaintAssignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public Optional<ComplaintAssignment> getAssignmentById(Long id) {
        return assignmentRepository.findById(id);
    }

    public void deleteAssignment(Long id) {
        assignmentRepository.deleteById(id);
    }


    @Transactional
    public ComplaintAssignment assignComplaint(
            Long complaintId,
            AssignmentRequest request,
            String adminEmail) {

        // 1. Find the complaint
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Complaint not found"));

        // 2. Find and validate staff member
        User staff = userRepository.findById(request.getAssignedToUserId())
                .orElseThrow(() ->
                        new RuntimeException("Staff member not found"));

        if (!"STAFF".equals(staff.getRole())) {
            throw new IllegalArgumentException(
                    "Only staff member can be assigned complaints");
        }

        // 3. Find and validate admin
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() ->
                        new RuntimeException("Admin not found"));

        if (!"ADMIN".equals(admin.getRole())) {
            throw new IllegalArgumentException(
                    "Only admin can assign complaints");
        }

        // 4. Check complaint status
        String oldStatus = complaint.getStatus();

        if (!"SUBMITTED".equals(oldStatus)) {
            throw new IllegalStateException(
                    "Only submitted complaints can be assigned");
        }

        // 5. Create assignment
        ComplaintAssignment assignment = new ComplaintAssignment();
        assignment.setComplaint(complaint);
        assignment.setAssignedTo(staff);
        assignment.setAssignedBy(admin);
        assignment.setRemarks(request.getRemarks());

        ComplaintAssignment savedAssignment =
                assignmentRepository.saveAndFlush(assignment);

        // 6. Update complaint status
        complaint.setStatus("ASSIGNED");
        complaintRepository.save(complaint);

        // 7. Create status history
        ComplaintStatusHistory history = new ComplaintStatusHistory();

        history.setComplaint(complaint);
        history.setOldStatus(oldStatus);
        history.setNewStatus("ASSIGNED");
        history.setChangedBy(admin);
        history.setRemark("Complaint assigned to " + staff.getName());

        complaintStatusHistoryRepository.save(history);

        // 8. Return the completed assignment
        entityManager.refresh(savedAssignment);
        notificationService.sendNotification(
                staff,
                "New Complaint Assigned",
                "Complaint #"+complaintId +
                        "has been assigned to you.",
                "ASSIGNMENT"
        );
        notificationService.sendNotification(
                complaint.getStudent(),
                "Complaint Assigned",
                "Your complaint #" + complaintId +
                        " has been assigned to " + staff.getName() + ".",
                "ASSIGNMENT"
        );
        auditLogService.logAction(
                admin,
                "COMPLAINT",
                complaintId,
                "COMPLAINT_ASSIGNED",
                oldStatus,
                "Assigned to " + staff.getName()
                        + " (ID: " + staff.getId() + ")"
        );

        return savedAssignment;
    }



    public AssignmentResponse mapToResponse(ComplaintAssignment assignment) {

        AssignmentResponse response = new AssignmentResponse();

        response.setId(assignment.getId());

        response.setComplaintId(
                assignment.getComplaint().getId()
        );

        response.setComplaintTitle(
                assignment.getComplaint().getTitle()
        );

        response.setAssignedToUserId(
                assignment.getAssignedTo().getId()
        );

        response.setAssignedToName(
                assignment.getAssignedTo().getName()
        );

        response.setAssignedByUserId(
                assignment.getAssignedBy().getId()
        );

        response.setAssignedByName(
                assignment.getAssignedBy().getName()
        );

        response.setRemarks(assignment.getRemarks());
        response.setAssignedAt(assignment.getAssignedAt());

        return response;
    }

    public List<AssignmentResponse> getMyAssignments(String staffEmail) {

        List<ComplaintAssignment> assignments =
                assignmentRepository
                        .findByAssignedToEmailAndUnassignedAtIsNullOrderByAssignedAtDesc(
                                staffEmail
                        );

        return assignments.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public ComplaintAssignment reassignComplaint(
            Long complaintId,
            AssignmentRequest request,
            String adminEmail) {

        // 1. Find complaint
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Complaint not found"));

        // 2. Allow reassignment only when status is ASSIGNED
        if (!"ASSIGNED".equals(complaint.getStatus())) {
            throw new IllegalStateException(
                    "Only assigned complaints can be reassigned");
        }

        // 3. Find new staff member
        User newStaff = userRepository.findById(
                        request.getAssignedToUserId())
                .orElseThrow(() ->
                        new RuntimeException("Staff member not found"));

        if (!"STAFF".equals(newStaff.getRole())) {
            throw new IllegalArgumentException(
                    "Only staff members can be assigned complaints");
        }

        // 4. Verify admin
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() ->
                        new RuntimeException("Admin not found"));

        if (!"ADMIN".equals(admin.getRole())) {
            throw new IllegalArgumentException(
                    "Only admin can reassign complaints");
        }

        // 5. Find current active assignment
        ComplaintAssignment currentAssignment =
                assignmentRepository
                        .findByComplaintIdAndUnassignedAtIsNull(complaintId)
                        .orElseThrow(() ->
                                new RuntimeException("Active assignment not found"));

        if (currentAssignment.getAssignedTo().getId()
                .equals(newStaff.getId())) {
            throw new IllegalArgumentException(
                    "Complaint is already assigned to this staff member");
        }

        // 6. Close previous assignment
        currentAssignment.setUnassignedAt(LocalDateTime.now());
        assignmentRepository.save(currentAssignment);

        // 7. Create new assignment
        ComplaintAssignment newAssignment = new ComplaintAssignment();
        newAssignment.setComplaint(complaint);
        newAssignment.setAssignedTo(newStaff);
        newAssignment.setAssignedBy(admin);
        newAssignment.setRemarks(request.getRemarks());

        ComplaintAssignment savedAssignment =
                assignmentRepository.saveAndFlush(newAssignment);

        entityManager.refresh(savedAssignment);
        // Record reassignment in complaint status history
        ComplaintStatusHistory history = new ComplaintStatusHistory();

        history.setComplaint(complaint);
        history.setOldStatus("ASSIGNED");
        history.setNewStatus("ASSIGNED");
        history.setChangedBy(admin);
        history.setRemark(
                "Complaint reassigned from "
                        + currentAssignment.getAssignedTo().getName()
                        + " to "
                        + newStaff.getName()
        );

        complaintStatusHistoryRepository.save(history);
        notificationService.sendNotification(
                newStaff,
                "Complaint Ressigned",
                "Complaint #" +complaintId+
                        "has been reassigned to you.",
                "REASSIGNMENT"
        );
        notificationService.sendNotification(
                complaint.getStudent(),
                "Complaint Reassigned",
                "Your complaint #" + complaintId +
                        " has been reassigned to " + newStaff.getName() + ".",
                "REASSIGNMENT"
        );

        assignmentRepository.save(currentAssignment);
        auditLogService.logAction(
                admin,
                "COMPLAINT",
                complaintId,
                "COMPLAINT_REASSIGNED",
                currentAssignment.getAssignedTo().getName()
                        + " (ID: " + currentAssignment.getAssignedTo().getId() + ")",
                newStaff.getName()
                        + " (ID: " + newStaff.getId() + ")"
        );
        return savedAssignment;
    }
}
