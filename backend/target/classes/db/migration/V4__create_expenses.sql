-- V4__create_expenses.sql
CREATE TABLE payments (
    id UUID PRIMARY KEY,
    moment_id UUID NOT NULL REFERENCES moments(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    amount NUMERIC(15,2) NOT NULL
);

CREATE TABLE expenses (
    id UUID PRIMARY KEY,
    moment_id UUID NOT NULL REFERENCES moments(id) ON DELETE CASCADE,
    split_mode VARCHAR(50) NOT NULL DEFAULT 'EQUAL',
    total_amount NUMERIC(15,2) NOT NULL
);

CREATE TABLE expense_shares (
    id UUID PRIMARY KEY,
    expense_id UUID NOT NULL REFERENCES expenses(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    amount NUMERIC(15,2) NOT NULL,
    is_custom BOOLEAN NOT NULL DEFAULT FALSE
);
