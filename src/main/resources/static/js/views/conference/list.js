import { scheduledConferences } from '../../api.js';

const COLUMNS = [
    ['Lugar', 'location'],
    ['Expositor', 'speaker'],
    ['Día', 'day'],
    ['Hora de inicio', 'startTime'],
    ['Hora de fin', 'endTime'],
];

/** Fills an element with the conference list, or with the reason why there is none. */
export async function showConferences(element) {
    let conferences;
    try {
        conferences = await scheduledConferences();
    } catch {
        element.textContent = 'No se pudieron cargar las conferencias. Inténtelo nuevamente.';
        return;
    }
    if (conferences.length === 0) {
        element.textContent = 'Aún no hay conferencias programadas.';
        return;
    }

    element.innerHTML = `
        <div class="table-responsive">
            <table class="table">
                <thead><tr>${COLUMNS.map(([title]) => `<th scope="col">${title}</th>`).join('')}</tr></thead>
                <tbody></tbody>
            </table>
        </div>`;
    const body = element.querySelector('tbody');
    for (const conference of conferences) {
        const row = body.insertRow();
        for (const [, property] of COLUMNS) {
            row.insertCell().textContent = conference[property] ?? '';
        }
    }
}
