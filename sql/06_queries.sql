-- 1. Вывести все сведения о ценных бумагах
SELECT * FROM security;

-- 2. Вывести сведения о ценных бумагах
-- с изменённым порядком столбцов
SELECT
    name,
    annual_yield,
    rating,
    min_transaction_amount,
    description,
    security_type_id,
    id
FROM security;

-- 3. Вывести ценные бумаги с доходностью выше 10%
-- и минимальной суммой сделки не более 150000 тенге
SELECT
    name,
    rating,
    annual_yield,
    min_transaction_amount
FROM security
WHERE annual_yield > 10
  AND min_transaction_amount <= 150000;

-- 4. Вывести ценные бумаги с высоким рейтингом
SELECT id, name, rating, annual_yield
FROM security
WHERE rating IN ('AAA', 'AA+', 'AA');

-- 5. Вывести договоры с суммой от 3 до 6 млн тенге
SELECT id, number, amount, start_date, end_date
FROM contract
WHERE amount BETWEEN 3000000 AND 6000000;

-- 6. Вывести клиентов с названием, начинающимся на ТОО
SELECT id, name, address, phone
FROM client
WHERE name LIKE 'ТОО%';

-- 7. Подсчитать количество активных инвестиций
SELECT COUNT(*) AS active_investments
FROM investment
WHERE end_date IS NULL;

-- 8. Определить общую сумму договоров
SELECT SUM(amount) AS total_contract_amount
FROM contract;

-- 9. Определить среднюю доходность ценных бумаг
SELECT ROUND(AVG(annual_yield), 2) AS average_yield
FROM security;

-- 10. Определить минимальную и максимальную суммы инвестиций
SELECT
    MIN(amount) AS min_amount,
    MAX(amount) AS max_amount
FROM investment;

-- 11. Упорядочить ценные бумаги по убыванию доходности
SELECT id, name, rating, annual_yield
FROM security
ORDER BY annual_yield DESC;

-- 12. Сгруппировать инвестиции по видам
SELECT
    investment_type,
    COUNT(*) AS investment_count,
    SUM(amount) AS total_amount,
    ROUND(AVG(amount), 2) AS average_amount
FROM investment
GROUP BY investment_type;

-- 13. Вывести договоры с общей суммой инвестиций
-- более одного миллиона тенге
SELECT
    contract_id,
    COUNT(*) AS investment_count,
    SUM(amount) AS total_amount
FROM investment
GROUP BY contract_id
HAVING SUM(amount) > 1000000
ORDER BY total_amount DESC;

-- 14. Вывести договоры с названиями клиентов через JOIN
SELECT
    c.number,
    cl.name AS client_name,
    c.amount
FROM contract AS c
INNER JOIN client AS cl
    ON c.client_id = cl.id
ORDER BY c.id;

-- 15. Вывести договоры с названиями клиентов без JOIN
SELECT
    c.number,
    cl.name AS client_name,
    c.amount
FROM contract AS c, client AS cl
WHERE c.client_id = cl.id
ORDER BY c.id;

-- 16. Вывести статистику договоров по всем клиентам
SELECT
    cl.id,
    cl.name AS client_name,
    COUNT(c.id) AS contract_count,
    COALESCE(SUM(c.amount), 0) AS total_amount
FROM client AS cl
LEFT JOIN contract AS c
    ON cl.id = c.client_id
GROUP BY cl.id, cl.name
ORDER BY cl.id;

-- 17. Вывести ценные бумаги с доходностью выше средней
SELECT id, name, rating, annual_yield
FROM security
WHERE annual_yield > (
    SELECT AVG(annual_yield)
    FROM security
)
ORDER BY annual_yield DESC;

-- 18. Вывести клиентов с крупными договорами
SELECT id, name, address
FROM client
WHERE id IN (
    SELECT client_id
    FROM contract
    WHERE amount > 4000000
)
ORDER BY id;

-- 19. Вывести бумаги с доходностью выше хотя бы одной облигации
SELECT id, name, annual_yield
FROM security
WHERE annual_yield > ANY (
    SELECT annual_yield
    FROM security
    WHERE security_type_id = 2
)
ORDER BY annual_yield DESC;

-- 20. Вывести бумаги с доходностью выше всех облигаций
SELECT id, name, annual_yield
FROM security
WHERE annual_yield > ALL (
    SELECT annual_yield
    FROM security
    WHERE security_type_id = 2
)
ORDER BY annual_yield DESC;

-- 21. Прибыль завершенных сделок
WITH gross AS (
    SELECT i.id, s.name AS security_name,
           st.id AS type_id, cl.name AS client_name, i.amount,
           i.commission_rate,
           ROUND((si.sale_price - si.purchase_price)
                 * si.quantity, 2) AS gross_profit
    FROM investment AS i
    JOIN security_investment AS si ON i.id = si.id
    JOIN security AS s ON si.security_id = s.id
    JOIN security_type AS st ON s.security_type_id = st.id
    JOIN contract AS c ON i.contract_id = c.id
    JOIN client AS cl ON c.client_id = cl.id
    WHERE i.investment_type = 'SECURITY'
      AND i.end_date IS NOT NULL
      AND si.sale_price IS NOT NULL
), profit AS (
    SELECT *, ROUND(GREATEST(gross_profit, 0)
                   * commission_rate / 100, 2) AS company_profit
    FROM gross
)
SELECT id, security_name, client_name, amount,
       gross_profit, company_profit,
       gross_profit - company_profit AS client_profit
FROM profit
ORDER BY id;

-- 22. Сравнение видов ценных бумаг
WITH gross AS (
    SELECT i.id, s.name AS security_name,
           st.id AS type_id, cl.name AS client_name, i.amount,
           i.commission_rate,
           ROUND((si.sale_price - si.purchase_price)
                 * si.quantity, 2) AS gross_profit
    FROM investment AS i
    JOIN security_investment AS si ON i.id = si.id
    JOIN security AS s ON si.security_id = s.id
    JOIN security_type AS st ON s.security_type_id = st.id
    JOIN contract AS c ON i.contract_id = c.id
    JOIN client AS cl ON c.client_id = cl.id
    WHERE i.investment_type = 'SECURITY'
      AND i.end_date IS NOT NULL
      AND si.sale_price IS NOT NULL
), profit AS (
    SELECT *, ROUND(GREATEST(gross_profit, 0)
                   * commission_rate / 100, 2) AS company_profit
    FROM gross
)
SELECT st.name AS security_type, COUNT(p.id) AS deal_count,
       SUM(p.gross_profit) AS gross_profit,
       SUM(p.company_profit) AS company_profit,
       SUM(p.gross_profit - p.company_profit) AS client_profit
FROM security_type AS st
LEFT JOIN profit AS p ON st.id = p.type_id
GROUP BY st.id, st.name
ORDER BY (SUM(p.company_profit) > 0 AND
          SUM(p.gross_profit - p.company_profit) > 0)
          DESC NULLS LAST, client_profit DESC NULLS LAST, st.id;

-- Граничный тест: 0.05 прибыли при комиссии 10%.
-- Изменения откатываются; запись 1 уже завершена.
BEGIN;
UPDATE security_investment
SET quantity = 1, purchase_price = 1.0000, sale_price = 1.0500
WHERE id = 1;
UPDATE investment SET commission_rate = 10.00 WHERE id = 1;
SET CONSTRAINTS ALL IMMEDIATE;
WITH gross AS (
    SELECT ROUND((si.sale_price - si.purchase_price)
                 * si.quantity, 2) AS gross_profit,
           i.commission_rate
    FROM investment i JOIN security_investment si ON si.id = i.id
    WHERE i.id = 1
), profit AS (
    SELECT gross_profit, ROUND(GREATEST(gross_profit, 0)
           * commission_rate / 100, 2) AS company_profit
    FROM gross
)
SELECT p.gross_profit, p.company_profit,
       p.gross_profit - p.company_profit AS client_profit,
       (p.gross_profit = f.gross_profit AND
        p.company_profit = f.company_profit AND
        p.gross_profit - p.company_profit = f.client_profit) AS matches
FROM profit p CROSS JOIN calculate_security_profit(1) f;
ROLLBACK;
