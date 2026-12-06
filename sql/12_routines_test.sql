-- 1. Расчёт прибыли завершённых инвестиций
SELECT * FROM calculate_security_profit(1);
SELECT * FROM calculate_security_profit(3);
SELECT * FROM calculate_security_profit(6);

-- 2. Попытка расчёта прибыли активной инвестиции
SELECT * FROM calculate_security_profit(4);

-- 3. Попытка расчёта прибыли банковского депозита
SELECT * FROM calculate_security_profit(2);

-- 4. Попытка расчёта прибыли несуществующей инвестиции
SELECT * FROM calculate_security_profit(999);

-- 5. Завершение активной инвестиции
BEGIN;

-- Состояние до вызова процедуры
SELECT * FROM investment WHERE id = 4;
SELECT * FROM security_investment WHERE id = 4;

CALL close_security_investment(
    4,
    '2026-10-01',
    10450.00
);

-- Состояние после вызова процедуры
SELECT * FROM investment WHERE id = 4;
SELECT * FROM security_investment WHERE id = 4;

-- Расчёт прибыли завершённой инвестиции
SELECT * FROM calculate_security_profit(4);

ROLLBACK;

-- 6. Попытка повторного завершения инвестиции
CALL close_security_investment(
    1,
    '2026-10-01',
    1520.00
);

-- 7. Проверка некорректной даты продажи
CALL close_security_investment(
    4,
    '2026-05-01',
    10450.00
);

-- 8. Проверка некорректной цены продажи
CALL close_security_investment(
    4,
    '2026-10-01',
    -100.00
);

-- 9. Попытка завершения депозита через процедуру
-- для вложений в ценные бумаги
CALL close_security_investment(
    5,
    '2026-10-01',
    10000.00
);

-- 10. Попытка завершения несуществующей инвестиции
CALL close_security_investment(
    999,
    '2026-10-01',
    10000.00
);

-- 11. Проверка состояния инвестиции после тестирования
SELECT * FROM investment WHERE id = 4;

SELECT * FROM security_investment WHERE id = 4;
