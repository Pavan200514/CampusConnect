
package com.campusconnect.event;

import com.campusconnect.service.AiRecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ComplaintSubmittedListener {

    private static final Logger logger =
            LoggerFactory.getLogger(ComplaintSubmittedListener.class);

    private final AiRecommendationService aiRecommendationService;

    public ComplaintSubmittedListener(
            AiRecommendationService aiRecommendationService) {
        this.aiRecommendationService = aiRecommendationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleComplaintSubmitted(ComplaintSubmittedEvent event) {

        try {
            aiRecommendationService.analyzeComplaint(event.complaint());

            logger.info(
                    "AI analysis completed for complaint ID: {}",
                    event.complaint().getId()
            );

        } catch (Exception error) {
            logger.error(
                    "AI analysis failed for complaint ID: {}",
                    event.complaint().getId(),
                    error
            );
        }
    }
}
