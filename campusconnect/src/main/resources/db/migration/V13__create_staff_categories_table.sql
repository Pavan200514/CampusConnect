
CREATE TABLE staff_categories (
                                  staff_id BIGINT NOT NULL,
                                  category VARCHAR(30) NOT NULL,

                                  PRIMARY KEY (staff_id, category),

                                  CONSTRAINT fk_staff_categories_user
                                      FOREIGN KEY (staff_id)
                                          REFERENCES users(id)
                                          ON DELETE CASCADE,

                                  INDEX idx_staff_categories_category (category),

                                  CONSTRAINT chk_staff_categories_category
                                      CHECK (
                                          category IN (
                                                       'HOSTEL',
                                                       'ACADEMIC',
                                                       'INFRASTRUCTURE',
                                                       'TRANSPORT',
                                                       'OTHER'
                                              )
                                          )
);
