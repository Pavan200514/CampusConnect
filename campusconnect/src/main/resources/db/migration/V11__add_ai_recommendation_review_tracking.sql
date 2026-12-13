ALTER TABLE ai_recommendations
ADD COLUMN reviewed_by BIGINT NULL,
ADD COLUMN reviewed_at TIMESTAMP NULL;

ALTER TABLE ai_recommendations
ADD CONSTRAINT fk_ai_recommendation_reviewer
FOREIGN KEY (reviewed_by) REFERENCES users(id);