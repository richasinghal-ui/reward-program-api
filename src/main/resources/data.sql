-- Remove all existing rows
DELETE FROM transaction_entity;

-- Sample customer transactions for Richa, Gopal, and Kabir

-- Richa — customer 1
INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (1, 'Richa', 120.00, '2026-04-03 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (1, 'Richa', 75.00, '2026-02-16 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (1, 'Richa', 40.00, '2026-03-06 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (1, 'Richa', 200.00, '2026-03-21 10:00:00');

-- Gopal — customer 2
INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (2, 'Gopal', 110.00, '2026-02-03 20:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (2, 'Gopal', 85.00, '2026-02-16 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (2, 'Gopal', 150.00, '2026-03-06 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (2, 'Gopal', 120.00, '2026-02-21 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (2, 'Gopal', 250.00, '2026-04-04 00:00:00');

-- Kabir — customer 3
INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (3, 'Kabir', 500.00, '2026-02-07 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (3, 'Kabir', 1000.00, '2026-03-15 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (3, 'Kabir', 60.00, '2026-04-10 00:00:00');

INSERT INTO transaction_entity (customer_id, customer_name, amount, transaction_date)
VALUES (3, 'Kabir', 500.00, '2026-04-07 00:00:00');