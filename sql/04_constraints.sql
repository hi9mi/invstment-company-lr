ALTER TABLE contract
    ADD CONSTRAINT contract_amount_check
        CHECK (amount > 0),
    ADD CONSTRAINT contract_dates_check
        CHECK (end_date > start_date);

ALTER TABLE investment
    ADD CONSTRAINT investment_amount_check
        CHECK (amount > 0),
    ADD CONSTRAINT investment_dates_check
        CHECK (end_date IS NULL OR end_date >= start_date),
    ADD CONSTRAINT investment_commission_rate_check
        CHECK (commission_rate BETWEEN 0 AND 100),
    ADD CONSTRAINT investment_type_check
        CHECK (investment_type IN ('SECURITY', 'DEPOSIT'));

ALTER TABLE security
    ADD CONSTRAINT security_min_amount_check
        CHECK (min_transaction_amount > 0);

ALTER TABLE security_quote
    ADD CONSTRAINT security_quote_price_check
        CHECK (price > 0);

ALTER TABLE security_investment
    ADD CONSTRAINT security_investment_quantity_check
        CHECK (quantity > 0),
    ADD CONSTRAINT security_investment_purchase_price_check
        CHECK (purchase_price > 0),
    ADD CONSTRAINT security_investment_sale_price_check
        CHECK (sale_price IS NULL OR sale_price > 0);

ALTER TABLE deposit_investment
    ADD CONSTRAINT deposit_investment_interest_rate_check
        CHECK (interest_rate >= 0);
