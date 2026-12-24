import { startRouter } from './router.js';
import { homeView } from './views/home.js';
import { notFoundView } from './views/not-found.js';
import { speakerLoginView } from './views/speaker/login.js';
import { speakerPanelView } from './views/speaker/panel.js';
import { registerSpeakerView } from './views/speaker/register.js';

const routes = {
    '/': homeView,
    '/ponentes/ingreso': speakerLoginView,
    '/ponentes/panel': speakerPanelView,
    '/ponentes/registro': registerSpeakerView,
};

startRouter(document.getElementById('view'), routes, notFoundView);
