import { startRouter } from './router.js';
import { startSession } from './session.js';
import { attendeeLoginView } from './views/attendee/login.js';
import { attendeePanelView } from './views/attendee/panel.js';
import { registerAttendeeView } from './views/attendee/register.js';
import { homeView } from './views/home.js';
import { notFoundView } from './views/not-found.js';
import { speakerLoginView } from './views/speaker/login.js';
import { speakerPanelView } from './views/speaker/panel.js';
import { registerSpeakerView } from './views/speaker/register.js';

const routes = {
    '/': homeView,
    '/asistentes/ingreso': attendeeLoginView,
    '/asistentes/panel': attendeePanelView,
    '/asistentes/registro': registerAttendeeView,
    '/ponentes/ingreso': speakerLoginView,
    '/ponentes/panel': speakerPanelView,
    '/ponentes/registro': registerSpeakerView,
};

startSession(startRouter(document.getElementById('view'), routes, notFoundView));
