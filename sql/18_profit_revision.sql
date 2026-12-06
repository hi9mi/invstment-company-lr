-- Заменить запрос 21 в 06_queries.sql, добавить запрос 22.
-- Выполнять отдельно после ЛР 5 для граничного теста.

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
