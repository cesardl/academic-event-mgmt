-- file_name keeps the name the speaker chose; this is the name in the upload folder.
ALTER TABLE speaker ADD COLUMN stored_file_name VARCHAR(45);
