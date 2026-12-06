# Investment Company

Учебная информационная система «Инвестиционная компания», разработанная в рамках лабораторных работ № 1–7 по дисциплине «Базы данных». **Вариант № 21.**

Проект включает реляционную базу данных PostgreSQL и настольное клиентское приложение на Java. Система предназначена для учета клиентов, договоров, вложений в ценные бумаги и банковских депозитов, хранения котировок и расчета финансовых результатов завершенных сделок.

## Содержание

- [Возможности](#возможности)
- [Технологии](#технологии)
- [Структура базы данных](#структура-базы-данных)
- [Структура репозитория](#структура-репозитория)
- [Запуск проекта](#запуск-проекта)
- [Тестирование](#тестирование)
- [Администрирование](#администрирование)
- [Лабораторные работы](#лабораторные-работы)
- [Документация](#документация)

## Возможности

- Просмотр, добавление, редактирование и удаление данных всех десяти таблиц через клиентское приложение.
- Учет двух видов инвестиций: `SECURITY` (ценные бумаги) и `DEPOSIT` (банковские депозиты).
- Согласованное изменение родительских и дочерних записей инвестиций в одной транзакции.
- Фильтрация ценных бумаг по доходности и рейтингу с использованием параметризованных SQL-запросов.
- Расчет общей прибыли, комиссии компании и прибыли клиента через хранимую функцию.
- Завершение вложений в ценные бумаги через хранимую процедуру с возможностью сохранения или отмены изменений.
- Контроль ссылочной целостности и наследования с помощью ограничений и отложенных триггеров.
- Разграничение прав доступа, резервное копирование, восстановление и исследование эффективности индексов.

## Технологии

| Технология | Назначение |
| --- | --- |
| PostgreSQL 17 (17.12 в учебной среде) | Хранение данных, SQL, транзакции и ограничения |
| PL/pgSQL | Хранимые функции, процедуры и триггеры |
| Oracle SQL Developer Data Modeler 24.3.1 | Проектирование логической и реляционной моделей |
| Docker / Docker Compose | Развертывание PostgreSQL в контейнере |
| Java 21 | Язык клиентского приложения |
| Swing | Графический интерфейс настольного приложения |
| JDBC / pgJDBC 42.7.15 | Доступ к PostgreSQL |
| Apache Maven | Сборка проекта и управление зависимостями |
| WSL 2 / WSLg | Среда разработки и запуска на Windows |
| psql | Выполнение SQL-скриптов и проверка результатов |

PostgreSQL используется в качестве фактической СУБД, а Oracle Data Modeler — только для проектирования. Денежные значения хранятся в `NUMERIC` и обрабатываются в Java с помощью `BigDecimal`.

Клиентское приложение использует стандартный JDBC без Spring и ORM, чтобы явно продемонстрировать SQL-запросы, соединения, обработку исключений и управление транзакциями.

## Структура базы данных

```mermaid
erDiagram
    ownership_type ||--o{ client : contains
    client ||--o{ contract : signs
    contract ||--o{ investment : includes
    security_type ||--o{ security : classifies
    security ||--o{ security_quote : has
    security ||--o{ security_investment : references
    bank ||--o{ deposit_investment : holds
    investment ||--o| security_investment : SECURITY
    investment ||--o| deposit_investment : DEPOSIT
```

| Таблица | Назначение |
| --- | --- |
| `ownership_type` | Формы собственности клиентов |
| `client` | Клиенты компании |
| `contract` | Договоры с клиентами |
| `security_type` | Виды ценных бумаг |
| `security` | Ценные бумаги, рейтинг и доходность |
| `security_quote` | История котировок |
| `bank` | Банки |
| `investment` | Общие сведения об инвестициях |
| `security_investment` | Вложения в ценные бумаги |
| `deposit_investment` | Банковские депозиты |

Каждая инвестиция должна иметь ровно одну дочернюю запись, соответствующую ее `investment_type`. Это правило контролируют отложенные триггеры. При удалении родительской инвестиции дочерняя запись удаляется каскадно (`ON DELETE CASCADE`).

### Расчет прибыли

Для завершенных вложений в ценные бумаги используется единое правило округления:

```text
gross_profit   = ROUND((sale_price - purchase_price) * quantity, 2)
company_profit = ROUND(GREATEST(gross_profit, 0) * commission_rate / 100, 2)
client_profit  = gross_profit - company_profit
```

При убытке комиссия компании равна нулю. Расчет реализован в SQL-запросах и функции `calculate_security_profit`.

На исходных учебных данных три завершенные сделки с акциями принесли компании 26 000 ₸, а клиентам — суммарно 189 000 ₸. Для облигаций и векселей завершенных сделок нет, поэтому выбор акций обоснован только в пределах этой выборки.

## Структура репозитория

Основные каталоги и файлы:

```text
.
├── sql/
│   ├── 01_schema.sql
│   ├── 02_seed.sql
│   ├── 03_integrity.sql
│   ├── 04_constraints.sql
│   ├── 05_constraints_test.sql
│   ├── 06_queries.sql
│   ├── 07_views.sql
│   ├── 08_views_test.sql
│   ├── 09_functions.sql
│   ├── 10_procedures.sql
│   ├── 11_triggers.sql
│   ├── 12_routines_test.sql
│   ├── 13_triggers_test.sql
│   ├── 14_transactions.sql
│   ├── 15_users.sql
│   ├── 16_permissions_test.sql
│   ├── 16b_revoke.sql
│   ├── 17_indexes.sql
│   └── 18_profit_revision.sql
├── app/
│   ├── pom.xml
│   └── src/main/java/com/investment/
│       ├── Main.java
│       ├── config/
│       │   └── Database.java
│       ├── repository/
│       │   ├── TableRepository.java
│       │   ├── CrudRepository.java
│       │   ├── InvestmentCrudRepository.java
│       │   ├── SecurityRepository.java
│       │   ├── InvestmentRepository.java
│       │   └── TriggerRepository.java
│       └── ui/
│           ├── MainFrame.java
│           ├── TablesPanel.java
│           ├── QueriesPanel.java
│           ├── InvestmentsPanel.java
│           └── TriggersPanel.java
└── README.md
```

В корне также находится конфигурация Docker Compose. Каталог `backups/` используется для создаваемых резервных копий. Старые классы `BankRepository` и `BankDialog` могут присутствовать как первоначальная реализация CRUD.

## Запуск проекта

### Требования

- Docker с Docker Compose v2;
- JDK 21;
- Apache Maven;
- графическое окружение для Swing (на Windows при запуске из WSL — WSLg).

### 1. Запуск PostgreSQL

Из корня репозитория:

```bash
docker compose up -d
docker compose ps
```

Параметры подключения в учебной конфигурации:

| Параметр | Значение |
| --- | --- |
| Сервис Docker Compose | `postgres` |
| Контейнер | `investment-db` |
| Хост | `127.0.0.1` |
| Порт | `5432` |
| База данных | `investment_company` |
| Пользователь | `investment` |
| Пароль | Значение, заданное в конфигурации PostgreSQL |

Пароль не следует сохранять в README, исходном коде или публикуемых файлах конфигурации.

### 2. Инициализация базы данных

На новой пустой базе выполните следующие скрипты в указанном порядке. Скрипты тестирования и администрирования для обычного запуска приложения не нужны.

```bash
set -e
for script in \
    01_schema.sql \
    02_seed.sql \
    04_constraints.sql \
    07_views.sql \
    09_functions.sql \
    10_procedures.sql \
    11_triggers.sql
do
    docker compose exec -T postgres \
        psql -U investment -d investment_company \
        -v ON_ERROR_STOP=1 --single-transaction -f - \
        < "sql/$script"
done
```

Запускайте блок в Bash/WSL. Инициализация рассчитана на пустую базу: повторное выполнение поверх существующих таблиц может вызвать ошибки дублирования объектов и данных.

### 3. Подключение через psql

```bash
docker compose exec postgres \
    psql -U investment -d investment_company
```

```sql
SELECT current_database(), current_user;
SELECT * FROM v_active_investments ORDER BY id;
SELECT * FROM calculate_security_profit(1);
```

Команды psql `\dt`, `\dv`, `\df` позволяют просмотреть таблицы, представления и функции/процедуры. Для выхода используйте `\q`.

### 4. Запуск Java-приложения

Из корня репозитория:

```bash
cd app
read -rsp "Database password: " DB_PASSWORD
printf '\n'
export DB_PASSWORD
mvn clean compile exec:java
```

Приложение использует JDBC URL `jdbc:postgresql://127.0.0.1:5432/investment_company`, пользователя `investment` и пароль из переменной окружения `DB_PASSWORD`.

В интерфейсе доступны четыре вкладки:

| Вкладка | Назначение |
| --- | --- |
| Таблицы | Просмотр и CRUD, включая согласованные операции с инвестициями |
| Запросы | Поиск ценных бумаг по доходности и рейтингу |
| Инвестиции | Расчет прибыли и завершение вложений через серверные функции и процедуры |
| Триггеры | Демонстрация разрешенных и запрещенных изменений с откатом |

Для корректировки прав доступа в рабочей системе следует использовать отдельную роль приложения с минимально необходимыми привилегиями, а не учебного администратора.

## Тестирование

SQL-проверки выполняются через `psql`. Например, запуск запросов ЛР № 4:

```bash
docker compose exec -T postgres \
    psql -U investment -d investment_company \
    -v ON_ERROR_STOP=1 -P pager=off -a -f - \
    < sql/06_queries.sql 2>&1
```

Для скриптов с намеренно вызываемыми ошибками используйте `ON_ERROR_STOP=0`:

```bash
docker compose exec -T postgres \
    psql -U investment -d investment_company \
    -v ON_ERROR_STOP=0 -P pager=off -a -f - \
    < sql/13_triggers_test.sql 2>&1
```

| Скрипт | Проверка |
| --- | --- |
| `03_integrity.sql` | Внешние ключи и каскадное удаление |
| `05_constraints_test.sql` | CHECK, UNIQUE и допустимые значения |
| `06_queries.sql` | 22 запроса, включая сравнение видов ценных бумаг |
| `08_views_test.sql` | Обновляемые и необновляемые представления |
| `12_routines_test.sql` | Хранимая функция и процедура |
| `13_triggers_test.sql` | Целостность наследования инвестиций |
| `18_profit_revision.sql` | Согласованность расчета прибыли и граничный тест округления |

Скрипт `18_profit_revision.sql` следует выполнять после создания функций и триггеров. При прибыли 0,05 ₸ и комиссии 10% ожидаются комиссия 0,01 ₸, прибыль клиента 0,04 ₸ и `matches = t`.

В клиентском приложении практически проверены CRUD для выбранных обычных таблиц и обоих подтипов инвестиций, параметризованные запросы, обработка ошибок, `ROLLBACK` и `COMMIT` с подтверждением сохранности данных через отдельное подключение к PostgreSQL. Тестовые инвестиции после проверки удалены.

## Администрирование

### Транзакции и права доступа

Скрипты `14_transactions.sql`, `15_users.sql`, `16_permissions_test.sql` и `16b_revoke.sql` демонстрируют фиксацию и откат транзакций, создание пользователей, назначение и отзыв прав.

- `investment_reader` — чтение данных.
- `investment_operator` — чтение и добавление записей в `bank`; первоначально предоставляется также право `UPDATE`, которое затем отзывается.

Пароли ролей задаются интерактивно через `\password` в psql. Скрипты администрирования изменяют состояние БД и не предназначены для автоматического запуска при каждой сборке приложения. После демонстрации транзакций и прав следует удалить созданную тестовую запись банка с ID 9001, если это именно запись данного эксперимента.

### Резервное копирование

Из корня репозитория:

```bash
mkdir -p backups

docker compose exec -T postgres \
    pg_dump -U investment -d investment_company \
    --format=custom --verbose \
    > backups/investment_company.dump
```

Восстановление в отдельную тестовую базу (она не должна уже существовать):

```bash
docker compose exec -T postgres \
    createdb -U investment investment_company_restore

docker compose exec -T postgres \
    pg_restore -U investment -d investment_company_restore \
    --exit-on-error --single-transaction --verbose \
    < backups/investment_company.dump
```

Обычный `pg_dump` не сохраняет глобальные роли и их пароли. Для восстановления архива с правами доступа в другом кластере необходимо предварительно создать соответствующие роли.

### Исследование индексов

`17_indexes.sql` выполняется только в восстановленной тестовой базе `investment_company_restore`:

```bash
docker compose exec -T postgres \
    psql -U investment -d investment_company_restore \
    -v ON_ERROR_STOP=1 -P pager=off -a -f - \
    < sql/17_indexes.sql 2>&1
```

Эксперимент сравнивает планы `EXPLAIN (ANALYZE, BUFFERS)` до и после создания индекса по дате котировки на расширенном наборе данных (60 030 записей). Экспериментальные изменения отменяются транзакцией.

### Остановка проекта

```bash
docker compose down
```

Не добавляйте флаг `-v`, если нужно сохранить данные в томе PostgreSQL.

## Лабораторные работы

| № | Тема |
| --- | --- |
| 1 | Построение информационно-логической модели данных |
| 2 | Проектирование реляционной базы данных |
| 3 | Основы SQL. Создание базы данных |
| 4 | Основы SQL. Запросы. Представления |
| 5 | Хранимые функции, процедуры и триггеры |
| 6 | Администрирование и защита баз данных |
| 7 | Технологии доступа к базам данных. Клиентское приложение |

## Документация

Учебная основа: Качесова Л. Ю. *Методические указания к выполнению лабораторных работ по дисциплине «Базы данных»*. Барнаул: АлтГТУ, 2020. 51 с.; инструкция и лекционные материалы электронного курса по темам 1–7.

- [Oracle SQL Developer Data Modeler 24.3 — User’s Guide](https://docs.oracle.com/en/database/oracle/sql-developer-data-modeler/24.3/dmdug/index.html)
- [PostgreSQL 17 — Documentation](https://www.postgresql.org/docs/17/index.html)
- [Docker Compose](https://docs.docker.com/compose/)
- [Microsoft Learn — графические приложения Linux в WSL](https://learn.microsoft.com/ru-ru/windows/wsl/tutorials/gui-apps)
- [Java SE 21 — API Specification](https://docs.oracle.com/en/java/javase/21/docs/api/index.html)
- [pgJDBC — Documentation](https://jdbc.postgresql.org/documentation/)
- [Apache Maven — Getting Started Guide](https://maven.apache.org/guides/getting-started/)
- [Spring Framework — Data Access with JDBC](https://docs.spring.io/spring-framework/reference/data-access/jdbc.html) (дополнительный источник; Spring в проекте не используется).

---

Учебный проект. Данные вымышленные и не предназначены для принятия реальных инвестиционных решений.
