ALTER TABLE expense_recurrences
    DROP CONSTRAINT chk_recurrence_value;

ALTER TABLE expenses
    DROP CONSTRAINT chk_expense_value;

ALTER TABLE expense_recurrences
    ALTER COLUMN value TYPE VARCHAR(30)
    USING trim_scale(round(value, 2))::text,
    ALTER COLUMN interval_months TYPE INTEGER
    USING interval_months::integer,
    ADD COLUMN is_finished BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT chk_recurrence_value
        CHECK (
            CASE
                WHEN value ~ '^(0|[1-9][0-9]*)([.][0-9]{1,2})?$'
                THEN value::numeric > 0
                ELSE FALSE
            END
        ),
    ADD CONSTRAINT chk_recurrence_finished
        CHECK (NOT is_finished OR NOT is_active);

ALTER TABLE expenses
    ALTER COLUMN value TYPE VARCHAR(30)
    USING trim_scale(round(value, 2))::text,
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING';

UPDATE expenses
SET status = 'PAID'
WHERE pay_date IS NOT NULL;

ALTER TABLE expenses
    ADD CONSTRAINT chk_expense_value
        CHECK (
            CASE
                WHEN value ~ '^(0|[1-9][0-9]*)([.][0-9]{1,2})?$'
                THEN value::numeric > 0
                ELSE FALSE
            END
        ),
    ADD CONSTRAINT chk_expense_status
        CHECK (status IN ('PENDING', 'PAID', 'OVERDUE', 'CANCELLED')),
    ADD CONSTRAINT chk_expense_paid_date
        CHECK ((status = 'PAID') = (pay_date IS NOT NULL));
