import { currentSpeaker, logOut } from '../../api.js';

const LOGIN = '#/ponentes/ingreso';

export async function speakerPanelView(content) {
    let speaker;
    try {
        speaker = await currentSpeaker();
    } catch (error) {
        if (error.status === 401) {
            // Replaces this entry, so that "back" does not return here.
            location.replace(LOGIN);
        } else {
            content.textContent = 'No se pudo cargar la página. Inténtelo nuevamente.';
        }
        return;
    }

    content.innerHTML = `
        <h1>Bienvenido, ponente</h1>
        <p id="speaker" class="lead"></p>
        <p role="alert" class="text-danger"></p>
        <button type="button" class="btn btn-outline-secondary">Cerrar sesión</button>`;
    content.querySelector('#speaker').textContent =
        `${speaker.code}: ${speaker.firstNames} ${speaker.paternalSurname ?? ''}`;

    content.querySelector('button').addEventListener('click', async () => {
        try {
            await logOut();
            location.replace(LOGIN);
        } catch {
            content.querySelector('[role=alert]').textContent = 'No se pudo cerrar la sesión. Inténtelo nuevamente.';
        }
    });
}
