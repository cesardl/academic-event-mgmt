import { ApiError, currentSpeaker, uploadSpeakerFile } from '../../api.js';
import { onSubmit } from '../../form.js';
import { addLogOut, goToLogin, loadUser, needsLogin } from '../../session.js';

const LOGIN = '/ponentes/ingreso';

// SpeakerFileService.java has the final word on both.
const FILE_TYPES = '.pdf,.ppt,.pptx,.doc,.docx';
const MAX_FILE_BYTES = 512 * 1024;

export async function speakerPanelView(content) {
    const speaker = await loadUser(content, currentSpeaker, LOGIN);
    if (!speaker) {
        return;
    }

    content.innerHTML = `
        <h1>Bienvenido, ponente</h1>
        <p id="speaker" class="lead"></p>
        <h2 class="h4">Resumen de su ponencia</h2>
        <p id="current-file" role="status"></p>
        <form class="narrow mb-4">
            <label for="file" class="form-label">Archivo</label>
            <input id="file" name="file" type="file" class="form-control" required
                   accept="${FILE_TYPES}" aria-describedby="file-help">
            <div id="file-help" class="form-text">
                PDF, PowerPoint o Word, de hasta 512 KB. Reemplaza al archivo anterior.
            </div>
            <p role="alert" class="text-danger mt-2"></p>
            <button type="submit" class="btn btn-primary">Cargar archivo</button>
        </form>`;
    content.querySelector('#speaker').textContent =
        `${speaker.code}: ${speaker.firstNames} ${speaker.paternalSurname ?? ''}`;

    enableUpload(content, speaker.fileName);
    addLogOut(content, () => goToLogin(LOGIN));
}

function enableUpload(content, currentName) {
    const form = content.querySelector('form');
    const currentFile = content.querySelector('#current-file');
    currentFile.textContent = currentName ? `Archivo actual: ${currentName}` : 'Aún no ha cargado un archivo.';

    const invalid = 'Elija un archivo PDF, PowerPoint o Word de hasta 512 KB.';
    onSubmit(form, { 400: invalid, 413: invalid }, async ({ file }) => {
        if (file.size > MAX_FILE_BYTES) {
            throw new ApiError(413, {});
        }
        try {
            await uploadSpeakerFile(file);
        } catch (error) {
            if (needsLogin(error)) {
                goToLogin(LOGIN);
            }
            throw error;
        }
        currentFile.textContent = `Archivo cargado: ${file.name}`;
        form.reset();
    });
}
