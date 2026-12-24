import { logInSpeaker } from '../../api.js';
import { onSubmit } from '../../form.js';

export function speakerLoginView(content) {
    content.innerHTML = `
        <h1>Ingreso de ponentes</h1>
        <form class="narrow">
            <div class="mb-3">
                <label for="code" class="form-label">Código</label>
                <input id="code" name="code" class="form-control" required autocomplete="username" autocapitalize="none">
            </div>
            <div class="mb-3">
                <label for="password" class="form-label">Contraseña</label>
                <input id="password" name="password" type="password" class="form-control" required
                       autocomplete="current-password">
            </div>
            <p role="alert" class="text-danger"></p>
            <button type="submit" class="btn btn-primary">Ingresar</button>
        </form>
        <p class="mt-3">¿Aún no tiene un código? <a href="#/ponentes/registro">Regístrese</a></p>`;

    const messages = { 401: 'El código o la contraseña no son correctos.' };
    onSubmit(content.querySelector('form'), messages, async ({ code, password }) => {
        await logInSpeaker(code, password);
        location.hash = '#/ponentes/panel';
    });
}
