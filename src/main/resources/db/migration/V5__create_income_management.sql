ALTER TABLE user_profiles
    ADD COLUMN occupation VARCHAR(250),
    ADD COLUMN gender VARCHAR(50),
    ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'BRL',
    ADD CONSTRAINT chk_user_profile_currency
        CHECK (currency ~ '^[A-Z]{3}$');

CREATE TABLE income_sources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NULL,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(20) NOT NULL,
    variable BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT LOCALTIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT LOCALTIMESTAMP,

    CONSTRAINT fk_income_source_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE SET NULL,
    CONSTRAINT chk_income_source_type
        CHECK (type IN ('SALARY', 'BENEFIT', 'RENT', 'FREELANCE', 'INVESTMENT', 'OTHER'))
);

CREATE INDEX idx_income_sources_user_active
    ON income_sources(user_id, active);

CREATE TABLE income_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    income_source_id UUID NOT NULL,
    reference_month DATE NOT NULL,
    value VARCHAR(30) NOT NULL,
    received BOOLEAN NOT NULL DEFAULT FALSE,
    received_at DATE NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT LOCALTIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT LOCALTIMESTAMP,

    CONSTRAINT fk_income_record_source
        FOREIGN KEY (income_source_id)
        REFERENCES income_sources(id)
        ON DELETE CASCADE,
    CONSTRAINT uq_income_record_source_month
        UNIQUE (income_source_id, reference_month),
    CONSTRAINT chk_income_record_month_start
        CHECK (EXTRACT(DAY FROM reference_month) = 1),
    CONSTRAINT chk_income_record_value
        CHECK (value ~ '^(0|[1-9][0-9]*)[.][0-9]{2}$'),
    CONSTRAINT chk_income_record_receipt_state
        CHECK (
            (received = TRUE AND received_at IS NOT NULL)
            OR (received = FALSE AND received_at IS NULL)
        )
);

CREATE INDEX idx_income_records_reference_month
    ON income_records(reference_month);
