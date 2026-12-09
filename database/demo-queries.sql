-- =====================================================================
--  Handy SQL for the live demo ("show us the database")
--  Run in MySQL Workbench, DBeaver, or:  mysql -u root -p lostfound
-- =====================================================================
USE lostfound;

-- 1. All tables
SHOW TABLES;
DESCRIBE items;

-- 2. Every report with the name of the person who reported it (JOIN)
SELECT i.id, i.item_type, i.title, i.category, i.location, i.event_date,
       i.status, i.verified, u.full_name AS reporter
FROM items i
JOIN users u ON u.id = i.reporter_id
ORDER BY i.created_at DESC;

-- 3. How many reports per status (GROUP BY) - same numbers as the admin dashboard
SELECT status, COUNT(*) AS total
FROM items
GROUP BY status;

-- 4. Reports waiting for admin verification
SELECT id, title, item_type, created_at
FROM items
WHERE verified = 0;

-- 5. Matched pairs: lost report next to the found report (self JOIN)
SELECT lost.id  AS lost_id,  lost.title  AS lost_title,
       found.id AS found_id, found.title AS found_title, lost.status
FROM items lost
JOIN items found ON found.id = lost.matched_item_id
WHERE lost.item_type = 'LOST';

-- 6. What the search box does for "samsung" (the backend runs a JPQL version of this)
SELECT id, title, location
FROM items
WHERE verified = 1
  AND (LOWER(title) LIKE '%samsung%' OR LOWER(description) LIKE '%samsung%');

-- 7. Verify a report by hand (same as the admin "Verify" button)
-- UPDATE items SET verified = 1 WHERE id = 9;

-- 8. Make an existing user an administrator
-- UPDATE users SET role = 'ADMIN' WHERE email = 'anna@campus.lv';

-- 9. Passwords are stored only as BCrypt hashes
SELECT email, role, LEFT(password_hash, 20) AS hash_start FROM users;
