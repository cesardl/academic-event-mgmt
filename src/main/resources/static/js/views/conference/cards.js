import { upcomingEvents } from '../../api.js';
import { formatDate } from '../../date.js';

/** Fills an element with one card per upcoming event, or with the reason why there is none. */
export async function showUpcomingEvents(element) {
    let events;
    try {
        events = await upcomingEvents();
    } catch {
        element.textContent = 'No se pudieron cargar los eventos. Inténtelo nuevamente.';
        return;
    }
    if (events.length === 0) {
        element.textContent = 'Aún no hay eventos próximos.';
        return;
    }

    const list = document.createElement('ul');
    list.className = 'row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4 list-unstyled';
    list.append(...events.map(card));
    element.replaceChildren(list);
}

function card({ title, description, date, startTime, endTime, location }) {
    const item = document.createElement('li');
    item.className = 'col';
    item.innerHTML = `
        <article class="card h-100">
            <img src="/img/event-placeholder.svg" class="card-img-top img-fluid" alt="" width="640" height="320">
            <div class="card-body">
                <h3 class="card-title h5"></h3>
                <p class="card-subtitle text-body-secondary mb-2"><time></time><br><span></span></p>
                <p class="card-text"></p>
            </div>
        </article>`;
    item.querySelector('h3').textContent = title;
    item.querySelector('time').dateTime = date;
    item.querySelector('time').textContent = formatDate(date);
    const hours = [startTime, endTime].filter(Boolean).join(' – ');
    item.querySelector('span').textContent = [hours, location].filter(Boolean).join(' · ');
    item.querySelector('.card-text').textContent = description ?? '';
    return item;
}
