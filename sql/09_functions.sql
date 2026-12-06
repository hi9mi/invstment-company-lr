CREATE OR REPLACE FUNCTION calculate_security_profit(
    p_investment_id INTEGER
)
RETURNS TABLE (
    gross_profit NUMERIC,
    company_profit NUMERIC,
    client_profit NUMERIC
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_gross_profit NUMERIC;
    v_commission_rate NUMERIC;
    v_company_profit NUMERIC;
BEGIN
    SELECT
        (si.sale_price - si.purchase_price) * si.quantity,
        i.commission_rate
    INTO
        v_gross_profit,
        v_commission_rate
    FROM investment AS i
    JOIN security_investment AS si ON i.id = si.id
    WHERE i.id = p_investment_id
      AND i.investment_type = 'SECURITY'
      AND i.end_date IS NOT NULL
      AND si.sale_price IS NOT NULL;

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'Completed security investment % not found',
            p_investment_id;
    END IF;

    v_gross_profit := ROUND(v_gross_profit, 2);

    v_company_profit := ROUND(
        GREATEST(v_gross_profit, 0)
        * v_commission_rate / 100,
        2
    );

    RETURN QUERY SELECT
        v_gross_profit,
        v_company_profit,
        v_gross_profit - v_company_profit;
END;
$$;
