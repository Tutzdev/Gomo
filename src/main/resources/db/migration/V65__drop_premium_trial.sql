ALTER TABLE app_users
    DROP CONSTRAINT ck_app_users_trial_period,
    DROP CONSTRAINT ck_app_users_billing_cycle,
    DROP COLUMN premium_trial_started_at,
    DROP COLUMN premium_trial_ends_at,
    DROP COLUMN preferred_billing_cycle;
