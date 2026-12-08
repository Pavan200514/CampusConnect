
package com.campusconnect.service;

import com.campusconnect.dto.AssignmentRequest;
import com.campusconnect.entity.Complaint;
import com.campusconnect.entity.ComplaintAssignment;
import com.campusconnect.entity.User;
import com.campusconnect.repository.ComplaintAssignmentRepository;
import com.campusconnect.repository.ComplaintRepository;
import com.campusconnect.repository.ComplaintStatusHistoryRepository;
import com.campusconnect.repository.UserRepository;
import org.springframework.test.util.ReflectionTestUtils;
import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComplaintAssignmentServiceTest {

    @Mock
    private ComplaintAssignmentRepository assignmentRepository;

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ComplaintStatusHistoryRepository historyRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ComplaintAssignmentService assignmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        ReflectionTestUtils.setField(
                assignmentService,
                "entityManager",
                entityManager
        );
    }

    @Test
    void assignComplaintSuccessfully() {

        // Create complaint
        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStatus("SUBMITTED");
        complaint.setTitle("WiFi not working");

        // Create staff
        User staff = new User();
        staff.setId(2L);
        staff.setName("Praveen");
        staff.setRole("STAFF");

        // Create admin
        User admin = new User();
        admin.setId(3L);
        admin.setEmail("admin@gmail.com");
        admin.setRole("ADMIN");

        // Create assignment request
        AssignmentRequest request = new AssignmentRequest();
        request.setAssignedToUserId(2L);
        request.setRemarks("Assigning to IT staff");

        // Mock repository responses
        when(complaintRepository.findById(10L))
                .thenReturn(Optional.of(complaint));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(staff));

        when(userRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));

        when(assignmentRepository.saveAndFlush(any(ComplaintAssignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Execute service method
        ComplaintAssignment result = assignmentService.assignComplaint(
                10L, request, "admin@gmail.com"
        );

        // Verify results
        assertNotNull(result);
        assertEquals(complaint, result.getComplaint());
        assertEquals(staff, result.getAssignedTo());
        assertEquals(admin, result.getAssignedBy());
        assertEquals("ASSIGNED", complaint.getStatus());

        // Verify important operations
        verify(assignmentRepository).saveAndFlush(any(ComplaintAssignment.class));
        verify(complaintRepository).save(complaint);
        verify(historyRepository).save(any());
        verify(notificationService).sendNotification(
                eq(staff),
                eq("New Complaint Assigned"),
                anyString(),
                eq("ASSIGNMENT")
        );
    }

    @Test
    void assignComplaintFailsWhenUserIsNotStaff() {

        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStatus("SUBMITTED");

        User student = new User();
        student.setId(2L);
        student.setRole("STUDENT");

        AssignmentRequest request = new AssignmentRequest();
        request.setAssignedToUserId(2L);

        when(complaintRepository.findById(10L))
                .thenReturn(Optional.of(complaint));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(student));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> assignmentService.assignComplaint(
                        10L, request, "admin@gmail.com"
                )
        );

        assertEquals(
                "Only staff member can be assigned complaints",
                exception.getMessage()
        );

        verify(assignmentRepository, never())
                .saveAndFlush(any(ComplaintAssignment.class));
    }

    @Test
    void assignComplaintFailsWhenStatusIsNotSubmitted() {

        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStatus("IN_PROGRESS");

        User staff = new User();
        staff.setId(2L);
        staff.setRole("STAFF");

        User admin = new User();
        admin.setId(3L);
        admin.setRole("ADMIN");

        AssignmentRequest request = new AssignmentRequest();
        request.setAssignedToUserId(2L);

        when(complaintRepository.findById(10L))
                .thenReturn(Optional.of(complaint));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(staff));

        when(userRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> assignmentService.assignComplaint(
                        10L, request, "admin@gmail.com"
                )
        );

        assertEquals(
                "Only submitted complaints can be assigned",
                exception.getMessage()
        );

        verify(assignmentRepository, never())
                .saveAndFlush(any(ComplaintAssignment.class));
    }


    @Test
    void reassignComplaintSuccessfully() {

        // Existing complaint
        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStatus("ASSIGNED");
        complaint.setTitle("WiFi not working");

        // Previous staff member
        User oldStaff = new User();
        oldStaff.setId(2L);
        oldStaff.setName("Praveen");
        oldStaff.setRole("STAFF");

        // New staff member
        User newStaff = new User();
        newStaff.setId(4L);
        newStaff.setName("Suresh");
        newStaff.setRole("STAFF");

        // Admin
        User admin = new User();
        admin.setId(3L);
        admin.setName("Admin");
        admin.setRole("ADMIN");

        // Current assignment
        ComplaintAssignment currentAssignment = new ComplaintAssignment();
        currentAssignment.setComplaint(complaint);
        currentAssignment.setAssignedTo(oldStaff);

        // Request
        AssignmentRequest request = new AssignmentRequest();
        request.setAssignedToUserId(4L);
        request.setRemarks("Reassigned to another staff member");

        // Mock responses
        when(complaintRepository.findById(10L))
                .thenReturn(Optional.of(complaint));

        when(userRepository.findById(4L))
                .thenReturn(Optional.of(newStaff));

        when(userRepository.findByEmail("admin@gmail.com"))
                .thenReturn(Optional.of(admin));

        when(assignmentRepository
                .findByComplaintIdAndUnassignedAtIsNull(10L))
                .thenReturn(Optional.of(currentAssignment));

        when(assignmentRepository.saveAndFlush(any(ComplaintAssignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Execute
        ComplaintAssignment result = assignmentService.reassignComplaint(
                10L, request, "admin@gmail.com"
        );

        // Verify new assignment
        assertNotNull(result);
        assertEquals(newStaff, result.getAssignedTo());
        assertEquals(admin, result.getAssignedBy());
        assertEquals(complaint, result.getComplaint());

        // Verify old assignment was closed
        assertNotNull(currentAssignment.getUnassignedAt());

        // Verify notification and audit log
        verify(notificationService).sendNotification(
                eq(newStaff),
                eq("Complaint Ressigned"),
                anyString(),
                eq("REASSIGNMENT")
        );

        verify(auditLogService).logAction(
                eq(admin),
                eq("COMPLAINT"),
                eq(10L),
                eq("COMPLAINT_REASSIGNED"),
                anyString(),
                anyString()
        );

        verify(assignmentRepository).saveAndFlush(any(ComplaintAssignment.class));
    }

}
