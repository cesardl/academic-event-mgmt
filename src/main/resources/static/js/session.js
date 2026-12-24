import { logOut } from './api.js';

/** True when the user must log in: no session, or one of the other kind of user. */
export function needsLogin(error) {
    return error.status === 401 || error.status === 403;
}

export const SESSION = { NONE: 'none', OWN: 'own', OTHER: 'other' };

/** Tells whether the browser has a session of the kind that "load" reads, of the other kind, or none. */
export async function sessionFor(load) {
    try {
        await load();
        return SESSION.OWN;
    } catch (error) {
        return error.status === 403 ? SESSION.OTHER : SESSION.NONE;
    }
}

/** Replaces this entry in the history, so that "back" does not return here. */
export function goToLogin(loginRoute) {
    location.replace(`#${loginRoute}`);
}

/** Returns the signed-in user. Otherwise shows the login or an error, and returns null. */
export async function loadUser(content, load, loginRoute) {
    try {
        return await load();
    } catch (error) {
        if (needsLogin(error)) {
            goToLogin(loginRoute);
        } else {
            content.textContent = 'No se pudo cargar la página. Inténtelo nuevamente.';
        }
        return null;
    }
}

/** Adds a button that ends the session and then calls "onLoggedOut". */
export function addLogOut(content, onLoggedOut) {
    content.insertAdjacentHTML('beforeend', `
        <button id="log-out" type="button" class="btn btn-outline-secondary">Cerrar sesión</button>
        <p id="log-out-error" role="alert" class="text-danger mt-2"></p>`);
    content.querySelector('#log-out').addEventListener('click', async () => {
        try {
            await logOut();
        } catch {
            content.querySelector('#log-out-error').textContent =
                'No se pudo cerrar la sesión. Inténtelo nuevamente.';
            return;
        }
        onLoggedOut();
    });
}
