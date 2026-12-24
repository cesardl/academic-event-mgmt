import { logInSpeaker } from '../../api.js';
import { loginView } from '../login.js';

export const speakerLoginView = loginView({
    title: 'Ingreso de ponentes',
    codeLabel: 'Código',
    logIn: logInSpeaker,
    panelRoute: '/ponentes/panel',
    registerRoute: '/ponentes/registro',
});
