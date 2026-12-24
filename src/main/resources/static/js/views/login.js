import { onSubmit } from '../form.js';
import { announceSessionChange, currentPanelRoute } from '../session.js';

/**
 * Creates the login view for one kind of user. Someone who is already signed in, as either kind, goes
 * to their own panel instead. All texts are fixed, never user data.
 */
export function loginView({ title, codeLabel, logIn, panelRoute, registerRoute }) {
    async function view(content) {
        const currentPanel = await currentPanelRoute().catch(() => null);
        if (!content.isConnected) {
            return; // The user went to another page in the meantime.
        }
        if (currentPanel) {
            location.replace(`#${currentPanel}`);
        } else {
            showForm(content);
        }
    }

    function showForm(content) {
        content.innerHTML = `
            <h1>${title}</h1>
            <form class="narrow">
                <div class="mb-3">
                    <label for="code" class="form-label">${codeLabel}</label>
                    <input id="code" name="code" class="form-control" required
                           autocomplete="username" autocapitalize="none">
                </div>
                <div class="mb-3">
                    <label for="password" class="form-label">Contraseña</label>
                    <input id="password" name="password" type="password" class="form-control" required
                           autocomplete="current-password">
                </div>
                <p role="alert" class="text-danger"></p>
                <button type="submit" class="btn btn-primary">Ingresar</button>
            </form>
            <p class="mt-3">¿Aún no tiene un código? <a href="#${registerRoute}">Regístrese</a></p>`;

        const messages = { 401: 'Los datos de ingreso no son correctos.' };
        onSubmit(content.querySelector('form'), messages, async ({ code, password }) => {
            try {
                await logIn(code, password);
            } catch (error) {
                if (error.status === 409) {
                    // This browser has a session that the page did not know about.
                    await view(content);
                    return;
                }
                throw error;
            }
            announceSessionChange();
            location.hash = panelRoute;
        });
    }

    return view;
}
