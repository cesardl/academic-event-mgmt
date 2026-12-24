-- Fictitious data for a local PostgreSQL database whose tables already exist. Never load it on a
-- server: every account has the password ejemplo123. {noop} marks it as plain text; the application
-- hashes it on the first login. Loading it twice fails on the first statement and adds nothing.

INSERT INTO speaker (code, national_id, first_names, paternal_surname, maternal_surname, email, province, city,
    country, address, phone, encoded_password, birth_date, sex, institution, job_title)
VALUES
    ('arojas01', '00000001', 'Ana', 'Rojas', 'Núñez', 'ana@example.com', 'Lima', 'Lima',
        'Perú', 'Av. Ejemplo 101', '000000001', '{noop}ejemplo123', '1975-03-14', 'F', 'UNMSM', 'Docente'),
    ('lsoto002', '00000002', 'Luis', 'Soto', NULL, 'luis@example.com', 'Arequipa', 'Arequipa',
        'Perú', 'Calle Ejemplo 202', NULL, '{noop}ejemplo123', '1980-11-02', 'M', 'Empresa Ejemplo', 'Arquitecto'),
    ('mdiaz003', '00000003', 'María José', 'Díaz', 'Peña', NULL, NULL, NULL,
        NULL, NULL, NULL, '{noop}ejemplo123', '1990-07-28', 'F', NULL, NULL);

-- One attendee of each type. The next one to register gets code 4.
INSERT INTO attendee (code, national_id, first_names, paternal_surname, maternal_surname, email, province, city,
    country, address, phone, encoded_password, birth_date, sex, institution, job_title, attendee_type_id)
VALUES
    (1, '00000011', 'Carla', 'Quispe', 'Ramos', 'carla@example.com', 'Lima', 'Lima',
        'Perú', 'Jr. Ejemplo 303', '000000011', '{noop}ejemplo123', '2004-05-09', 'F', 'UNMSM', NULL, 1),
    (2, '00000012', 'Jorge', 'Muñoz', 'León', 'jorge@example.com', 'Lima', 'Callao',
        'Perú', NULL, NULL, '{noop}ejemplo123', '1970-01-31', 'M', 'UNMSM', 'Profesor', 2),
    (3, '00000013', 'Pedro', 'Vega', NULL, NULL, NULL, NULL,
        NULL, NULL, NULL, '{noop}ejemplo123', '1995-12-24', 'M', NULL, NULL, 3);

WITH new_room AS (
    INSERT INTO room (location) VALUES ('Auditorio'), ('Aula 101'), ('Laboratorio 2') RETURNING id, location
)
INSERT INTO scheduled_conference (room_id, speaker_code, day, start_time, end_time)
SELECT new_room.id, planned.speaker_code, planned.day, planned.start_time, planned.end_time
FROM (VALUES
    (1, 'Auditorio', 'arojas01', 'Lunes', '09:00', '10:00'),
    (2, 'Aula 101', 'lsoto002', 'Lunes', '10:30', '12:00'),
    (3, 'Laboratorio 2', 'mdiaz003', 'Martes', '15:00', '17:00'),
    (4, 'Auditorio', 'arojas01', 'Miércoles', '18:00', '19:30')
) AS planned (position, location, speaker_code, day, start_time, end_time)
JOIN new_room USING (location)
ORDER BY planned.position;
