import { registerSpeaker } from '../../api.js';
import { onSubmit } from '../../form.js';

// Limits and required fields repeat SpeakerRegistration.java, which has the final word.
const FIELDS = [
    { name: 'nationalId', label: 'DNI', attributes: 'required maxlength="8"' },
    { name: 'firstNames', label: 'Nombres', attributes: 'required maxlength="45" autocomplete="given-name"' },
    { name: 'paternalSurname', label: 'Apellido paterno', attributes: 'required maxlength="45" autocomplete="family-name"' },
    { name: 'maternalSurname', label: 'Apellido materno', attributes: 'maxlength="45"' },
    { name: 'birthDate', label: 'Fecha de nacimiento', attributes: 'required type="date" autocomplete="bday"' },
    { name: 'sex', label: 'Sexo', options: [['M', 'Masculino'], ['F', 'Femenino']] },
    { name: 'email', label: 'Correo electrónico', attributes: 'type="email" maxlength="45" autocomplete="email"' },
    { name: 'phone', label: 'Teléfono', attributes: 'type="tel" maxlength="45" autocomplete="tel"' },
    { name: 'address', label: 'Dirección', attributes: 'maxlength="60" autocomplete="street-address"' },
    { name: 'city', label: 'Ciudad', options: ['Lima', 'Callao'] },
    { name: 'province', label: 'Provincia', options: ['Lima', 'Callao'] },
    { name: 'country', label: 'País', options: ['Peru', 'Chile', 'Colombia'] },
    { name: 'institution', label: 'Institución', options: ['UNMSM', 'UNI', 'Villareal', 'San Martin', 'Cibertec', 'UTP'] },
    { name: 'jobTitle', label: 'Cargo', attributes: 'maxlength="45" autocomplete="organization-title"' },
];

export function registerSpeakerView(content) {
    content.innerHTML = `
        <h1>Registro de ponentes</h1>
        <form>
            <div class="row g-3">${FIELDS.map(fieldHtml).join('')}</div>
            <p role="alert" class="text-danger mt-3"></p>
            <button type="submit" class="btn btn-primary">Registrar</button>
        </form>`;

    const messages = {
        400: 'Revise los datos ingresados.',
        409: 'Ya existe un ponente con ese DNI.',
    };
    onSubmit(content.querySelector('form'), messages, async registration => {
        const credentials = await registerSpeaker(registration);
        showCredentials(content, registration, credentials);
    });
}

function fieldHtml({ name, label, attributes, options }) {
    const control = options
        ? `<select id="${name}" name="${name}" class="form-select" aria-describedby="${name}-error">
               ${options.map(optionHtml).join('')}
           </select>`
        : `<input id="${name}" name="${name}" class="form-control" aria-describedby="${name}-error" ${attributes}>`;
    return `
        <div class="col-md-6">
            <label for="${name}" class="form-label">${label}</label>
            ${control}
            <div id="${name}-error" class="invalid-feedback" data-field="${name}"></div>
        </div>`;
}

function optionHtml(option) {
    const [value, text] = Array.isArray(option) ? option : [option, option];
    return `<option value="${value}">${text}</option>`;
}

function showCredentials(content, { firstNames, paternalSurname }, { code, password }) {
    content.innerHTML = `
        <h1 tabindex="-1">Registro completado</h1>
        <p id="speaker"></p>
        <dl>
            <dt>Su código es</dt><dd><code id="code" class="fs-4"></code></dd>
            <dt>Su contraseña es</dt><dd><code id="password" class="fs-4"></code></dd>
        </dl>
        <p class="alert alert-warning">Guarde estos datos para su próximo ingreso. No se volverán a mostrar.</p>
        <a class="btn btn-primary" href="#/ponentes/ingreso">Ingresar</a>`;
    content.querySelector('#speaker').textContent = `${firstNames} ${paternalSurname}`;
    content.querySelector('#code').textContent = code;
    content.querySelector('#password').textContent = password;
    content.querySelector('h1').focus();
}
