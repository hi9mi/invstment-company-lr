-- 1. Подготовка тестовых данных
BEGIN;

-- Защита от случайного выполнения в основной базе
DO $$
BEGIN
    IF current_database() <> 'investment_company_restore' THEN
        RAISE EXCEPTION 'Use the test database';
    END IF;
END;
$$;

INSERT INTO security_quote (
    id,
    quote_date,
    price,
    security_id
)
SELECT
    100000 + s.id * 10000 + g.n,
    DATE '1990-01-01' + g.n,
    ROUND((1000 + RANDOM() * 10000)::NUMERIC, 4),
    s.id
FROM security AS s
CROSS JOIN generate_series(0, 9999) AS g(n);

ANALYZE security_quote;
ANALYZE security;

SELECT COUNT(*) AS total_quotes
FROM security_quote;

-- 2. Однотабличный запрос без индекса по дате
EXPLAIN (ANALYZE, BUFFERS)
SELECT *
FROM security_quote
WHERE quote_date = '2010-01-01';

-- 3. Многотабличный запрос без индекса по дате
EXPLAIN (ANALYZE, BUFFERS)
SELECT
    s.name,
    sq.quote_date,
    sq.price
FROM security_quote AS sq
JOIN security AS s ON sq.security_id = s.id
WHERE sq.quote_date = '2010-01-01';

-- 4. Создание индекса по дате котировки
CREATE INDEX idx_security_quote_date
ON security_quote (quote_date);

ANALYZE security_quote;

-- 5. Однотабличный запрос с индексом
EXPLAIN (ANALYZE, BUFFERS)
SELECT *
FROM security_quote
WHERE quote_date = '2010-01-01';

-- 6. Многотабличный запрос с индексом
EXPLAIN (ANALYZE, BUFFERS)
SELECT
    s.name,
    sq.quote_date,
    sq.price
FROM security_quote AS sq
JOIN security AS s ON sq.security_id = s.id
WHERE sq.quote_date = '2010-01-01';

-- 7. Отмена экспериментальных изменений
ROLLBACK;

-- 8. Проверка исходного количества записей
SELECT COUNT(*) AS total_quotes
FROM security_quote;
