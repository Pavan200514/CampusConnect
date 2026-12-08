
package com.campusconnect.repository;

import com.campusconnect.entity.AiRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AiRecommendationRepository
        extends JpaRepository<AiRecommendation, Long> {

    Optional<AiRecommendation> findByComplaintId(Long complaintId);

    @Query("""
            SELECT a FROM AiRecommendation a
            JOIN FETCH a.complaint
            WHERE a.status = 'PENDING'
            ORDER BY a.createdAt DESC
            """)
    List<AiRecommendation> findAllPendingRecommendations();
}

