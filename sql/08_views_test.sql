-- 1. Обновление данных через представление
BEGIN;

-- Состояние до обновления
SELECT id, commission_rate
FROM v_active_investments
WHERE id = 4;

UPDATE v_active_investments
SET commission_rate = 12.00
WHERE id = 4;

-- Состояние представления после обновления
SELECT id, commission_rate
FROM v_active_investments
WHERE id = 4;

-- Проверка изменений в исходной таблице
SELECT id, commission_rate
FROM investment
WHERE id = 4;

ROLLBACK;

-- 2. Проверка WITH CHECK OPTION
BEGIN;

UPDATE v_active_investments
SET end_date = '2026-11-01'
WHERE id = 4;

ROLLBACK;

-- 3. Проверка необновляемого представления
BEGIN;

UPDATE v_client_investment_summary
SET total_amount = 5000000.00
WHERE client_id = 1;

ROLLBACK;

-- 4. Проверка состояния данных после тестирования
SELECT id, commission_rate, end_date
FROM investment
WHERE id = 4;

SELECT *
FROM v_client_investment_summary
ORDER BY client_id;
