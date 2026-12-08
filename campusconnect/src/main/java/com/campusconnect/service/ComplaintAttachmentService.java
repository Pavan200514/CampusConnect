
package com.campusconnect.service;

import com.campusconnect.entity.ComplaintAttachment;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.repository.ComplaintAssignmentRepository;
import com.campusconnect.repository.ComplaintAttachmentRepository;
import com.campusconnect.repository.ComplaintRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import com.campusconnect.entity.Complaint;
import org.springframework.web.multipart.MultipartFile;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.dto.AttachmentResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import com.campusconnect.repository.ComplaintAssignmentRepository;
@Service
public class ComplaintAttachmentService {
    private final ComplaintAttachmentRepository attachmentRepository;
    private final ComplaintRepository complaintRepository;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    @PersistenceContext
    private EntityManager entityManager;
    private final ComplaintAssignmentRepository assignmentRepository;

    public ComplaintAttachmentService(
            ComplaintAttachmentRepository attachmentRepository,
            ComplaintRepository complaintRepository,
            FileStorageService fileStorageService,
            UserRepository userRepository,
            ComplaintAssignmentRepository assignmentRepository) {
        this.attachmentRepository = attachmentRepository;
        this.complaintRepository=complaintRepository;
        this.fileStorageService=fileStorageService;
        this.userRepository=userRepository;
        this.assignmentRepository=assignmentRepository;
    }

    public ComplaintAttachment createAttachment(
            ComplaintAttachment attachment) {
        return attachmentRepository.save(attachment);
    }

    public List<ComplaintAttachment> getAllAttachments() {
        return attachmentRepository.findAll();
    }

    public Optional<ComplaintAttachment> getAttachmentById(Long id) {
        return attachmentRepository.findById(id);
    }

    public void deleteAttachment(Long id) {
        attachmentRepository.deleteById(id);
    }

    @Transactional
    public AttachmentResponse uploadAttachment(
            Long complaintId,
            MultipartFile file,
            String studentEmail) {

        // 1. Find the complaint
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Complaint not found"));
        if (!complaint.getStudent().getEmail().equals(studentEmail)) {
            throw new AccessDeniedException(
                    "You cannot access another student's complaint attachments");
        }

        // 2. Store the actual file
        String filePath = fileStorageService.storeFile(file);

        // 3. Create attachment record
        ComplaintAttachment attachment = new ComplaintAttachment();

        attachment.setComplaint(complaint);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFilePath(filePath);
        attachment.setContentType(file.getContentType());
        attachment.setFileSize(file.getSize());

        try {
            ComplaintAttachment savedAttachment =
                    attachmentRepository.saveAndFlush(attachment);

            entityManager.refresh(savedAttachment);

            return mapToResponse(savedAttachment);

        } catch (RuntimeException exception) {

            try {
                fileStorageService.deleteFile(filePath);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }

    public AttachmentResponse mapToResponse(
            ComplaintAttachment attachment) {

        AttachmentResponse response = new AttachmentResponse();

        response.setId(attachment.getId());
        response.setFileName(attachment.getFileName());
        response.setContentType(attachment.getContentType());
        response.setFileSize(attachment.getFileSize());
        response.setUploadedAt(attachment.getUploadedAt());

        return response;
    }
    public List<AttachmentResponse> getComplaintAttachments(
            Long complaintId,
            String userEmail,
            String role) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Complaint not found"));

        if (role.equals("STUDENT") &&
                !complaint.getStudent().getEmail().equals(userEmail)) {
            throw new AccessDeniedException(
                    "You cannot access another student's complaint attachments");
        }
        if (role.equals("STAFF") &&
                !assignmentRepository.existsByComplaintIdAndAssignedToEmailAndUnassignedAtIsNull(
                        complaintId, userEmail)) {

            throw new AccessDeniedException(
                    "You can only view attachments of assigned complaints");
        }

        return attachmentRepository.findByComplaintId(complaintId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public Path getAttachmentFile(
            Long attachmentId,
            String userEmail,
            String role) {

        ComplaintAttachment attachment = attachmentRepository
                .findById(attachmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Attachment not found"));

        Complaint complaint = attachment.getComplaint();

        if (role.equals("STUDENT") &&
                !complaint.getStudent().getEmail().equals(userEmail)) {
            throw new AccessDeniedException(
                    "You cannot download another student's attachment");
        }
        if(role.equals("STAFF") &&
                !assignmentRepository.existsByComplaintIdAndAssignedToEmailAndUnassignedAtIsNull(
                        complaint.getId(),userEmail)){
            throw new AccessDeniedException(
                    "You can only download attachments of assigned complaint");
        }

        String storedPath = attachment.getFilePath();

        return fileStorageService.loadFile(
                Paths.get(storedPath).getFileName().toString());
    }
}