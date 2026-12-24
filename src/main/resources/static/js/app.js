import { startRouter } from './router.js';
import { homeView } from './views/home.js';
import { notFoundView } from './views/not-found.js';

const routes = {
    '/': homeView,
};

startRouter(document.getElementById('view'), routes, notFoundView);
