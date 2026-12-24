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
