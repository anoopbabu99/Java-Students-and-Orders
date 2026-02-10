USE student_orders_db;

INSERT INTO students (name, grade, school) VALUES ('Alice', '10', 'Example High');
SET @studentId = LAST_INSERT_ID();

INSERT INTO orders (student_id, total, status) VALUES (@studentId, 12.50, 'paid'), (@studentId, 8.00, 'pending');