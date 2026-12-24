import { currentAttendee, currentRole, currentSpeaker, logOut } from './api.js';

/** What depends on the kind of user. The keys are the roles that the server uses. */
const AREAS = {
    SPEAKER: { title: 'Ponente', panelRoute: '/ponentes/panel', loadUser: currentSpeaker },
    ATTENDEE: { title: 'Asistente', panelRoute: '/asistentes/panel', loadUser: currentAttendee },
};

// All tabs share the session, so a change in one of them concerns the rest.
const otherTabs = new BroadcastChannel('session');

let lastCheck = 0;

/** Keeps the page in line with the session. "refreshView" shows the current view again. */
export function startSession(refreshView) {
    const error = document.getElementById('session-error');
    document.getElementById('log-out').addEventListener('click', async () => {
        error.textContent = '';
        try {
            await logOut();
        } catch {
            error.textContent = 'No se pudo cerrar la sesión. Inténtelo nuevamente.';
            return;
        }
        announceSessionChange();
        location.replace('#/');
        void showSession();
        document.getElementById('view').focus();
    });

    otherTabs.addEventListener('message', () => {
        void showSession();
        // Registration does not depend on the session, and it may be showing a password for the only time.
        if (!location.hash.endsWith('/registro')) {
            refreshView();
        }
    });
    window.addEventListener('hashchange', showSession);
    void showSession();
}

/** Call it after logging in or out. */
export function announceSessionChange() {
    otherTabs.postMessage('changed');
}

/**
 * Shows who is signed in, and only the elements whose "data-for" matches; see app.css. It handles its
 * own errors, so callers need not wait for it.
 */
async function showSession() {
    const check = ++lastCheck;
    let role;
    let user;
    try {
        role = await currentRole();
        user = role && await AREAS[role].loadUser();
    } catch {
        return; // The view reports its own errors.
    }
    if (check === lastCheck) {
        document.body.dataset.session = role ?? 'NONE';
        document.getElementById('user').textContent =
            user ? `${AREAS[role].title}: ${user.firstNames ?? ''} ${user.paternalSurname ?? ''}` : '';
    }
}

/** Returns the route for the signed-in user, or null when nobody is. */
export async function currentPanelRoute() {
    return AREAS[await currentRole()]?.panelRoute ?? null;
}

/** True when the user must log in: no session, or one of the other kind of user. */
export function needsLogin(error) {
    return error.status === 401 || error.status === 403;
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
