import { ApiError } from './api.js';

/**
 * Runs an action when the form is submitted, once at a time. The action receives the values:
 * text is trimmed, except passwords, and null when empty. Server messages are shown next to their field,
 * and the rest in the form's element with role "alert". "messages" sets that text by HTTP status.
 */
export function onSubmit(form, messages, action) {
    const button = form.querySelector('[type=submit]');
    const alert = form.querySelector('[role=alert]');

    form.addEventListener('submit', async event => {
        event.preventDefault();
        button.disabled = true;
        alert.textContent = '';
        showFieldErrors(form, {});
        try {
            await action(valuesOf(form));
        } catch (error) {
            if (!(error instanceof ApiError)) {
                console.error(error);
            }
            showFieldErrors(form, error.errors ?? {});
            alert.textContent = messages[error.status] ?? 'No se pudo completar la operación. Inténtelo nuevamente.';
        } finally {
            button.disabled = false;
        }
    });
}

function valuesOf(form) {
    const values = {};
    for (const [name, value] of new FormData(form)) {
        const isPlainText = typeof value === 'string' && form.elements[name].type !== 'password';
        values[name] = (isPlainText ? value.trim() : value) || null;
    }
    return values;
}

function showFieldErrors(form, errors) {
    for (const feedback of form.querySelectorAll('.invalid-feedback')) {
        const field = form.elements[feedback.dataset.field];
        const message = errors[feedback.dataset.field] ?? '';
        feedback.textContent = message;
        field.classList.toggle('is-invalid', message !== '');
        field.setAttribute('aria-invalid', String(message !== ''));
    }
}
