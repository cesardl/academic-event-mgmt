import { isServiceUp } from '../api.js';

export async function homeView(content) {
    content.innerHTML = `
        <h1>Eventos FISI</h1>
        <p class="lead">Gestión de eventos académicos.</p>
        <p data-for="NONE">
            <a class="btn btn-primary" href="#/asistentes/ingreso">Ingresar como asistente</a>
            <a class="btn btn-outline-primary" href="#/ponentes/ingreso">Ingresar como ponente</a>
        </p>
        <p role="status">Comprobando el servicio…</p>`;

    const status = content.querySelector('[role=status]');
    const up = await isServiceUp();
    status.textContent = up ? 'Servicio disponible' : 'Servicio no disponible';
    status.className = up ? 'text-success' : 'text-danger';
}
