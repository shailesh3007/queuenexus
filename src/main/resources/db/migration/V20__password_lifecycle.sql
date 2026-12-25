ALTER TABLE staff_account
    ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN password_changed_at DATETIME(6) NULL,
    ADD CONSTRAINT chk_staff_must_change_password CHECK (must_change_password IN (0,1));

ALTER TABLE platform_admin_account
    ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN password_changed_at DATETIME(6) NULL,
    ADD CONSTRAINT chk_platform_must_change_password CHECK (must_change_password IN (0,1));
