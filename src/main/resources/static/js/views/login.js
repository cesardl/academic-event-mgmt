import { onSubmit } from '../form.js';

/** Creates the login view for one kind of user. All texts are fixed, never user data. */
export function loginView({ title, logIn, panelRoute, registerRoute }) {
    return content => {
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
            await logIn(code, password);
            location.hash = panelRoute;
        });
    };
}
