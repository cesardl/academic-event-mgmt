-- What the public list of upcoming events shows. A conference without a date is not in that list:
-- "day" is free text, such as a day of the week.
ALTER TABLE scheduled_conference
    ADD COLUMN title       VARCHAR(120),
    ADD COLUMN description VARCHAR(500),
    ADD COLUMN event_date  DATE,
    ADD CONSTRAINT scheduled_conference_date_needs_title CHECK (event_date IS NULL OR title IS NOT NULL);
