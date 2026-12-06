-- 1. Проверка прав пользователя investment_reader
SET ROLE investment_reader;

SELECT current_user, session_user;

SELECT id, name, phone
FROM bank
ORDER BY id;

-- 2. Проверка запрета добавления записей
BEGIN;

INSERT INTO bank (id, name, address, phone)
VALUES (9003, 'Reader Bank', 'Алматы', '+77000000903');

ROLLBACK;

-- 3. Проверка запрета изменения записей
BEGIN;

UPDATE bank
SET name = 'Updated Bank'
WHERE id = 9001;

ROLLBACK;

-- 4. Проверка запрета удаления записей
BEGIN;

DELETE FROM bank
WHERE id = 9001;

ROLLBACK;

RESET ROLE;

-- 5. Проверка прав пользователя investment_operator
SET ROLE investment_operator;

SELECT current_user, session_user;

SELECT id, name, phone
FROM bank
ORDER BY id;

-- 6. Проверка добавления и изменения записей
BEGIN;

INSERT INTO bank (id, name, address, phone)
VALUES (9003, 'Operator Bank', 'Астана', '+77000000903');

UPDATE bank
SET name = 'Updated Operator Bank'
WHERE id = 9003;

SELECT * FROM bank WHERE id = 9003;

ROLLBACK;

-- 7. Проверка запрета удаления записей
BEGIN;

DELETE FROM bank
WHERE id = 9001;

ROLLBACK;

RESET ROLE;
