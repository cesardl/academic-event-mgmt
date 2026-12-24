import { showUpcomingEvents } from './conference/cards.js';

export async function homeView(content) {
    content.innerHTML = `
        <h1>Eventos FISI</h1>
        <p class="lead">Gestión de eventos académicos.</p>
        <p class="d-flex flex-wrap gap-2" data-for="NONE">
            <a class="btn btn-primary" href="#/asistentes/ingreso">Ingresar como asistente</a>
            <a class="btn btn-outline-primary" href="#/ponentes/ingreso">Ingresar como ponente</a>
        </p>
        <h2 class="h4 mt-4">Próximos eventos</h2>
        <div id="events">Cargando…</div>`;
    await showUpcomingEvents(content.querySelector('#events'));
}
