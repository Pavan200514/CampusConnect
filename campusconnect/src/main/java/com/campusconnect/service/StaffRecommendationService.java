
package com.campusconnect.service;

import com.campusconnect.dto.StaffRecommendationResponse;
import com.campusconnect.entity.Complaint;
import com.campusconnect.entity.StaffCategory;
import com.campusconnect.entity.User;
import com.campusconnect.exception.ResourceNotFoundException;
import com.campusconnect.repository.ComplaintAssignmentRepository;
import com.campusconnect.repository.ComplaintRepository;
import com.campusconnect.repository.StaffCategoryRepository;
import org.springframework.stereotype.Service;
import com.campusconnect.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class StaffRecommendationService {

    private final ComplaintRepository complaintRepository;
    private final StaffCategoryRepository staffCategoryRepository;
    private final ComplaintAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    public StaffRecommendationService(
            ComplaintRepository complaintRepository,
            StaffCategoryRepository staffCategoryRepository,
            ComplaintAssignmentRepository assignmentRepository,
            UserRepository userRepository) {

        this.complaintRepository = complaintRepository;
        this.staffCategoryRepository = staffCategoryRepository;
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
    }

    public StaffRecommendationResponse recommendStaff(Long complaintId) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Complaint not found"));

        if (!"SUBMITTED".equals(complaint.getStatus())) {
            throw new IllegalStateException(
                    "Recommendations are available only for submitted complaints");
        }

        List<StaffCategory> eligibleMappings =
                staffCategoryRepository.findByCategory(
                        complaint.getCategory().trim().toUpperCase());

        if (eligibleMappings.isEmpty()) {
            return new StaffRecommendationResponse(
                    complaintId,
                    complaint.getCategory(),
                    null,
                    null,
                    null,
                    "No staff member is mapped to this category. Keep the complaint in the admin queue."
            );
        }

        List<User> eligibleStaff = eligibleMappings.stream()
                .map(mapping -> {
                    // Resolve the staff member through the existing User repository
                    return mapping.getStaffId();
                })
                .map(id -> userRepository.findById(id).orElse(null))
                .filter(staff -> staff != null && "STAFF".equals(staff.getRole()))
                .toList();

        if (eligibleStaff.isEmpty()) {
            return new StaffRecommendationResponse(
                    complaintId,
                    complaint.getCategory(),
                    null,
                    null,
                    null,
                    "No eligible staff members were found. Keep the complaint in the admin queue."
            );
        }

        Comparator<User> workloadComparator = Comparator
                .comparing((User staff) ->
                        assignmentRepository.calculateWeightedWorkload(staff.getId()))
                .thenComparing(
                        staff -> assignmentRepository.findLastAssignedAt(staff.getId()),
                        Comparator.nullsFirst(Comparator.naturalOrder())
                );

        User recommendedStaff = eligibleStaff.stream()
                .min(workloadComparator)
                .orElseThrow();

        Long workload = assignmentRepository.calculateWeightedWorkload(
                recommendedStaff.getId());

        return new StaffRecommendationResponse(
                complaintId,
                complaint.getCategory(),
                recommendedStaff.getId(),
                recommendedStaff.getName(),
                workload,
                "Eligible for " + complaint.getCategory()
                        + "; lowest weighted active workload among eligible staff."
        );
    }
}
