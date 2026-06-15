CREATE TABLE wallet (
                        wallet_id SERIAL PRIMARY KEY,
                        user_email VARCHAR(255) NOT NULL UNIQUE,
                        balance NUMERIC(12,2) NOT NULL DEFAULT 0.00,
);
