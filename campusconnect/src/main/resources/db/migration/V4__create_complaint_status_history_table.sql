CREATE TABLE complaint_status_history (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                          complaint_id BIGINT NOT NULL,

                                          old_status VARCHAR(30),

                                          new_status VARCHAR(30) NOT NULL,

                                          changed_by BIGINT,

                                          remarks VARCHAR(500),

                                          changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                                          CONSTRAINT fk_history_complaint
                                              FOREIGN KEY (complaint_id)
                                                  REFERENCES complaints(id),

                                          CONSTRAINT fk_history_user
                                              FOREIGN KEY (changed_by)
                                                  REFERENCES users(id)
);