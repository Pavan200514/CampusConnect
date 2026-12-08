
package com.campusconnect;

import com.campusconnect.entity.Complaint;
import com.campusconnect.entity.User;
import com.campusconnect.repository.ComplaintRepository;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.repository.ComplaintAssignmentRepository;
import com.campusconnect.repository.ComplaintStatusHistoryRepository;
import com.campusconnect.service.AuditLogService;
import com.campusconnect.service.ComplaintService;
import com.campusconnect.service.NotificationService;
import org.springframework.context.ApplicationEventPublisher;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ComplaintAssignmentRepository assignmentRepository;

    @Mock
    private ComplaintStatusHistoryRepository historyRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ComplaintService complaintService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Test
    void createComplaintSuccessfully() {

        // Arrange
        User student = new User();
        student.setEmail("rahul@gmail.com");

        Complaint complaint = new Complaint();
        complaint.setTitle("WiFi not working");

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(student));

        when(complaintRepository.save(complaint))
                .thenAnswer(invocation -> {
                    Complaint saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });

        // Act
        Complaint result = complaintService.createComplaint(
                complaint, "rahul@gmail.com"
        );

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("WiFi not working", result.getTitle());
        assertEquals(student, result.getStudent());

        verify(complaintRepository, times(1)).save(complaint);
        verify(auditLogService, times(1)).logAction(
                student,
                "COMPLAINT",
                100L,
                "COMPLAINT_CREATED",
                null,
                "WiFi not working"
        );
    }

    @Test
    void createComplaintFailsWhenStudentNotFound() {

        Complaint complaint = new Complaint();

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> complaintService.createComplaint(
                        complaint, "unknown@gmail.com"
                )
        );

        assertEquals("Student not found", exception.getMessage());

        verify(complaintRepository, never()).save(any(Complaint.class));

        verifyNoInteractions(auditLogService);
    }
}
