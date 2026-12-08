CREATE TABLE complaint_attachments (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                       complaint_id BIGINT NOT NULL,

                                       file_name VARCHAR(255) NOT NULL,

                                       file_path VARCHAR(500) NOT NULL,

                                       content_type VARCHAR(100),

                                       file_size BIGINT,

                                       uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                       CONSTRAINT fk_attachment_complaint
                                           FOREIGN KEY (complaint_id)
                                               REFERENCES complaints(id)
);