ALTER TABLE reports
    ADD COLUMN title VARCHAR(160) NULL,
    ADD COLUMN location VARCHAR(300) NULL;

UPDATE reports
SET title = COALESCE(NULLIF(LEFT(description, 160), ''), CONCAT('Report ', report_id)),
    location = CASE
        WHEN location_lat IS NOT NULL AND location_lng IS NOT NULL
            THEN CONCAT('Latitude ', location_lat, ', Longitude ', location_lng)
        ELSE 'Unknown location'
    END
WHERE title IS NULL OR location IS NULL;

ALTER TABLE reports
    MODIFY COLUMN title VARCHAR(160) NOT NULL,
    MODIFY COLUMN location VARCHAR(300) NOT NULL;

ALTER TABLE assets
    ADD COLUMN zone VARCHAR(100) NULL,
    ADD COLUMN location VARCHAR(300) NULL;
