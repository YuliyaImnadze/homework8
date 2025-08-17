INSERT INTO limit_account (client_id, daily_limit, remaining_limit, last_reset_limit_date)
SELECT id, 10000.00, 10000.00, CURRENT_DATE
FROM generate_series(1, 100) AS s(id)
ON CONFLICT (client_id) DO NOTHING;