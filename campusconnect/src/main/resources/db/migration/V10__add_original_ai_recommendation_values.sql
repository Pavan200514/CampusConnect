ALTER TABLE ai_recommendations
ADD COLUMN original_category VARCHAR(100) NULL,
ADD COLUMN original_priority VARCHAR(20) NULL;