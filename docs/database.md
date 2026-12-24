# Database

PostgreSQL 18. The schema is managed by Flyway in `src/main/resources/db/migration`. The recovered MySQL schema stays as the reference in `db/eventos_fisi_schema.sql`; it starts with `DROP SCHEMA`, so never run it against data you want to keep.

Never edit a migration that has been applied. Add a new one.

## From MySQL to PostgreSQL

| MySQL | PostgreSQL |
|---|---|
| `tipo_asistente` (`Cod_Tipo_Asis`, `descripcion`) | `attendee_type` (`id`, `description`) |
| `ambiente` (`cod_ambiente`, `ubicacion`) | `room` (`id`, `location`) |
| `ponente` (`cod_ponente`, `DNI`, `nombres`, `apellido_pat`, `apellido_mat`, `cargo`, `filename`, …) | `speaker` (`code`, `national_id`, `first_names`, `paternal_surname`, `maternal_surname`, `job_title`, `file_name`, …) |
| `conferencia_programada` (`hora_inicio`, `hora_fin`, `dia`, `codigo_ponente`, `codigo_ambiente`) | `scheduled_conference` (`start_time`, `end_time`, `day`, `speaker_code`, `room_id`) |
| `asistente` (`id_asistente`, `cod_asistente`, `codtipoasistente`, …) | `attendee` (`id`, `code`, `attendee_type_id`, …) |
| `cuenta_pago` (`cod_cuenta`, `codigotipo`, `estado`) | `payment_account` (`code`, `type_code`, `status`) |

The three foreign keys and all unique columns are kept.

## Deliberate differences

| Change | Reason |
|---|---|
| `attendee.code` is an `INTEGER` | As text, 9 sorted after 10 and the 11th registration failed (R2) |
| `attendee.birth_date` is a `DATE` | It was free text; speakers already used a date |
| Unique index on `lower(speaker.code)` | MySQL ignored case, PostgreSQL does not. Lookups must also use `lower(code)` |
| `encoded_password` holds 255 characters | Room for hashes in place of plain text (S4) |
| `speaker.address` holds 60 characters | The form accepts 60 and the column held 45, so the insert failed |
| `sex` accepts only `M` or `F` | The only values either form can send |
| `attendee_type.id` is not generated, and `description` is required | Fixed reference data; existing rows refer to these numbers |
| `speaker.stored_file_name` added (V2) | `file_name` held a server path. It now holds the name the speaker chose, and the new column the generated name on the SFTP server |
| `title`, `description` and `event_date` added to `scheduled_conference` (V3) | The landing page needs them to show upcoming events. They are optional, but a date needs a title |
| `attendee.username` added (V4) | An optional name to log in with. It cannot be only digits, so it is never taken for a code |
| Demo attendee and speaker not loaded | Migrations also run on servers. `db/sample-data.sql` has fictitious data for development, loaded by hand (S6) |

Unchanged on purpose: `start_time`, `end_time` and `day` stay as text. No original data survives to show their format, so choosing a time type would be a guess.

## Adding conferences

The application only lists them, so rooms and conferences are added with SQL. The speaker must be registered, and its code written with the same upper and lower case. Write times with two digits, because they are sorted as text. Without `event_date`, the conference is not on the landing page.

```sql
INSERT INTO room (location) VALUES ('Auditorio') RETURNING id;
INSERT INTO scheduled_conference (room_id, speaker_code, title, description, event_date, start_time, end_time)
VALUES (1, 'the speaker code', 'The title', 'What it is about', '2027-03-15', '09:00', '10:00');
```

## Importing existing data

Not implemented, since no original database is known to exist. If one appears, work on copies and:

1. Load `room`, `speaker`, `attendee`, `scheduled_conference` and `payment_account`, in that order. Attendee types are already there.
2. Store each password as `{noop}` followed by the old value.
3. Review what cannot be converted: non-numeric attendee codes, invalid birth dates, conference rows whose speaker code differs in case.
4. Speakers registered around June 2018 may have a birth date one month late (see `33837f7` in the assessment).
5. Copy each speaker file to the SFTP server, into the folder `files`, under a new generated name. Set `stored_file_name` to that name, and `file_name` to the last part of the old path.
6. Move the identity sequences past the highest imported `id`.
7. Compare row counts per table, and the conference list from both databases.
