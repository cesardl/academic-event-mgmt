import { attendeeTypes, registerAttendee } from '../../api.js';
import { fieldsHtml, onSubmit } from '../../form.js';

// Limits and required fields repeat AttendeeRegistration.java, which has the final word.
const FIELDS = [
    { name: 'nationalId', label: 'DNI', attributes: 'required maxlength="45"' },
    { name: 'firstNames', label: 'Nombres', attributes: 'required maxlength="45" autocomplete="given-name"' },
    { name: 'paternalSurname', label: 'Apellido paterno', attributes: 'required maxlength="45" autocomplete="family-name"' },
    { name: 'maternalSurname', label: 'Apellido materno', attributes: 'maxlength="45"' },
    { name: 'password', label: 'Contraseña (de 8 a 20 caracteres)', attributes: 'required type="password" minlength="8" maxlength="20" autocomplete="new-password"' },
    { name: 'birthDate', label: 'Fecha de nacimiento', attributes: 'required type="date" min="1930-01-01" autocomplete="bday"' },
    { name: 'sex', label: 'Sexo', options: [['M', 'Masculino'], ['F', 'Femenino']] },
    { name: 'attendeeTypeId', label: 'Procedencia', options: [] },
    { name: 'email', label: 'Correo electrónico', attributes: 'type="email" maxlength="45" autocomplete="email"' },
    { name: 'phone', label: 'Teléfono', attributes: 'type="tel" maxlength="45" autocomplete="tel"' },
    { name: 'address', label: 'Dirección', attributes: 'maxlength="45" autocomplete="street-address"' },
    { name: 'city', label: 'Ciudad', attributes: 'maxlength="45"' },
    { name: 'province', label: 'Provincia', attributes: 'maxlength="45"' },
    { name: 'country', label: 'País', attributes: 'maxlength="45" autocomplete="country-name"' },
    { name: 'institution', label: 'Institución', attributes: 'maxlength="45" autocomplete="organization"' },
    { name: 'jobTitle', label: 'Cargo', attributes: 'maxlength="45" autocomplete="organization-title"' },
];

export async function registerAttendeeView(content) {
    let types;
    try {
        types = await attendeeTypes();
    } catch {
        content.textContent = 'No se pudo cargar la página. Inténtelo nuevamente.';
        return;
    }

    content.innerHTML = `
        <h1>Registro de asistentes</h1>
        <form>
            ${fieldsHtml(FIELDS)}
            <p role="alert" class="text-danger mt-3"></p>
            <button type="submit" class="btn btn-primary">Registrar</button>
        </form>`;
    const form = content.querySelector('form');
    for (const { id, description } of types) {
        form.elements.attendeeTypeId.add(new Option(description, id));
    }

    const messages = {
        400: 'Revise los datos ingresados.',
        409: 'Ya existe un asistente con ese DNI.',
    };
    onSubmit(form, messages, async registration => {
        const { code } = await registerAttendee(registration);
        showCode(content, code);
    });
}

function showCode(content, code) {
    content.innerHTML = `
        <h1 tabindex="-1">Registro completado</h1>
        <p>Su código de usuario es <code id="code" class="fs-4"></code></p>
        <p class="alert alert-warning">Guárdelo: lo necesitará, junto con su contraseña, para ingresar.</p>
        <a class="btn btn-primary" href="#/asistentes/ingreso">Ingresar</a>`;
    content.querySelector('#code').textContent = code;
    content.querySelector('h1').focus();
}
