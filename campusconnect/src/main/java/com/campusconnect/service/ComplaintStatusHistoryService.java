
package com.campusconnect.service;

import com.campusconnect.entity.ComplaintStatusHistory;
import com.campusconnect.repository.ComplaintStatusHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ComplaintStatusHistoryService {

    private final ComplaintStatusHistoryRepository historyRepository;

    public ComplaintStatusHistoryService(
            ComplaintStatusHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public ComplaintStatusHistory createHistory(
            ComplaintStatusHistory history) {
        return historyRepository.save(history);
    }

    public List<ComplaintStatusHistory> getAllHistory() {
        return historyRepository.findAll();
    }

    public Optional<ComplaintStatusHistory> getHistoryById(Long id) {
        return historyRepository.findById(id);
    }

    public void deleteHistory(Long id) {
        historyRepository.deleteById(id);
    }

    public List<ComplaintStatusHistory> getHistoryByComplaintId(Long complaintId){
        return historyRepository
                .findByComplaintIdOrderByChangedAtAsc(complaintId);
    }
}