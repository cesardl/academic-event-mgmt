/** An answer other than success. "errors" holds one message per invalid field, if any. */
export class ApiError extends Error {
    constructor(status, problem) {
        super(problem.detail ?? `HTTP ${status}`);
        this.status = status;
        this.errors = problem.errors ?? {};
    }
}

/** Returns true when the application and its database respond. */
export async function isServiceUp() {
    try {
        const response = await fetch('/actuator/health');
        return response.ok;
    } catch {
        return false;
    }
}

/** Returns "SPEAKER", "ATTENDEE", or null when nobody is signed in. */
export async function currentRole() {
    const response = await request('/api/session');
    return (await response.json()).role;
}

/** Returns the new speaker's code and password. */
export async function registerSpeaker(registration) {
    const response = await send('POST', '/api/speakers', JSON.stringify(registration), 'application/json');
    return response.json();
}

export function logInSpeaker(code, password) {
    return send('POST', '/api/speakers/login', new URLSearchParams({ username: code, password }));
}

export async function currentSpeaker() {
    const response = await request('/api/speakers/me');
    return response.json();
}

/** Returns the kinds of attendee, as { id, description }. */
export async function attendeeTypes() {
    const response = await request('/api/attendees/types');
    return response.json();
}

/** Returns the new attendee's code. */
export async function registerAttendee(registration) {
    const response = await send('POST', '/api/attendees', JSON.stringify(registration), 'application/json');
    return response.json();
}

export function logInAttendee(code, password) {
    return send('POST', '/api/attendees/login', new URLSearchParams({ username: code, password }));
}

export async function currentAttendee() {
    const response = await request('/api/attendees/me');
    return response.json();
}

export async function scheduledConferences() {
    const response = await request('/api/conferences');
    return response.json();
}

export function logOut() {
    return send('POST', '/api/logout');
}

/** Returns the content of the speaker's current file. */
export async function downloadSpeakerFile() {
    const response = await request('/api/speakers/me/file');
    return response.blob();
}

/** Replaces the speaker's previous file. */
export function uploadSpeakerFile(file) {
    const body = new FormData();
    body.append('file', file);
    return send('PUT', '/api/speakers/me/file', body);
}

async function send(method, path, body, contentType) {
    if (!csrfToken()) {
        // Logging out deletes the token, and any page brings a new one.
        await fetch('/');
    }
    const headers = { 'X-XSRF-TOKEN': csrfToken() };
    if (contentType) {
        headers['Content-Type'] = contentType;
    }
    return request(path, { method, headers, body });
}

async function request(path, options) {
    const response = await fetch(path, options);
    if (!response.ok) {
        // Some errors have no body, or one that is not JSON.
        throw new ApiError(response.status, await response.json().catch(() => ({})));
    }
    return response;
}

function csrfToken() {
    const cookie = document.cookie.split('; ').find(entry => entry.startsWith('XSRF-TOKEN='));
    return cookie ? cookie.slice('XSRF-TOKEN='.length) : '';
}
