
package com.campusconnect.controller;

import com.campusconnect.service.ComplaintAttachmentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.campusconnect.dto.AttachmentResponse;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.file.Path;
import java.net.MalformedURLException;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/attachments")
@SecurityRequirement(name="bearerAuth")
public class ComplaintAttachmentController {

    private final ComplaintAttachmentService attachmentService;

    public ComplaintAttachmentController(
            ComplaintAttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping(
            value = "/complaint/{complaintId}",
            consumes = "multipart/form-data"
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('STUDENT')")
    public AttachmentResponse uploadAttachment(
            @PathVariable Long complaintId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) {

        return attachmentService.uploadAttachment(
                complaintId, file,userDetails.getUsername());
    }

    @GetMapping("/complaint/{complaintId}")
    @PreAuthorize("hasAnyRole('STUDENT','STAFF','ADMIN')")
    public List<AttachmentResponse> getComplaintAttachments(
            @PathVariable Long complaintId,
            @AuthenticationPrincipal UserDetails userDetails) {

        String role = userDetails.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        return attachmentService.getComplaintAttachments(
                complaintId,
                userDetails.getUsername(),
                role);
    }

    @GetMapping("/{attachmentId}/download")
    @PreAuthorize("hasAnyRole('STUDENT', 'STAFF', 'ADMIN')")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal UserDetails userDetails) {

        String role = userDetails.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        Path filePath = attachmentService.getAttachmentFile(
                attachmentId,
                userDetails.getUsername(),
                role
        );

        Resource resource;
        try {
            resource=new UrlResource(filePath.toUri());
        }catch(MalformedURLException e){
            throw new RuntimeException("Unable to load attachment",e);
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\""
                )
                .body(resource);
    }
}

