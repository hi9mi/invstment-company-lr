-- 1. Демонстрация отмены транзакции

-- Исходное состояние таблицы
SELECT id, name, phone
FROM bank
ORDER BY id;

BEGIN;

INSERT INTO bank (id, name, address, phone)
VALUES (9001, 'Test Bank', 'Алматы', '+77000000901');

UPDATE bank
SET name = 'Test Investment Bank'
WHERE id = 9001;

INSERT INTO bank (id, name, address, phone)
VALUES (9002, 'Reserve Bank', 'Астана', '+77000000902');

-- Состояние внутри транзакции
SELECT id, name, phone
FROM bank
ORDER BY id;

ROLLBACK;

-- Состояние после отмены транзакции
SELECT id, name, phone
FROM bank
ORDER BY id;

-- 2. Демонстрация фиксации транзакции

BEGIN;

INSERT INTO bank (id, name, address, phone)
VALUES (9001, 'Test Bank', 'Алматы', '+77000000901');

UPDATE bank
SET name = 'Test Investment Bank'
WHERE id = 9001;

-- Состояние внутри транзакции
SELECT * FROM bank WHERE id = 9001;

COMMIT;

-- Проверка сохранения изменений
SELECT * FROM bank WHERE id = 9001;
