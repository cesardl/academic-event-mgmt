import { currentAttendee } from '../../api.js';
import { addLogOut, loadUser } from '../../session.js';

const LOGIN = '/asistentes/ingreso';

export async function attendeePanelView(content) {
    const attendee = await loadUser(content, currentAttendee, LOGIN);
    if (!attendee) {
        return;
    }

    content.innerHTML = `
        <h1>Bienvenido(a)</h1>
        <p id="attendee" class="lead"></p>`;
    content.querySelector('#attendee').textContent =
        `${attendee.firstNames ?? ''} ${attendee.paternalSurname ?? ''}`;
    addLogOut(content, LOGIN);
}
