-- 1. Обновляемое представление активных инвестиций
CREATE VIEW v_active_investments AS
SELECT
    id,
    amount,
    start_date,
    end_date,
    commission_rate,
    contract_id,
    investment_type
FROM investment
WHERE end_date IS NULL
WITH CHECK OPTION;

-- 2. Необновляемое представление статистики инвестиций
CREATE VIEW v_client_investment_summary AS
SELECT
    cl.id AS client_id,
    cl.name AS client_name,
    COUNT(i.id) AS investment_count,
    COALESCE(SUM(i.amount), 0) AS total_amount
FROM client AS cl
LEFT JOIN contract AS c ON cl.id = c.client_id
LEFT JOIN investment AS i ON c.id = i.contract_id
GROUP BY cl.id, cl.name;
