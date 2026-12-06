-- 1. Добавление договора с корректными данными
BEGIN;

INSERT INTO contract (
    id, number, start_date, end_date, amount, client_id
)
VALUES (
    9001, 'TEST-001', '2026-06-01', '2026-12-31', 100000.00, 1
);

SELECT * FROM contract WHERE id = 9001;

ROLLBACK;

-- 2. Проверка положительной суммы договора
BEGIN;

INSERT INTO contract (
    id, number, start_date, end_date, amount, client_id
)
VALUES (
    9001, 'TEST-001', '2026-06-01', '2026-12-31', -100000.00, 1
);

ROLLBACK;

-- 3. Проверка дат договора
BEGIN;

INSERT INTO contract (
    id, number, start_date, end_date, amount, client_id
)
VALUES (
    9001, 'TEST-001', '2026-06-01', '2026-01-01', 100000.00, 1
);

ROLLBACK;

-- 4. Добавление корректной инвестиции
BEGIN;

INSERT INTO investment (
    id, amount, start_date, end_date,
    commission_rate, contract_id, investment_type
)
VALUES (
    9001, 500000.00, '2026-06-01', NULL,
    10.00, 1, 'DEPOSIT'
);

INSERT INTO deposit_investment (
    id, interest_rate, maturity_date, bank_id
)
VALUES (9001, 14.00, '2026-12-01', 1);

SELECT * FROM investment WHERE id = 9001;

ROLLBACK;

-- 5. Проверка положительной суммы инвестиции
BEGIN;

INSERT INTO investment (
    id, amount, start_date, end_date,
    commission_rate, contract_id, investment_type
)
VALUES (
    9001, -500000.00, '2026-06-01', NULL,
    10.00, 1, 'DEPOSIT'
);

ROLLBACK;

-- 6. Проверка дат инвестиции
BEGIN;

INSERT INTO investment (
    id, amount, start_date, end_date,
    commission_rate, contract_id, investment_type
)
VALUES (
    9001, 500000.00, '2026-06-01', '2026-05-01',
    10.00, 1, 'DEPOSIT'
);

ROLLBACK;

-- 7. Проверка диапазона комиссии
BEGIN;

INSERT INTO investment (
    id, amount, start_date, end_date,
    commission_rate, contract_id, investment_type
)
VALUES (
    9001, 500000.00, '2026-06-01', NULL,
    120.00, 1, 'DEPOSIT'
);

ROLLBACK;

-- 8. Проверка допустимого типа инвестиции
BEGIN;

INSERT INTO investment (
    id, amount, start_date, end_date,
    commission_rate, contract_id, investment_type
)
VALUES (
    9001, 500000.00, '2026-06-01', NULL,
    10.00, 1, 'OTHER'
);

ROLLBACK;

-- 9. Проверка минимальной суммы сделки
BEGIN;

INSERT INTO security (
    id, name, rating, annual_yield,
    min_transaction_amount, security_type_id
)
VALUES (
    9001, 'Test Security', 'AA', 10.00, -50000.00, 1
);

ROLLBACK;

-- 10. Добавление корректной котировки
BEGIN;

INSERT INTO security_quote (id, quote_date, price, security_id)
VALUES (9001, '2026-11-01', 1550.00, 1);

SELECT * FROM security_quote WHERE id = 9001;

ROLLBACK;

-- 11. Проверка стоимости ценной бумаги
BEGIN;

INSERT INTO security_quote (id, quote_date, price, security_id)
VALUES (9001, '2026-11-01', -1550.00, 1);

ROLLBACK;

-- 12. Проверка количества ценных бумаг
BEGIN;

UPDATE security_investment
SET quantity = 0
WHERE id = 1;

ROLLBACK;

-- 13. Проверка цены покупки
BEGIN;

UPDATE security_investment
SET purchase_price = -100
WHERE id = 1;

ROLLBACK;

-- 14. Проверка цены продажи
BEGIN;

UPDATE security_investment
SET sale_price = -100
WHERE id = 1;

ROLLBACK;

-- 15. Проверка процентной ставки депозита
BEGIN;

UPDATE deposit_investment
SET interest_rate = -5.00
WHERE id = 2;

ROLLBACK;

-- 16. Проверка допустимых котировок
BEGIN;

INSERT INTO security_quote (id, quote_date, price, security_id)
VALUES
    (9001, '2026-11-01', 1550.00, 1),
    (9002, '2026-11-01', 980.00, 2);

SELECT * FROM security_quote
WHERE id IN (9001, 9002);

ROLLBACK;

-- 17. Проверка составного ограничения UNIQUE
BEGIN;

INSERT INTO security_quote (id, quote_date, price, security_id)
VALUES (9001, '2026-06-01', 1500.00, 1);

ROLLBACK;

-- 18. Проверка сохранности исходных данных
SELECT 'ownership_type' AS table_name, COUNT(*) AS row_count
FROM ownership_type
UNION ALL
SELECT 'client', COUNT(*) FROM client
UNION ALL
SELECT 'contract', COUNT(*) FROM contract
UNION ALL
SELECT 'security_type', COUNT(*) FROM security_type
UNION ALL
SELECT 'security', COUNT(*) FROM security
UNION ALL
SELECT 'security_quote', COUNT(*) FROM security_quote
UNION ALL
SELECT 'bank', COUNT(*) FROM bank
UNION ALL
SELECT 'investment', COUNT(*) FROM investment
UNION ALL
SELECT 'security_investment', COUNT(*) FROM security_investment
UNION ALL
SELECT 'deposit_investment', COUNT(*) FROM deposit_investment;
