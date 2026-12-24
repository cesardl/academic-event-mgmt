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

/** Returns the new speaker's code and password. */
export async function registerSpeaker(registration) {
    const response = await post('/api/speakers', JSON.stringify(registration), 'application/json');
    return response.json();
}

export function logInSpeaker(code, password) {
    return post('/api/speakers/login', new URLSearchParams({ username: code, password }));
}

export async function currentSpeaker() {
    const response = await request('/api/speakers/me');
    return response.json();
}

export function logOut() {
    return post('/api/logout');
}

function post(path, body, contentType) {
    const headers = { 'X-XSRF-TOKEN': csrfToken() };
    if (contentType) {
        headers['Content-Type'] = contentType;
    }
    return request(path, { method: 'POST', headers, body });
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
