-- 1. Добавление инвестиции с корректным подтипом
BEGIN;

INSERT INTO investment (
    id, amount, start_date, commission_rate,
    contract_id, investment_type
)
VALUES (
    9001, 500000.00, '2026-06-01', 10.00,
    1, 'DEPOSIT'
);

INSERT INTO deposit_investment (
    id, interest_rate, maturity_date, bank_id
)
VALUES (9001, 14.00, '2026-12-01', 1);

SET CONSTRAINTS ALL IMMEDIATE;

SELECT * FROM investment WHERE id = 9001;
SELECT * FROM deposit_investment WHERE id = 9001;

ROLLBACK;

-- 2. Добавление инвестиции без дочерней записи
BEGIN;

INSERT INTO investment (
    id, amount, start_date, commission_rate,
    contract_id, investment_type
)
VALUES (
    9001, 500000.00, '2026-06-01', 10.00,
    1, 'DEPOSIT'
);

SET CONSTRAINTS ALL IMMEDIATE;

ROLLBACK;

-- 3. Добавление инвестиции с неправильным подтипом
BEGIN;

INSERT INTO investment (
    id, amount, start_date, commission_rate,
    contract_id, investment_type
)
VALUES (
    9001, 500000.00, '2026-06-01', 10.00,
    1, 'SECURITY'
);

INSERT INTO deposit_investment (
    id, interest_rate, maturity_date, bank_id
)
VALUES (9001, 14.00, '2026-12-01', 1);

SET CONSTRAINTS ALL IMMEDIATE;

ROLLBACK;

-- 4. Попытка добавления второго подтипа
BEGIN;

INSERT INTO deposit_investment (
    id, interest_rate, maturity_date, bank_id
)
VALUES (1, 14.00, '2026-12-01', 1);

SET CONSTRAINTS ALL IMMEDIATE;

ROLLBACK;

-- 5. Корректное обновление инвестиции
BEGIN;

UPDATE investment
SET commission_rate = 15.00
WHERE id = 4;

SET CONSTRAINTS ALL IMMEDIATE;

SELECT * FROM investment WHERE id = 4;

ROLLBACK;

-- 6. Некорректное изменение типа инвестиции
BEGIN;

UPDATE investment
SET investment_type = 'DEPOSIT'
WHERE id = 4;

SET CONSTRAINTS ALL IMMEDIATE;

ROLLBACK;

-- 7. Некорректное изменение идентификатора подтипа
BEGIN;

UPDATE security_investment
SET id = 5
WHERE id = 4;

SET CONSTRAINTS ALL IMMEDIATE;

ROLLBACK;

-- 8. Запрет удаления подтипа SECURITY
BEGIN;

DELETE FROM security_investment
WHERE id = 1;

SET CONSTRAINTS ALL IMMEDIATE;

ROLLBACK;

-- 9. Запрет удаления подтипа DEPOSIT
BEGIN;

DELETE FROM deposit_investment
WHERE id = 2;

SET CONSTRAINTS ALL IMMEDIATE;

ROLLBACK;

-- 10. Каскадное удаление инвестиции SECURITY
BEGIN;

DELETE FROM investment
WHERE id = 1;

SET CONSTRAINTS ALL IMMEDIATE;

SELECT * FROM investment WHERE id = 1;
SELECT * FROM security_investment WHERE id = 1;

ROLLBACK;

-- 11. Каскадное удаление инвестиции DEPOSIT
BEGIN;

DELETE FROM investment
WHERE id = 2;

SET CONSTRAINTS ALL IMMEDIATE;

SELECT * FROM investment WHERE id = 2;
SELECT * FROM deposit_investment WHERE id = 2;

ROLLBACK;

-- 12. Итоговая проверка целостности наследования
SELECT
    i.id,
    i.investment_type,
    si.id IS NOT NULL AS has_security,
    di.id IS NOT NULL AS has_deposit,
    CASE
        WHEN i.investment_type = 'SECURITY'
            AND si.id IS NOT NULL
            AND di.id IS NULL THEN 'VALID'
        WHEN i.investment_type = 'DEPOSIT'
            AND di.id IS NOT NULL
            AND si.id IS NULL THEN 'VALID'
        ELSE 'INVALID'
    END AS integrity_status
FROM investment AS i
LEFT JOIN security_investment AS si ON i.id = si.id
LEFT JOIN deposit_investment AS di ON i.id = di.id
ORDER BY i.id;
