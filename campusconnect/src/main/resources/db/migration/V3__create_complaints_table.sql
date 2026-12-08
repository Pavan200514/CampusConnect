CREATE TABLE complaints (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,

                            student_id BIGINT NOT NULL,

                            title VARCHAR(200) NOT NULL,

                            description TEXT NOT NULL,

                            category VARCHAR(50) NOT NULL,

                            priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',

                            status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',

                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP,

                            CONSTRAINT fk_complaint_student
                                FOREIGN KEY (student_id)
                                    REFERENCES users(id),

                            CONSTRAINT chk_complaint_priority
                                CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),

                            CONSTRAINT chk_complaint_status
                                CHECK (status IN (
                                                  'SUBMITTED',
                                                  'ASSIGNED',
                                                  'IN_PROGRESS',
                                                  'RESOLVED',
                                                  'CLOSED'
                                    ))
);