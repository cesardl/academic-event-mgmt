/**
 * Shows the view that matches the address after "#". A view is a function that receives an empty
 * element and fills it. Views insert data with textContent, never innerHTML. Returns a function that
 * shows the current view again.
 */
export function startRouter(container, routes, notFoundView) {
    function render() {
        const path = location.hash.slice(1) || '/';
        const view = Object.hasOwn(routes, path) ? routes[path] : notFoundView;

        // A new element per navigation: a slow response cannot write into the next view.
        const content = document.createElement('div');
        container.replaceChildren(content);
        view(content);
    }

    window.addEventListener('hashchange', () => {
        render();
        container.focus();
    });
    render();
    return render;
}
