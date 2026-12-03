
-- ==========================================
-- EXPENSE RECURRENCES
-- ==========================================

CREATE TABLE expense_recurrences (
    expense_recurrences_id UUID PRIMARY KEY,

    user_id UUID NULL,

    name VARCHAR(250) NOT NULL,
    description VARCHAR(500),

    value NUMERIC NOT NULL,

    start_date DATE NOT NULL,

    recurrence_type VARCHAR(20) NOT NULL,

    interval_months SMALLINT NOT NULL DEFAULT 1,

    end_date DATE NULL,

    occurrence_limit INTEGER NULL,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    last_generated_due_date DATE NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_expense_recurrence_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE SET NULL,

    CONSTRAINT chk_recurrence_type
        CHECK (
            recurrence_type IN (
                'UNTIL_DATE',
                'OCCURRENCES',
                'INFINITE'
            )
        ),

    CONSTRAINT chk_interval_months
        CHECK (interval_months > 0),

    CONSTRAINT chk_recurrence_end
        CHECK (
            (
                recurrence_type = 'UNTIL_DATE'
                AND end_date IS NOT NULL
                AND occurrence_limit IS NULL
                AND end_date >= start_date
            )
            OR
            (
                recurrence_type = 'OCCURRENCES'
                AND occurrence_limit IS NOT NULL
                AND occurrence_limit > 0
                AND end_date IS NULL
            )
            OR
            (
                recurrence_type = 'INFINITE'
                AND end_date IS NULL
                AND occurrence_limit IS NULL
            )
        ),

    CONSTRAINT chk_recurrence_value
        CHECK (value > 0)
);

CREATE INDEX idx_expense_recurrences_user
    ON expense_recurrences(user_id);

CREATE INDEX idx_expense_recurrences_active
    ON expense_recurrences(user_id, is_active);


-- ==========================================
-- EXPENSES
-- ==========================================

CREATE TABLE expenses (
    expenses_id UUID PRIMARY KEY,

    user_id UUID NULL,

    recurrence_id UUID NULL,

    recurrence_occurrence INTEGER NULL,

    description VARCHAR(250) NOT NULL,
    name VARCHAR(250) NOT NULL,

    value NUMERIC NOT NULL,

    due_date DATE NOT NULL,
    pay_date DATE NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_expense_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE SET NULL,

    CONSTRAINT fk_expense_recurrence
        FOREIGN KEY (recurrence_id)
        REFERENCES expense_recurrences(expense_recurrences_id)
        ON DELETE SET NULL,

    CONSTRAINT chk_expense_value
        CHECK (value > 0),

    CONSTRAINT chk_recurrence_occurrence
        CHECK (
            recurrence_occurrence IS NULL
            OR recurrence_occurrence > 0
        )
);

CREATE INDEX idx_expenses_user
    ON expenses(user_id);

CREATE INDEX idx_expenses_due_date
    ON expenses(due_date);

CREATE INDEX idx_expenses_recurrence
    ON expenses(recurrence_id);

CREATE INDEX idx_expenses_user_due_date
    ON expenses(user_id, due_date);

CREATE UNIQUE INDEX idx_expenses_recurrence_occurrence
    ON expenses(recurrence_id, recurrence_occurrence)
    WHERE recurrence_id IS NOT NULL;
