package com.campusconnect.service;

import com.campusconnect.entity.Complaint;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.repository.ComplaintAssignmentRepository;
import com.campusconnect.repository.ComplaintRepository;
import org.springframework.stereotype.Service;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnect.repository.ComplaintStatusHistoryRepository;
import com.campusconnect.entity.ComplaintStatusHistory;
import com.campusconnect.dto.StatusUpdateRequest;
import com.campusconnect.service.AuditLogService;
import com.campusconnect.service.NotificationService;
import org.springframework.context.ApplicationEventPublisher;
import com.campusconnect.event.ComplaintSubmittedEvent;
import java.util.List;
import java.util.Optional;
import com.campusconnect.dto.DuplicateCandidate;
import com.campusconnect.dto.DuplicateCheckResponse;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final ComplaintAssignmentRepository assignmentRepository;
    private final ComplaintStatusHistoryRepository historyRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher eventPublisher;
    private final AiDuplicateClient aiDuplicateClient;
    private final AiSummarizationClient aiSummarizationClient;

    public ComplaintService(ComplaintRepository complaintRepository,
                            UserRepository userRepository,
                            ComplaintStatusHistoryRepository historyRepository,
                            ComplaintAssignmentRepository assignmentRepository,
                            AuditLogService auditLogService,
                            NotificationService notificationService,
                            ApplicationEventPublisher eventPublisher,
                            AiDuplicateClient aiDuplicateClient,
                            AiSummarizationClient aiSummarizationClient){
        this.complaintRepository=complaintRepository;
        this.userRepository=userRepository;
        this.historyRepository=historyRepository;
        this.assignmentRepository=assignmentRepository;
        this.auditLogService=auditLogService;
        this.notificationService=notificationService;
        this.eventPublisher=eventPublisher;
        this.aiDuplicateClient=aiDuplicateClient;
        this.aiSummarizationClient=aiSummarizationClient;

    }

    @Transactional
    public Complaint createComplaint(
            Complaint complaint, String studentEmail) {

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found"));

        complaint.setStudent(student);

        // Save complaint
        Complaint savedComplaint = complaintRepository.save(complaint);

        // Generate AI summary for long complaints
        if (savedComplaint.getDescription() != null
                && savedComplaint.getDescription().length() > 250) {

            try {
                String summary = aiSummarizationClient.summarizeComplaint(
                        savedComplaint.getDescription()
                );

                savedComplaint.setAiSummary(summary);
                savedComplaint = complaintRepository.save(savedComplaint);

            } catch (Exception e) {
                System.err.println(
                        "AI summarization failed: " + e.getMessage()
                );
            }
        }

        // Create initial status history
        ComplaintStatusHistory history = new ComplaintStatusHistory();

        history.setComplaint(savedComplaint);
        history.setOldStatus(null);
        history.setNewStatus("SUBMITTED");
        history.setChangedBy(student);
        history.setRemark("Complaint submitted");

        historyRepository.save(history);

        // Record audit log
        auditLogService.logAction(
                student,
                "COMPLAINT",
                savedComplaint.getId(),
                "COMPLAINT_CREATED",
                null,
                savedComplaint.getTitle()
        );
        // Trigger AI analysis after the complaint transaction commits
        eventPublisher.publishEvent(
                new ComplaintSubmittedEvent(savedComplaint)
        );

        return savedComplaint;
    }

    public DuplicateCheckResponse checkForDuplicates(
            String title,
            String description) {

        // 1. Retrieve existing complaints
        List<Complaint> existingComplaints =
                complaintRepository
                        .findTop100ByStatusNotOrderByCreatedAtDesc("CLOSED");

        // 2. Convert them into DTOs
        List<DuplicateCandidate> candidates =
                existingComplaints.stream()
                        .map(complaint -> new DuplicateCandidate(
                                complaint.getId(),
                                complaint.getTitle(),
                                complaint.getDescription()
                        ))
                        .toList();

        // 3. Combine new complaint title and description
        String complaintText = title + " " + description;

        // 4. Ask Python AI to identify similar complaints
        return aiDuplicateClient.checkDuplicates(
                complaintText,
                candidates
        );
    }

    public List<Complaint> getMyComplaints(String email) {
        return complaintRepository.findByStudentEmail(email);
    }

    public Complaint createComplaint(Complaint complaint){
        return complaintRepository.save(complaint);
    }
    public List<Complaint> getAllComplaints(){
        return  complaintRepository.findAll();
    }
    public Optional<Complaint> getComplaintById(Long id){
        return complaintRepository.findById(id);
    }
    public void deleteComplaint(Long id){
        complaintRepository.deleteById(id);
    }


    @Transactional
    public Complaint updateComplaintStatus(
            Long complaintId,
            StatusUpdateRequest request,
            String staffEmail) {

        // 1. Find the complaint
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Complaint not found"));

        // 2. Find the logged-in user
        User staff = userRepository.findByEmail(staffEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // 3. Check staff assignment
        if ("STAFF".equals(staff.getRole())) {

            boolean isAssigned =
                    assignmentRepository
                            .existsByComplaintIdAndAssignedToEmailAndUnassignedAtIsNull(
                                    complaintId, staffEmail);

            if (!isAssigned) {
                throw new IllegalArgumentException(
                        "You are not assigned to this complaint");
            }

        } else if (!"ADMIN".equals(staff.getRole())) {

            throw new IllegalArgumentException(
                    "Only staff or admin can update complaint status");
        }
        // Only Admin can close a complaint
        if ("CLOSED".equals(request.getStatus())
                && !"ADMIN".equals(staff.getRole())) {

            throw new IllegalArgumentException(
                    "Only admin can close a complaint");
        }

        // 4. Store old status
        String oldStatus = complaint.getStatus();

        // 5. Validate status transition
        validateStatusTransition(oldStatus, request.getStatus());

        // 6. Update complaint status
        complaint.setStatus(request.getStatus());

        Complaint updatedComplaint = complaintRepository.save(complaint);

        // 7. Create status history
        ComplaintStatusHistory history = new ComplaintStatusHistory();

        history.setComplaint(complaint);
        history.setOldStatus(oldStatus);
        history.setNewStatus(request.getStatus());
        history.setChangedBy(staff);
        history.setRemark(request.getRemarks());

        historyRepository.save(history);
        notificationService.sendNotification(
                complaint.getStudent(),
                "Complaint Status Updated",
                "Your complaint #" + complaintId +
                        " status changed from " + oldStatus +
                        " to " + request.getStatus() + ".",
                "STATUS_UPDATE"
        );
        auditLogService.logAction(
                staff,
                "COMPLAINT",
                complaintId,
                "STATUS_UPDATED",
                oldStatus,
                request.getStatus()
        );

        return updatedComplaint;
    }

    private void validateStatusTransition(
            String oldStatus, String newStatus) {

        boolean valid =
                (oldStatus.equals("SUBMITTED")
                        && newStatus.equals("ASSIGNED"))
                        ||
                        (oldStatus.equals("ASSIGNED")
                                && newStatus.equals("IN_PROGRESS"))
                        ||
                        (oldStatus.equals("IN_PROGRESS")
                                && newStatus.equals("RESOLVED"))
                        ||
                        (oldStatus.equals("RESOLVED")
                                && newStatus.equals("CLOSED"));

        if (!valid) {
            throw new IllegalArgumentException(
                    "Invalid complaint status transition");
        }
    }
    @Transactional(readOnly = true)
    public boolean isComplaintOwnedByStudent(
            Long complaintId, String studentEmail) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Complaint not found"));

        return complaint.getStudent().getEmail()
                .equalsIgnoreCase(studentEmail);
    }
}
