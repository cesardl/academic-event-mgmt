import { onSubmit } from '../form.js';
import { SESSION, addLogOut, sessionFor } from '../session.js';

/**
 * Creates the login view for one kind of user. "currentUser" loads the signed-in user of that kind.
 * All texts are fixed, never user data.
 */
export function loginView({ title, logIn, currentUser, panelRoute, registerRoute }) {
    async function view(content) {
        const session = await sessionFor(currentUser);
        if (!content.isConnected) {
            return; // The user went to another page in the meantime.
        }
        if (session === SESSION.OWN) {
            location.replace(`#${panelRoute}`);
        } else if (session === SESSION.OTHER) {
            showActiveSession(content);
        } else {
            showForm(content);
        }
    }

    function showActiveSession(content) {
        content.innerHTML = `
            <h1>${title}</h1>
            <p class="alert alert-warning">Ya hay una sesión iniciada en este navegador. Ciérrela para ingresar aquí.</p>`;
        addLogOut(content, async () => {
            await view(content);
            content.querySelector('#code')?.focus();
        });
    }

    function showForm(content) {
        content.innerHTML = `
            <h1>${title}</h1>
            <form class="narrow">
                <div class="mb-3">
                    <label for="code" class="form-label">Código</label>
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

        const messages = { 401: 'El código o la contraseña no son correctos.' };
        onSubmit(content.querySelector('form'), messages, async ({ code, password }) => {
            try {
                await logIn(code, password);
            } catch (error) {
                if (error.status === 409) {
                    // Someone logged in from another tab after this form was shown.
                    showActiveSession(content);
                    content.querySelector('#log-out').focus();
                    return;
                }
                throw error;
            }
            location.hash = panelRoute;
        });
    }

    return view;
}
