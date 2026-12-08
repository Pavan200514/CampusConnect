
CREATE TABLE ai_recommendations (
                                    id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                    complaint_id BIGINT NOT NULL,

                                    recommended_category VARCHAR(100) NOT NULL,
                                    recommended_priority VARCHAR(20) NOT NULL,

                                    confidence DOUBLE NOT NULL,
                                    reason TEXT,

                                    model VARCHAR(100) NOT NULL,

                                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                                    needs_review BOOLEAN NOT NULL DEFAULT TRUE,

                                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                        ON UPDATE CURRENT_TIMESTAMP,

                                    CONSTRAINT fk_ai_recommendation_complaint
                                        FOREIGN KEY (complaint_id)
                                            REFERENCES complaints(id),

                                    CONSTRAINT uq_ai_recommendation_complaint
                                        UNIQUE (complaint_id)
);
