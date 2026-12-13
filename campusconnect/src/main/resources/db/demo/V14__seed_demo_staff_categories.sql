
-- DEMO ONLY: Creates fictional staff accounts for Smart Staff Assignment testing.
-- Never use these sample accounts as real staff accounts.

INSERT INTO users (name, email, password_hash, role, department_id)
VALUES
    ('Demo Staff 1', 'demo.staff1@campusconnect.test',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STAFF', NULL),

    ('Demo Staff 2', 'demo.staff2@campusconnect.test',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STAFF', NULL),

    ('Demo Staff 3', 'demo.staff3@campusconnect.test',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STAFF', NULL),

    ('Demo Staff 4', 'demo.staff4@campusconnect.test',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STAFF', NULL),

    ('Demo Staff 5', 'demo.staff5@campusconnect.test',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'STAFF', NULL);


-- HOSTEL: Staff 1 and 2
INSERT INTO staff_categories (staff_id, category)
SELECT id, 'HOSTEL' FROM users
WHERE email IN ('demo.staff1@campusconnect.test',
                'demo.staff2@campusconnect.test');

-- OTHER: Staff 1 and 5
INSERT INTO staff_categories (staff_id, category)
SELECT id, 'OTHER' FROM users
WHERE email IN ('demo.staff1@campusconnect.test',
                'demo.staff5@campusconnect.test');

-- ACADEMIC: Staff 2 and 3
INSERT INTO staff_categories (staff_id, category)
SELECT id, 'ACADEMIC' FROM users
WHERE email IN ('demo.staff2@campusconnect.test',
                'demo.staff3@campusconnect.test');

-- INFRASTRUCTURE: Staff 3 and 4
INSERT INTO staff_categories (staff_id, category)
SELECT id, 'INFRASTRUCTURE' FROM users
WHERE email IN ('demo.staff3@campusconnect.test',
                'demo.staff4@campusconnect.test');

-- TRANSPORT: Staff 4 and 5
INSERT INTO staff_categories (staff_id, category)
SELECT id, 'TRANSPORT' FROM users
WHERE email IN ('demo.staff4@campusconnect.test',
                'demo.staff5@campusconnect.test');
