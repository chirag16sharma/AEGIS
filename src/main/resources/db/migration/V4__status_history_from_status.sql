ALTER TABLE status_history
    ADD COLUMN from_status VARCHAR(30) NULL AFTER report_id;
