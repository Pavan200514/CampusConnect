package com.campusconnect.repository;

import com.campusconnect.entity.ComplaintAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface ComplaintAssignmentRepository extends JpaRepository<ComplaintAssignment,Long> {
    List<ComplaintAssignment> findByComplaintIdOrderByAssignedAtDesc(Long complaintId);


    @Query("""
    SELECT COALESCE(SUM(
        CASE
            WHEN c.priority = 'HIGH' THEN 2
            ELSE 1
        END
    ), 0)
    FROM ComplaintAssignment ca
    JOIN ca.complaint c
    WHERE ca.assignedTo.id = :staffId
      AND ca.unassignedAt IS NULL
      AND c.status IN ('ASSIGNED', 'IN_PROGRESS')
""")
    Long calculateWeightedWorkload(@Param("staffId") Long staffId);


    @Query("""
    SELECT MAX(ca.assignedAt)
    FROM ComplaintAssignment ca
    WHERE ca.assignedTo.id = :staffId
""")
    LocalDateTime findLastAssignedAt(@Param("staffId") Long staffId);


    List<ComplaintAssignment> findByAssignedToEmailAndUnassignedAtIsNullOrderByAssignedAtDesc(
            String email
    );

    boolean existsByComplaintIdAndAssignedToEmailAndUnassignedAtIsNull(
            Long complaintId,
            String email
    );


    Optional<ComplaintAssignment> findByComplaintIdAndUnassignedAtIsNull(Long complaintId);
}
