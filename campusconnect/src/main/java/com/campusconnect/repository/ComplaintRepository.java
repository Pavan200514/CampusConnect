
package com.campusconnect.repository;

import com.campusconnect.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByStudentEmail(String email);

    List<Complaint> findTop100ByStatusNotOrderByCreatedAtDesc(
            String status
    );
}
