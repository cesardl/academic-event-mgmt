-- A name to log in with, besides the code. Optional, because registration only gives a code. It must
-- contain something other than digits, so that it is never taken for a code.
ALTER TABLE attendee ADD COLUMN username VARCHAR(45)
    CONSTRAINT attendee_username_is_not_a_code CHECK (username ~ '[^0-9]');

CREATE UNIQUE INDEX attendee_username_ignoring_case ON attendee (lower(username));
