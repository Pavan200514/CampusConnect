CREATE TABLE complaint_assignments (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                       complaint_id BIGINT NOT NULL,

                                       assigned_to BIGINT NOT NULL,

                                       assigned_by BIGINT NOT NULL,

                                       assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                       unassigned_at TIMESTAMP NULL,

                                       remarks VARCHAR(500),

                                       CONSTRAINT fk_assignment_complaint
                                           FOREIGN KEY (complaint_id)
                                               REFERENCES complaints(id),

                                       CONSTRAINT fk_assignment_staff
                                           FOREIGN KEY (assigned_to)
                                               REFERENCES users(id),

                                       CONSTRAINT fk_assignment_admin
                                           FOREIGN KEY (assigned_by)
                                               REFERENCES users(id)
);