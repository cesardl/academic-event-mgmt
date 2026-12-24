import { ApiError, currentSpeaker, downloadSpeakerFile, uploadSpeakerFile } from '../../api.js';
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
        <button id="download" type="button" class="btn btn-outline-primary mb-2" hidden>Descargar archivo</button>
        <p id="download-error" role="alert" class="text-danger"></p>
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

    enableFile(content, speaker.fileName);
    addLogOut(content, () => goToLogin(LOGIN));
}

function enableFile(content, currentName) {
    const form = content.querySelector('form');
    const currentFile = content.querySelector('#current-file');
    const download = content.querySelector('#download');
    const downloadError = content.querySelector('#download-error');
    currentFile.textContent = currentName ? `Archivo actual: ${currentName}` : 'Aún no ha cargado un archivo.';
    download.hidden = !currentName;

    download.addEventListener('click', async () => {
        download.disabled = true;
        downloadError.textContent = '';
        try {
            saveAs(currentName, await downloadSpeakerFile());
        } catch (error) {
            if (needsLogin(error)) {
                goToLogin(LOGIN);
            }
            downloadError.textContent = error.status === 404
                ? 'El archivo ya no está disponible. Cárguelo nuevamente.'
                : 'No se pudo descargar el archivo. Inténtelo nuevamente.';
        } finally {
            download.disabled = false;
        }
    });

    const invalid = 'Elija un archivo PDF, PowerPoint o Word de hasta 512 KB.';
    const unavailable = 'El servicio de archivos no está disponible. Inténtelo más tarde.';
    onSubmit(form, { 400: invalid, 413: invalid, 503: unavailable }, async ({ file }) => {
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
        currentName = file.name;
        currentFile.textContent = `Archivo cargado: ${currentName}`;
        download.hidden = false;
        downloadError.textContent = '';
        form.reset();
    });
}

function saveAs(name, content) {
    const link = document.createElement('a');
    link.href = URL.createObjectURL(content);
    link.download = name;
    link.click();
    URL.revokeObjectURL(link.href);
}
