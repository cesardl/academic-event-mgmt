import { currentAttendee, logInAttendee } from '../../api.js';
import { loginView } from '../login.js';

export const attendeeLoginView = loginView({
    title: 'Ingreso de asistentes',
    logIn: logInAttendee,
    currentUser: currentAttendee,
    panelRoute: '/asistentes/panel',
    registerRoute: '/asistentes/registro',
});
