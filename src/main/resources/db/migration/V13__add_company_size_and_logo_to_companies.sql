ALTER TABLE companies
    ADD COLUMN company_size VARCHAR(60) NULL AFTER industry,
    ADD COLUMN logo_url VARCHAR(255) NULL AFTER description;