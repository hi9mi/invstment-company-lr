-- 1. Проверка корректного внешнего ключа
BEGIN;

INSERT INTO client (id, name, address, phone, ownership_type_id)
VALUES (9001, 'Тестовый клиент', 'Алматы', '+77000000901', 1);

SELECT * FROM client WHERE id = 9001;

ROLLBACK;

-- 2. Проверка некорректного внешнего ключа
BEGIN;

INSERT INTO client (id, name, address, phone, ownership_type_id)
VALUES (9002, 'Тестовый клиент', 'Алматы', '+77000000902', 999);

ROLLBACK;

-- 3. Обновление с корректным внешним ключом
BEGIN;

UPDATE client
SET ownership_type_id = 2
WHERE id = 1;

SELECT * FROM client WHERE id = 1;

ROLLBACK;

-- 4. Обновление с некорректным внешним ключом
BEGIN;

UPDATE client
SET ownership_type_id = 999
WHERE id = 1;

ROLLBACK;

-- 5. Удаление записи без зависимостей
BEGIN;

DELETE FROM ownership_type
WHERE id = 3;

SELECT * FROM ownership_type ORDER BY id;

ROLLBACK;

-- 6. Проверка правила ON DELETE NO ACTION
BEGIN;

DELETE FROM ownership_type
WHERE id = 1;

ROLLBACK;

-- 7. Проверка правила ON DELETE CASCADE
BEGIN;

-- Состояние до удаления
SELECT * FROM investment WHERE id = 1;
SELECT * FROM security_investment WHERE id = 1;

DELETE FROM investment
WHERE id = 1;

-- Состояние после удаления
SELECT * FROM investment WHERE id = 1;
SELECT * FROM security_investment WHERE id = 1;

ROLLBACK;

-- 8. Проверка правила ON UPDATE NO ACTION
BEGIN;

UPDATE ownership_type
SET id = 999
WHERE id = 1;

ROLLBACK;

-- 9. Проверка каскадного удаления депозита
BEGIN;

SELECT * FROM deposit_investment WHERE id = 2;

DELETE FROM investment
WHERE id = 2;

SELECT * FROM investment WHERE id = 2;
SELECT * FROM deposit_investment WHERE id = 2;

ROLLBACK;

-- 10. Проверка ограничения NOT NULL
BEGIN;

INSERT INTO client (
    id, name, address, phone, ownership_type_id
)
VALUES (
    9003, 'Тестовый клиент', 'Алматы',
    '+77000000903', NULL
);

ROLLBACK;
