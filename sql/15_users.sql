-- 1. Создание пользователей базы данных
CREATE USER investment_reader;

CREATE USER investment_operator;

-- 2. Разрешение подключения к базе данных
GRANT CONNECT ON DATABASE investment_company
TO investment_reader, investment_operator;

-- 3. Разрешение доступа к схеме public
GRANT USAGE ON SCHEMA public
TO investment_reader, investment_operator;

-- 4. Назначение прав на чтение
GRANT SELECT ON ALL TABLES IN SCHEMA public
TO investment_reader, investment_operator;

-- 5. Назначение прав на изменение данных
GRANT INSERT, UPDATE ON TABLE bank
TO investment_operator;

-- 6. Проверка назначенных привилегий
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
