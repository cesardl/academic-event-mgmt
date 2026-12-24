import { currentAttendee } from '../../api.js';
import { addLogOut, goToLogin, loadUser } from '../../session.js';
import { showConferences } from '../conference/list.js';

const LOGIN = '/asistentes/ingreso';

export async function attendeePanelView(content) {
    const attendee = await loadUser(content, currentAttendee, LOGIN);
    if (!attendee) {
        return;
    }

    content.innerHTML = `
        <h1>Bienvenido(a)</h1>
        <p id="attendee" class="lead"></p>
        <h2 class="h4">Eventos disponibles para la presente temporada</h2>
        <div id="conferences" class="mb-4">Cargando…</div>`;
    content.querySelector('#attendee').textContent =
        `${attendee.firstNames ?? ''} ${attendee.paternalSurname ?? ''}`;
    addLogOut(content, () => goToLogin(LOGIN));
    await showConferences(content.querySelector('#conferences'));
}
