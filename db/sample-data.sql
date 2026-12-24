-- Fictitious data for a local PostgreSQL database whose tables already exist. Never load it on a
-- server: these passwords are public. It can be loaded again: accounts that exist are left alone.
--
--   Speakers    arojas01, lsoto002, mdiaz003   password ejemplo123
--               asCaaaar                       password aaiaaaDz
--   Attendees   1, 2, 3                        password ejemplo123
--               ECordova                       password edgar
--               DMartinez                      password delia
--               LHanampa                       password luis
--
-- The hashes are the ones that the application writes. Attendees get the next free codes, so the first
-- three only have the codes 1 to 3 if nobody registered before.

INSERT INTO speaker (code, national_id, first_names, paternal_surname, maternal_surname, email, province, city,
    country, address, phone, birth_date, sex, institution, job_title, encoded_password)
VALUES
    ('arojas01', '00000001', 'Ana', 'Rojas', 'Núñez', 'ana@example.com', 'Lima', 'Lima',
        'Perú', 'Av. Ejemplo 101', '000000001', '1975-03-14', 'F', 'UNMSM', 'Docente',
        '{bcrypt}$2a$10$ijUYFjInQsaY0ZVF52ZtjOcolKL/NNWq4JArGojZZMbX62RL4R.q.'),
    ('lsoto002', '00000002', 'Luis', 'Soto', NULL, 'luis@example.com', 'Arequipa', 'Arequipa',
        'Perú', 'Calle Ejemplo 202', NULL, '1980-11-02', 'M', 'Empresa Ejemplo', 'Arquitecto',
        '{bcrypt}$2a$10$ijUYFjInQsaY0ZVF52ZtjOcolKL/NNWq4JArGojZZMbX62RL4R.q.'),
    ('mdiaz003', '00000003', 'María José', 'Díaz', 'Peña', NULL, NULL, NULL,
        NULL, NULL, NULL, '1990-07-28', 'F', NULL, NULL,
        '{bcrypt}$2a$10$ijUYFjInQsaY0ZVF52ZtjOcolKL/NNWq4JArGojZZMbX62RL4R.q.'),
    ('asCaaaar', '00000004', 'Carlos', 'Medina', NULL, 'carlos@example.com', 'Lima', 'Lima',
        'Perú', NULL, NULL, '1985-06-20', 'M', 'UNMSM', 'Investigador',
        '{bcrypt}$2a$10$QzR79o9lEWPjFqALPWQth.xsopfKhZciltEmz6DezmtT0lM6Yabfi')
ON CONFLICT DO NOTHING;

INSERT INTO attendee (code, username, national_id, first_names, paternal_surname, maternal_surname, email, province,
    city, country, address, phone, birth_date, sex, institution, job_title, attendee_type_id, encoded_password)
SELECT (SELECT coalesce(max(code), 0) FROM attendee) + row_number() OVER (ORDER BY sample.national_id),
    username, national_id, first_names, paternal_surname, maternal_surname, email, province,
    city, country, address, phone, birth_date::date, sex, institution, job_title, attendee_type_id, encoded_password
FROM (VALUES
    (NULL, '00000011', 'Carla', 'Quispe', 'Ramos', 'carla@example.com', 'Lima', 'Lima',
        'Perú', 'Jr. Ejemplo 303', '000000011', '2004-05-09', 'F', 'UNMSM', NULL, 1,
        '{bcrypt}$2a$10$ijUYFjInQsaY0ZVF52ZtjOcolKL/NNWq4JArGojZZMbX62RL4R.q.'),
    (NULL, '00000012', 'Jorge', 'Muñoz', 'León', 'jorge@example.com', 'Lima', 'Callao',
        'Perú', NULL, NULL, '1970-01-31', 'M', 'UNMSM', 'Profesor', 2,
        '{bcrypt}$2a$10$ijUYFjInQsaY0ZVF52ZtjOcolKL/NNWq4JArGojZZMbX62RL4R.q.'),
    (NULL, '00000013', 'Pedro', 'Vega', NULL, NULL, NULL, NULL,
        NULL, NULL, NULL, '1995-12-24', 'M', NULL, NULL, 3,
        '{bcrypt}$2a$10$ijUYFjInQsaY0ZVF52ZtjOcolKL/NNWq4JArGojZZMbX62RL4R.q.'),
    ('ECordova', '00000014', 'Edgar', 'Cordova', NULL, 'edgar@example.com', 'Lima', 'Lima',
        'Perú', NULL, NULL, '2003-02-11', 'M', 'UNMSM', NULL, 1,
        '{bcrypt}$2a$10$.C0AjURUpwDF6lSOYsmaPOzUPgVai/XZ6cCiHU7i5tIyrGKeyOBze'),
    ('DMartinez', '00000015', 'Delia', 'Martinez', NULL, 'delia@example.com', 'Lima', 'Lima',
        'Perú', NULL, NULL, '1978-09-05', 'F', 'UNMSM', 'Profesora', 2,
        '{bcrypt}$2a$10$onSJ1tOjpYRuke1tGVxjAuT96tFC65DjV5c6/XIBRcx8iYWgRIEQi'),
    ('LHanampa', '00000016', 'Luis', 'Hanampa', NULL, 'lhanampa@example.com', 'Lima', 'Lima',
        'Perú', NULL, NULL, '1992-04-17', 'M', NULL, NULL, 3,
        '{bcrypt}$2a$10$i0n37WT9bLCJjlAZR8BC0OSr6mO79rPfNLbsx.TYD4ElALOb655Se')
) AS sample (username, national_id, first_names, paternal_surname, maternal_surname, email, province,
    city, country, address, phone, birth_date, sex, institution, job_title, attendee_type_id, encoded_password)
WHERE NOT EXISTS (SELECT FROM attendee WHERE attendee.national_id = sample.national_id);

INSERT INTO room (location)
SELECT sample.location FROM (VALUES ('Auditorio'), ('Aula 101'), ('Laboratorio 2')) AS sample (location)
WHERE NOT EXISTS (SELECT FROM room WHERE room.location = sample.location);

-- Six upcoming events and a past one, counting from today. Loading this file again moves them to new
-- dates. The untitled rows that it also updates are the ones that its first version added.
MERGE INTO scheduled_conference AS existing
USING (
    SELECT planned.*, (SELECT min(id) FROM room WHERE room.location = planned.location) AS room_id
    FROM (VALUES
        ('arojas01', 'Auditorio', 7, '09:00', '10:00', 'Introducción a la inteligencia artificial',
            'Qué es, qué no es y cómo se usa hoy en la universidad. No requiere conocimientos previos.'),
        ('lsoto002', 'Aula 101', 7, '10:30', '12:00', 'Arquitectura de software para proyectos reales',
            'Decisiones sencillas que ahorran meses de trabajo, con ejemplos de sistemas en producción.'),
        ('mdiaz003', 'Laboratorio 2', 10, '15:00', '17:00', 'Taller de seguridad web',
            'Encuentre y corrija las fallas más comunes en una aplicación de práctica. Traiga su laptop.'),
        ('arojas01', 'Auditorio', 14, '18:00', '19:30', 'Ética y uso responsable de los datos',
            'Una conversación abierta sobre privacidad, sesgos y las obligaciones de quien programa.'),
        ('lsoto002', 'Auditorio', 21, '16:00', '17:30', 'Computación en la nube desde cero',
            'Publique su primera aplicación paso a paso y aprenda a estimar cuánto cuesta mantenerla.'),
        ('mdiaz003', 'Aula 101', 30, '11:00', '12:30', 'Accesibilidad en aplicaciones web',
            'Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt.'),
        ('lsoto002', 'Laboratorio 2', -7, '08:00', '09:00', 'Bienvenida al ciclo de conferencias',
            'Presentación de los ponentes y del programa.')
    ) AS planned (speaker_code, location, days_from_today, start_time, end_time, title, description)
) AS sample
ON existing.speaker_code = sample.speaker_code
    AND (existing.title = sample.title
        OR (existing.title IS NULL AND existing.room_id = sample.room_id
            AND existing.start_time = sample.start_time))
WHEN MATCHED THEN UPDATE SET title = sample.title, description = sample.description, day = NULL,
    event_date = current_date + sample.days_from_today
WHEN NOT MATCHED THEN
    INSERT (speaker_code, room_id, event_date, start_time, end_time, title, description)
    VALUES (sample.speaker_code, sample.room_id, current_date + sample.days_from_today, sample.start_time,
        sample.end_time, sample.title, sample.description);
