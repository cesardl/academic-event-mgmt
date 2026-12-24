const LONG_DATE = new Intl.DateTimeFormat('es-PE', {
    weekday: 'long', day: 'numeric', month: 'long', year: 'numeric',
    timeZone: 'UTC', // A date without a time is read as midnight UTC.
});

/** Turns "2006-11-20" into "lunes, 20 de noviembre de 2006". */
export function formatDate(date) {
    return LONG_DATE.format(new Date(date));
}
