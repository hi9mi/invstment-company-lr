-- 1. Отзыв права изменения записей
REVOKE UPDATE ON TABLE bank
FROM investment_operator;

-- 2. Проверка оставшихся привилегий
SELECT
    grantee,
    table_name,
    privilege_type
FROM information_schema.role_table_grants
WHERE grantee IN (
    'investment_reader',
    'investment_operator'
)
AND table_schema = 'public'
AND table_name = 'bank'
ORDER BY grantee, privilege_type;
