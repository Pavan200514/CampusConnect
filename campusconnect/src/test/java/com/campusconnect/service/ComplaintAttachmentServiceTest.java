
package com.campusconnect.service;

import com.campusconnect.entity.Complaint;
import com.campusconnect.entity.ComplaintAttachment;
import com.campusconnect.entity.User;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.repository.ComplaintAssignmentRepository;
import com.campusconnect.repository.ComplaintAttachmentRepository;
import com.campusconnect.repository.ComplaintRepository;
import com.campusconnect.repository.UserRepository;

import jakarta.persistence.EntityManager;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComplaintAttachmentServiceTest {

    @Mock
    private ComplaintAttachmentRepository attachmentRepository;

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ComplaintAssignmentRepository assignmentRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ComplaintAttachmentService attachmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        ReflectionTestUtils.setField(
                attachmentService,
                "entityManager",
                entityManager
        );
    }

    @Test
    void uploadAttachmentSuccessfully() {

        User student = new User();
        student.setEmail("rahul@gmail.com");

        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStudent(student);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "notes.pdf",
                "application/pdf",
                "%PDF-test".getBytes()
        );

        when(complaintRepository.findById(10L))
                .thenReturn(Optional.of(complaint));

        when(fileStorageService.storeFile(file))
                .thenReturn("uploads/complaints/test.pdf");

        when(attachmentRepository.saveAndFlush(any(ComplaintAttachment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = attachmentService.uploadAttachment(
                10L, file, "rahul@gmail.com"
        );

        assertNotNull(result);
        assertEquals("notes.pdf", result.getFileName());
        assertEquals("application/pdf", result.getContentType());

        verify(fileStorageService).storeFile(file);
        verify(attachmentRepository).saveAndFlush(any(ComplaintAttachment.class));
        verify(entityManager).refresh(any(ComplaintAttachment.class));
    }

    @Test
    void uploadFailsWhenComplaintNotFound() {

        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.pdf", "application/pdf", "test".getBytes()
        );

        when(complaintRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> attachmentService.uploadAttachment(
                        999L, file, "rahul@gmail.com"
                )
        );

        verify(fileStorageService, never()).storeFile(any());
        verify(attachmentRepository, never())
                .saveAndFlush(any(ComplaintAttachment.class));
    }

    @Test
    void uploadFailsWhenStudentIsNotOwner() {

        User owner = new User();
        owner.setEmail("rahul@gmail.com");

        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStudent(owner);

        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.pdf", "application/pdf", "test".getBytes()
        );

        when(complaintRepository.findById(10L))
                .thenReturn(Optional.of(complaint));

        assertThrows(
                AccessDeniedException.class,
                () -> attachmentService.uploadAttachment(
                        10L, file, "amit@gmail.com"
                )
        );

        verify(fileStorageService, never()).storeFile(any());
        verify(attachmentRepository, never())
                .saveAndFlush(any(ComplaintAttachment.class));
    }

    @Test
    void studentCanRetrieveOwnAttachments() {

        User student = new User();
        student.setEmail("rahul@gmail.com");

        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStudent(student);

        ComplaintAttachment attachment = new ComplaintAttachment();
        attachment.setComplaint(complaint);
        attachment.setFileName("notes.pdf");
        attachment.setContentType("application/pdf");
        attachment.setFileSize(100L);

        when(complaintRepository.findById(10L))
                .thenReturn(Optional.of(complaint));

        when(attachmentRepository.findByComplaintId(10L))
                .thenReturn(List.of(attachment));

        var result = attachmentService.getComplaintAttachments(
                10L, "rahul@gmail.com", "STUDENT"
        );

        assertEquals(1, result.size());
        assertEquals("notes.pdf", result.get(0).getFileName());
    }

    @Test
    void staffCannotRetrieveUnassignedComplaintAttachments() {

        User student = new User();
        student.setEmail("rahul@gmail.com");

        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStudent(student);

        when(complaintRepository.findById(10L))
                .thenReturn(Optional.of(complaint));

        when(assignmentRepository
                .existsByComplaintIdAndAssignedToEmailAndUnassignedAtIsNull(
                        10L, "staff@gmail.com"))
                .thenReturn(false);

        assertThrows(
                AccessDeniedException.class,
                () -> attachmentService.getComplaintAttachments(
                        10L, "staff@gmail.com", "STAFF"
                )
        );

        verify(attachmentRepository, never()).findByComplaintId(10L);
    }

    @Test
    void studentCannotDownloadAnotherStudentsAttachment() {

        User owner = new User();
        owner.setEmail("rahul@gmail.com");

        Complaint complaint = new Complaint();
        complaint.setId(10L);
        complaint.setStudent(owner);

        ComplaintAttachment attachment = new ComplaintAttachment();
        attachment.setComplaint(complaint);
        attachment.setFilePath("uploads/complaints/test.pdf");

        when(attachmentRepository.findById(5L))
                .thenReturn(Optional.of(attachment));

        assertThrows(
                AccessDeniedException.class,
                () -> attachmentService.getAttachmentFile(
                        5L, "amit@gmail.com", "STUDENT"
                )
        );

        verify(fileStorageService, never()).loadFile(anyString());
    }
}
