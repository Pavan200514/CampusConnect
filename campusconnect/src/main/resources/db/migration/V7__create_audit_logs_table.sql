CREATE TABLE audit_logs (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,

                            user_id BIGINT,

                            entity_type VARCHAR(50) NOT NULL,

                            entity_id BIGINT NOT NULL,

                            action VARCHAR(100) NOT NULL,

                            old_value TEXT,

                            new_value TEXT,

                            ip_address VARCHAR(45),

                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT fk_audit_user
                                FOREIGN KEY (user_id)
                                    REFERENCES users(id)
);