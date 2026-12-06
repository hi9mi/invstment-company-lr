-- Проверка целостности наследования инвестиций
CREATE OR REPLACE FUNCTION validate_investment_subtype(
    p_investment_id INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS $$
DECLARE
    v_type VARCHAR(8);
    v_has_security BOOLEAN;
    v_has_deposit BOOLEAN;
BEGIN
    SELECT investment_type
    INTO v_type
    FROM investment
    WHERE id = p_investment_id
    FOR NO KEY UPDATE;

    IF NOT FOUND THEN
        RETURN;
    END IF;

    SELECT EXISTS (
        SELECT 1
        FROM security_investment
        WHERE id = p_investment_id
    )
    INTO v_has_security;

    SELECT EXISTS (
        SELECT 1
        FROM deposit_investment
        WHERE id = p_investment_id
    )
    INTO v_has_deposit;

    IF v_type = 'SECURITY' THEN
        IF NOT v_has_security OR v_has_deposit THEN
            RAISE EXCEPTION
                'Investment % must have only SECURITY subtype',
                p_investment_id;
        END IF;
    ELSIF v_type = 'DEPOSIT' THEN
        IF NOT v_has_deposit OR v_has_security THEN
            RAISE EXCEPTION
                'Investment % must have only DEPOSIT subtype',
                p_investment_id;
        END IF;
    END IF;
END;
$$;

-- Триггерная функция проверки подтипов
CREATE OR REPLACE FUNCTION check_investment_subtype()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        PERFORM validate_investment_subtype(NEW.id);

    ELSIF TG_OP = 'UPDATE' THEN
        PERFORM validate_investment_subtype(NEW.id);

        IF OLD.id IS DISTINCT FROM NEW.id THEN
            PERFORM validate_investment_subtype(OLD.id);
        END IF;

    ELSIF TG_OP = 'DELETE' THEN
        PERFORM validate_investment_subtype(OLD.id);
    END IF;

    RETURN NULL;
END;
$$;

-- Контроль целостности родительской инвестиции
CREATE CONSTRAINT TRIGGER trg_investment_subtype
AFTER INSERT OR UPDATE OR DELETE
ON investment
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW
EXECUTE FUNCTION check_investment_subtype();

-- Контроль целостности вложений в ценные бумаги
CREATE CONSTRAINT TRIGGER trg_security_investment_subtype
AFTER INSERT OR UPDATE OR DELETE
ON security_investment
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW
EXECUTE FUNCTION check_investment_subtype();

-- Контроль целостности банковских депозитов
CREATE CONSTRAINT TRIGGER trg_deposit_investment_subtype
AFTER INSERT OR UPDATE OR DELETE
ON deposit_investment
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW
EXECUTE FUNCTION check_investment_subtype();
