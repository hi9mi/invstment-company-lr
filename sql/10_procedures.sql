CREATE OR REPLACE PROCEDURE close_security_investment(
    p_investment_id INTEGER,
    p_sale_date DATE,
    p_sale_price NUMERIC
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_start_date DATE;
    v_end_date DATE;
BEGIN
    SELECT i.start_date, i.end_date
    INTO v_start_date, v_end_date
    FROM investment AS i
    JOIN security_investment AS si ON i.id = si.id
    WHERE i.id = p_investment_id
      AND i.investment_type = 'SECURITY'
    FOR UPDATE OF i, si;

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'Security investment % not found',
            p_investment_id;
    END IF;

    IF v_end_date IS NOT NULL THEN
        RAISE EXCEPTION
            'Investment % is already closed',
            p_investment_id;
    END IF;

    IF p_sale_date IS NULL
        OR p_sale_date < v_start_date THEN
        RAISE EXCEPTION
            'Invalid sale date';
    END IF;

    IF p_sale_price IS NULL OR p_sale_price <= 0 THEN
        RAISE EXCEPTION
            'Sale price must be positive';
    END IF;

    UPDATE security_investment
    SET sale_price = p_sale_price
    WHERE id = p_investment_id;

    UPDATE investment
    SET end_date = p_sale_date
    WHERE id = p_investment_id;

    RAISE NOTICE
        'Investment % successfully closed',
        p_investment_id;
END;
$$;
