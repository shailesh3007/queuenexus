const page = document.querySelector('main[data-page]');
const byId = id => document.getElementById(id);
const base = document.querySelector('meta[name="qn-base"]')?.content ?? '/';
const path = route => base + route.replace(/^\//, '');
const csrf = name => document.querySelector(`meta[name="qn-csrf${name}"]`)?.content;
const api = route => '/api/v1' + route;
const encoded = value => encodeURIComponent(value);
let zone;

const errors = {
    VALIDATION_FAILED: 'Check the fields and try again.',
    AUTHENTICATION_REQUIRED: 'Your session is unavailable. Sign in or use your private access credential again.',
    ACCESS_DENIED: 'Your current permissions do not allow this action.',
    RESOURCE_NOT_FOUND: 'The requested visit or option is unavailable.',
    BOOKING_QUOTA_EXHAUSTED: 'That window is now full. Refresh availability and choose a window.',
    BOOKING_WINDOW_CLOSED: 'That window is closed. Refresh availability to choose another window.',
    IDEMPOTENCY_KEY_CONFLICT: 'This request changed. Check the original outcome before submitting another action.',
    INVALID_STATE_TRANSITION: 'This action is unavailable in the current state. Refresh to check the latest state.',
    RESERVATION_EXPIRED: 'The original arrival deadline has passed.',
    RESERVATION_ALREADY_CLAIMED: 'This reservation already has a check-in.',
    COUNTER_NOT_IDLE: 'The counter is occupied. Refresh to view the current assignment.',
    COUNTER_UNAVAILABLE: 'This counter or its configured dispatch policy is unavailable.'
};

class RequestProblem extends Error {
    constructor(status, problem) {
        super(errors[problem?.code] ?? ({
            400: errors.VALIDATION_FAILED, 401: errors.AUTHENTICATION_REQUIRED, 403: errors.ACCESS_DENIED,
            404: errors.RESOURCE_NOT_FOUND, 409: errors.INVALID_STATE_TRANSITION, 429: 'Too many requests. Wait before retrying.',
            503: 'Service is temporarily unavailable. Try again shortly.'
        })[status] ?? 'The request could not be confirmed. Retry the same action to check the result.');
        this.status = status;
        this.correlation = /^[0-9a-f-]{36}$/i.test(problem?.correlationId ?? '') ? problem.correlationId : '';
    }
}

async function request(route, payload, operation) {
    const headers = {'Accept': 'application/json'};
    if (payload !== undefined) {
        headers['Content-Type'] = 'application/json';
        headers[csrf('-header')] = csrf('');
        if (operation) headers['Idempotency-Key'] = operation;
    }
    let response;
    try {
        response = await fetch(path(api(route)), {
            method: payload === undefined ? 'GET' : 'POST',
            headers, credentials: 'same-origin', cache: 'no-store', redirect: 'error',
            body: payload === undefined ? undefined : JSON.stringify(payload),
            signal: AbortSignal.timeout(10000)
        });
    } catch {
        throw new RequestProblem(0);
    }
    const value = await response.json().catch(() => null);
    if (!response.ok || value === null) throw new RequestProblem(response.ok ? 0 : response.status, value);
    return value;
}

function say(text, element = byId('feedback'), error = false) {
    if (!element) return;
    element.textContent = text;
    element.dataset.error = String(error);
}

function showError(error, element) {
    const uncertainty = error.status === 0 || error.status >= 500;
    const reference = error.correlation ? ` Reference ${error.correlation}.` : '';
    say((error.message || 'The request failed.') + reference +
        (uncertainty ? ' If you submitted an action, retry the same intent.' : ''), element, true);
}

// One intent per form or control. Retain the immutable request and key across failures and double clicks.
class Intent {
    #attempt;
    #busy = false;
    #uncertain = false;

    reset() {
        if (this.#busy || this.#uncertain) return false;
        this.#attempt = undefined;
        return true;
    }

    async submit(route, payload, { recipient = false } = {}) {
        if (this.#busy) return;
        const signature = JSON.stringify([route, payload]);
        if (this.#attempt?.signature !== signature) {
            if (this.#uncertain) {
                throw new Error('A previous action is unresolved. Restore the original selection or refresh its status before starting another action.');
            }
            this.#attempt = {
                signature, route, key: crypto.randomUUID(),
                body: recipient ? {...payload, recipientReference: crypto.randomUUID()} : payload
            };
        }
        return this.retry();
    }

    get uncertain() { return this.#uncertain; }

    async retry() {
        if (this.#busy || !this.#attempt) return;
        this.#busy = true;
        try {
            const result = await request(this.#attempt.route, this.#attempt.body, this.#attempt.key);
            this.#uncertain = false;
            return result;
        } catch (error) {
            this.#uncertain ||= error.status === 0 || error.status >= 500;
            throw error;
        } finally {
            this.#busy = false;
        }
    }
}

function retryAction(intent, resolve, feedback = byId('feedback')) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'btn btn-outline-primary mb-3';
    button.textContent = 'Retry original action';
    button.hidden = true;
    feedback.after(button);
    button.addEventListener('click', async () => {
        button.disabled = true;
        try {
            const result = await intent.retry();
            if (result) { resolve(result); button.hidden = true; }
        } catch (error) {
            showError(error, feedback);
        } finally {
            button.disabled = false;
        }
    });
    return () => { button.hidden = !intent.uncertain; };
}

function format(instant) {
    if (!instant) return '—';
    return new Intl.DateTimeFormat(undefined, {dateStyle: 'medium', timeStyle: 'short',
        timeZone: zone ?? 'UTC'}).format(new Date(instant));
}

function fields(element, pairs) {
    const nodes = [];
    for (const [label, content] of pairs) {
        if (content === null || content === undefined) continue;
        const dt = document.createElement('dt');
        const dd = document.createElement('dd');
        dt.textContent = label;
        dd.textContent = content;
        nodes.push(dt, dd);
    }
    element.replaceChildren(...nodes);
}

function optionList(element, data, empty) {
    element.replaceChildren(new Option(empty, ''), ...data.map(([id, label]) => new Option(label, id)));
}

function clearReceipt() {
    byId('receipt-credentials')?.replaceChildren();
    if (byId('receipt-summary')) byId('receipt-summary').textContent = '';
    if (byId('receipt-status')) {
        byId('receipt-status').removeAttribute('href');
        byId('receipt-status').hidden = true;
    }
    if (byId('receipt')) byId('receipt').hidden = true;
}

function renderReceipt(value, customer) {
    const booking = Boolean(value.bookingId);
    const label = booking ? `Booking confirmed. Reference ${value.bookingReference}.` :
        `Walk-in admitted. Display number ${value.displayNumber}.`;
    byId('receipt-summary').textContent = label + (booking ? ` Arrival deadline ${format(value.deadline)}.` : '');
    fields(byId('receipt-credentials'), (value.delivery?.grants ?? []).map(grant =>
        [grant.scope === 'MANAGE' ? 'Management credential' : 'Status credential', grant.secret]));
    byId('receipt-help').textContent = value.delivery
        ? 'Hand this receipt privately to the customer. Use Access a visit with the status credential to view. The management credential can cancel an eligible booking.'
        : 'Credential delivery is no longer available. The original visit remains recorded.';
    byId('receipt-print').hidden = !value.delivery;
    if (customer) {
        const link = byId('receipt-status');
        link.href = path('/booking/' + encoded(value.bookingId));
        link.hidden = false;
    }
    byId('receipt').hidden = false;
    say(label);
}

async function beginContext() {
    await request('/customer/context', {});
}

function bookingSelection(reception) {
    const form = byId('selection');
    const service = byId('service');
    const date = byId('date');
    const session = byId('session');
    const windowField = byId('window');
    const submit = byId('book-submit');
    const mode = byId('intake-mode');
    const intent = new Intent();
    let version = 0;
    let busy = false;
    let ready = false;
    let windows = [];
    const retry = retryAction(intent, result => renderReceipt(result, !reception));
    let context;

    function isWalk() { return mode?.value === 'walk'; }
    function setAllowed() {
        submit.disabled = busy || !ready || !session.value || (!isWalk() && !windowField.value);
        submit.textContent = isWalk() ? 'Admit walk-in' : 'Confirm booking';
        byId('window-field').hidden = isWalk();
        windowField.required = !isWalk();
    }

    function describeWindow() {
        const selected = windows.find(window => window.inventoryId === windowField.value);
        byId('window-note').textContent = selected
            ? `Selected ${format(selected.start)} to ${format(selected.end)}. Booking cutoff ${format(selected.cutoff)}.`
            : '';
        setAllowed();
    }

    async function loadOptions() {
        const revision = ++version;
        ready = false;
        windows = [];
        optionList(windowField, [], 'Select an available window');
        byId('window-note').textContent = '';
        setAllowed();
        if (!session.value) return;
        if (isWalk()) {
            ready = true;
            setAllowed();
            return;
        }
        try {
            const query = new URLSearchParams({serviceCode: service.value, date: date.value});
            const route = reception
                ? '/staff/bookings/availability?' + new URLSearchParams({sessionId: session.value, serviceCode: service.value, date: date.value})
                : '/catalog/sessions/' + encoded(session.value) + '/availability?' + query;
            windows = await request(route).then(value => revision === version ? value : windows);
            if (revision !== version) return;
            optionList(windowField, windows.map(item => [item.inventoryId, `${format(item.start)} to ${format(item.end)}`]),
                windows.length ? 'Select an available window' : 'No windows available');
            ready = true;
        } catch (error) {
            if (revision === version) showError(error);
        } finally {
            if (revision === version) setAllowed();
        }
    }

    async function loadSessions() {
        const revision = ++version;
        ready = false;
        optionList(session, [], 'Select an operating session');
        optionList(windowField, [], 'Select an available window');
        byId('window-note').textContent = '';
        setAllowed();
        if (!service.value || !date.value || !date.validity.valid) return;
        try {
            const items = await request('/catalog/services/' + encoded(service.value) + '/sessions?' +
                new URLSearchParams({date: date.value}));
            if (revision !== version) return;
            optionList(session, items.map(value => [value.id, `${format(value.opensAt)} to ${format(value.scheduledEndAt)}`]),
                items.length ? 'Select an operating session' : 'No sessions available');
        } catch (error) {
            if (revision === version) showError(error);
        }
    }

    service.addEventListener('change', loadSessions);
    date.addEventListener('change', loadSessions);
    session.addEventListener('change', loadOptions);
    windowField.addEventListener('change', describeWindow);
    mode?.addEventListener('change', loadOptions);
    byId('availability-refresh').addEventListener('click', () => {
        if (!context && !reception) {
            start().catch(showError);
        } else if (session.value) loadOptions();
        else loadSessions();
    });
    byId('receipt-close').addEventListener('click', () => {
        clearReceipt();
        if (intent.reset()) {
            if (reception) byId('intake-verified').checked = false;
            say('Receipt cleared. You can start another intake.');
        }
    });
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (busy || submit.disabled) return;
        busy = true;
        setAllowed();
        const elements = [service, date, session, windowField, mode, byId('intake-verified'), byId('availability-refresh')]
            .filter(Boolean);
        for (const element of elements) element.disabled = true;
        const selection = {serviceCode: service.value, businessDate: date.value, sessionId: session.value};
        try {
            let result;
            if (isWalk()) {
                result = await intent.submit('/staff/walk-ins', {...selection, verifiedPresent: byId('intake-verified').checked});
            } else {
                const booking = {...selection, inventoryId: windowField.value};
                result = reception
                    ? await intent.submit('/staff/bookings', {booking, verifiedPresent: byId('intake-verified').checked}, {recipient: true})
                    : await intent.submit('/bookings', booking);
            }
            if (result) renderReceipt(result, !reception);
        } catch (error) {
            showError(error);
            retry();
        } finally {
            for (const element of elements) element.disabled = false;
            busy = false;
            setAllowed();
        }
    });

    async function start() {
        if (!reception) {
            await beginContext();
            context = true;
        }
        const [calendar, services] = await Promise.all([request('/catalog/calendar'), request('/catalog/services')]);
        zone = calendar.zone;
        date.min = calendar.firstDate;
        date.max = calendar.lastDate;
        date.value = calendar.firstDate;
        byId('zone').textContent = calendar.zone;
        optionList(service, services.map(value => [value.code, value.label]), 'Select a service');
        setAllowed();
    }
    start().catch(showError);
}

function access() {
    const form = byId('access-form');
    const secret = byId('access-secret');
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const submit = form.querySelector('button');
        if (submit.disabled) return;
        submit.disabled = true;
        const credential = secret.value.trim();
        secret.value = '';
        try {
            await beginContext();
            const result = await request('/customer/credentials/exchange', {secret: credential, scope: byId('access-scope').value});
            if (result.bookingId) location.assign(path('/booking/' + encoded(result.bookingId)));
            else if (result.ticketId) location.assign(path('/ticket/' + encoded(result.ticketId)));
        } catch (error) {
            showError(error);
        } finally {
            submit.disabled = false;
        }
    });
    addEventListener('pagehide', () => { secret.value = ''; });
}

// Apply only the latest response. Polling never calls a mutation endpoint.
function poll(route, seconds, render, onFailure) {
    let timer;
    let pending = false;
    let stopped = false;
    let revision = 0;
    let suspended = false;
    let refreshRequested = false;
    let delay = seconds;
    let lastGood;
    const freshness = byId('freshness');

    async function refresh() {
        clearTimeout(timer);
        if (document.hidden) return;
        suspended = false;
        if (pending) { refreshRequested = true; return; }
        refreshRequested = false;
        const requested = revision;
        pending = true;
        try {
            const data = await request(route);
            if (requested === revision) {
                stopped = render(data) === true;
                delay = seconds;
                lastGood = format(new Date());
                freshness.textContent = 'Last updated ' + lastGood + '.';
                freshness.dataset.stale = 'false';
            }
        } catch (error) {
            if (requested === revision) {
                stopped = [401, 403, 404].includes(error.status);
                delay = Math.min(60, delay * 2);
                freshness.textContent = stopped ? error.message
                    : `Status unavailable. ${lastGood ? 'Showing stale data from ' + lastGood + '.' : 'No status has been loaded.'}`;
                freshness.dataset.stale = 'true';
                onFailure?.(error, stopped);
            }
        } finally {
            pending = false;
            if (refreshRequested && !suspended) refresh();
            else if (requested === revision && !suspended && !stopped && !document.hidden) {
                timer = setTimeout(refresh, delay * 1000);
            }
        }
    }

    function invalidate() {
        revision++;
        suspended = true;
        refreshRequested = false;
        clearTimeout(timer);
    }

    byId('refresh').addEventListener('click', refresh);
    document.addEventListener('visibilitychange', () => {
        if (document.hidden) clearTimeout(timer);
        else if (!stopped && !suspended) refresh();
    });
    return {refresh, invalidate};
}

const messages = {
    CONFIRMED: 'Booking confirmed. Arrive within the displayed admission window.',
    CLAIMED: 'Your arrival has been verified.',
    WAITING: 'Please remain available for your service call.',
    CALLED: 'Please proceed to the displayed counter.',
    IN_SERVICE: 'Service is in progress.',
    COMPLETED: 'Service has been completed.',
    FULFILLED: 'Your booked visit has been completed.',
    CANCELLED: 'This booking was cancelled.',
    EXPIRED: 'The original admission entitlement has ended.',
    SKIPPED: 'Your call was missed. Please contact staff.'
};

function tracking() {
    const booking = page.dataset.kind === 'bookings';
    const endpoint = '/' + page.dataset.kind + '/' + encoded(page.dataset.resource);
    const details = byId('visit-details');
    const cancel = byId('cancel-form');
    const intent = new Intent();
    let submitting = false;
    const flow = poll(endpoint, 10, value => {
        const ticket = booking ? value.ticket : value;
        fields(details, [
            ['Service', value.service], ['Business date', value.date],
            ['Booked window', value.start && `${format(value.start)} to ${format(value.end)}`],
            ['Arrival opens', value.early && format(value.early)], ['Arrival deadline', value.claimDeadline && format(value.claimDeadline)],
            ['Booking reference', value.bookingReference], ['Booking status', booking ? value.status : null],
            ['Display number', ticket?.displayNumber], ['Ticket status', ticket?.status], ['Counter', ticket?.counter]
        ]);
        byId('visit-message').textContent = messages[ticket?.status ?? value.status] ?? '';
        cancel.hidden = !(booking && value.manage && value.status === 'CONFIRMED');
        byId('restore-access').hidden = true;
        return booking ? ['FULFILLED', 'CANCELLED', 'EXPIRED'].includes(value.status) : value.status === 'COMPLETED';
    }, (error, denied) => {
        cancel.hidden = true;
        if (denied) {
            details.replaceChildren();
            byId('visit-message').textContent = '';
            byId('restore-access').hidden = false;
        }
    });
    const retry = retryAction(intent, result => { say(messages[result.status]); flow.refresh(); });
    cancel.addEventListener('submit', async event => {
        event.preventDefault();
        if (submitting || cancel.hidden) return;
        submitting = true;
        const button = byId('cancel-submit');
        button.disabled = true;
        flow.invalidate();
        try {
            const result = await intent.submit(endpoint + '/cancel', {});
            if (result?.status === 'CANCELLED') say(messages.CANCELLED);
        } catch (error) {
            showError(error);
            retry();
        } finally {
            submitting = false;
            button.disabled = false;
            flow.refresh();
        }
    });
    request('/catalog/calendar').then(calendar => { zone = calendar.zone; }).catch(() => {}).finally(flow.refresh);
}

function reception() {
    bookingSelection(true);
    const lookup = byId('lookup-form');
    const claim = byId('claim-form');
    const feedback = byId('claim-feedback');
    const intent = new Intent();
    let selected;
    let running = false;
    function claimed(receipt) {
        say(`Checked in. Display number ${receipt.displayNumber}. Status ${receipt.status}.`, feedback);
        claim.hidden = true;
        byId('lookup-result').textContent = 'Reservation claimed.';
    }
    const retry = retryAction(intent, claimed, feedback);
    lookup.addEventListener('submit', async event => {
        event.preventDefault();
        if (running) return;
        running = true;
        claim.hidden = true;
        selected = null;
        byId('lookup-result').textContent = '';
        byId('claim-verified').checked = false;
        try {
            selected = await request('/staff/bookings/lookup?' +
                new URLSearchParams({reference: byId('booking-reference').value.trim()}));
            byId('lookup-result').textContent = `${selected.service} · ${selected.businessDate} · ${selected.status}. Arrival ${format(selected.early)} to ${format(selected.deadline)}.`;
            claim.hidden = selected.status !== 'CONFIRMED';
            say('', feedback);
        } catch (error) { showError(error, feedback); }
        finally { running = false; }
    });
    claim.addEventListener('submit', async event => {
        event.preventDefault();
        if (running || !selected) return;
        running = true;
        const button = claim.querySelector('button');
        button.disabled = true;
        try {
            const receipt = await intent.submit('/staff/bookings/' + encoded(selected.id) + '/check-in', {
                sessionId: selected.sessionId, serviceCode: selected.serviceCode, businessDate: selected.businessDate,
                verifiedPresent: byId('claim-verified').checked
            });
            if (receipt) claimed(receipt);
        } catch (error) { showError(error, feedback); retry(); }
        finally { running = false; button.disabled = false; }
    });
}

const dispatchReasons = {
    FIFO_ORDER: 'Ordinary queue order',
    FAIRNESS_PROTECTION: 'Fairness protection',
    VERIFIED_PRIORITY: 'Verified administrative priority',
    RESERVATION_PREFERENCE: 'Earned reservation preference',
    NO_ELIGIBLE_CUSTOMER: 'No eligible customer'
};

function counterList() {
    const list = byId('counter-list');
    const form = byId('coordinate-form');
    const coordinate = form ? coordinateDispatch(form) : null;
    const flow = poll('/staff/dashboard', 5, value => {
        byId('policy').textContent = value.policy;
        list.replaceChildren(...value.counters.map(counter => {
            const row = document.createElement('li');
            const link = document.createElement('a');
            link.href = path('/staff/counters/' + encoded(counter.id));
            link.textContent = counter.code;
            row.append(link, ` · ${counter.operational} · ${counter.occupancy}`);
            return row;
        }));
        coordinate?.update(value.counters);
        if (!value.counters.length) {
            const row = document.createElement('li');
            row.textContent = 'No authorized counters.';
            list.append(row);
        }
    }, (_, denied) => {
        coordinate?.update([]);
        if (denied) list.replaceChildren();
    });
    coordinate?.attach(flow);
    flow.refresh();
}

function coordinateDispatch(form) {
    const select = byId('coordinate-counters');
    const submit = byId('coordinate-submit');
    const results = byId('coordinate-results');
    const intent = new Intent();
    const labels = new Map();
    let busy = false;
    let flow;
    const controls = () => {
        select.disabled = busy || intent.uncertain;
        submit.disabled = select.disabled || !select.selectedOptions.length;
    };

    function resolved(calls) {
        results.replaceChildren(...calls.map(call => {
            const row = document.createElement('li');
            const ticket = call.assignment ? `Display ${call.assignment.displayNumber} · ` : '';
            row.textContent = `${labels.get(call.counterId) || call.counterId} · ${ticket}${dispatchReasons[call.outcome]}`;
            return row;
        }));
        select.selectedIndex = -1;
        intent.reset();
        say('Coordinated dispatch recorded.');
        flow.refresh();
    }
    const retry = retryAction(intent, resolved);
    select.addEventListener('change', controls);
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (submit.disabled) return;
        const counterIds = Array.from(select.selectedOptions, option => option.value);
        busy = true;
        controls();
        flow.invalidate();
        try {
            const calls = await intent.submit('/staff/dispatch/coordinated', {counterIds});
            if (calls) resolved(calls);
        } catch (error) {
            showError(error);
            retry();
        } finally {
            busy = false;
            controls();
            flow.refresh();
        }
    });

    return {
        attach(counterFlow) { flow = counterFlow; },
        update(counters) {
            const selected = new Set(Array.from(select.selectedOptions, option => option.value));
            counters.forEach(counter => labels.set(counter.id, counter.code));
            select.replaceChildren(...counters.filter(c => c.operational === 'OPEN' && c.occupancy === 'IDLE')
                .map(c => new Option(c.code, c.id, false, selected.has(c.id))));
            controls();
        }
    };
}

function counter() {
    const id = encoded(page.dataset.resource);
    const buttons = ['call','start','complete'].map(byId);
    const intent = new Intent();
    let busy = false;
    let current;
    function controls() {
        const info = current?.counters[0];
        const active = current?.assignment;
        byId('call').hidden = !(current?.mayCall && info?.operational === 'OPEN' && info?.occupancy === 'IDLE');
        byId('start').hidden = !(current?.mayServe && active?.status === 'CALLED');
        byId('complete').hidden = !(current?.mayServe && active?.status === 'IN_SERVICE');
        for (const button of buttons) button.disabled = busy || !current;
    }
    const flow = poll('/staff/dashboard?counter=' + id, 5, value => {
        current = value;
        const info = value.counters[0];
        const assignment = value.assignment;
        fields(byId('counter-details'), [
            ['Configured policy',value.policy],['Compatible services',info.services],['Operational state',info.operational],
            ['Occupancy',info.occupancy],['Display number',assignment?.displayNumber],['Service',assignment?.service],
            ['Called at', assignment?.calledAt && format(assignment.calledAt)], ['Start before', assignment?.startBefore && format(assignment.startBefore)],
            ['Started at', assignment?.startedAt && format(assignment.startedAt)],
            ['Latest outcome', dispatchReasons[value.lastOutcome] || value.lastOutcome],
            ['Dispatch reason', value.lastDispatchReason === value.lastOutcome ? undefined : dispatchReasons[value.lastDispatchReason]]
        ]);
        controls();
    }, (_, denied) => {
        current = undefined;
        if (denied) byId('counter-details').replaceChildren();
        controls();
    });
    function outcome(result) {
        say(result.outcome === 'NO_ELIGIBLE_CUSTOMER' ? 'No eligible customer.' :
            result.assignment ? `Called display number ${result.assignment.displayNumber}.` :
            result.status === 'IN_SERVICE' ? 'Service started.' : 'Service completed.');
        intent.reset();
        flow.refresh();
    }
    const retry = retryAction(intent, outcome);
    for (const button of buttons) button.addEventListener('click', async () => {
        if (busy || !current || button.hidden) return;
        const assignment = current.assignment;
        busy = true;
        controls();
        flow.invalidate();
        try {
            const result = button.id === 'call'
                ? await intent.submit(`/staff/counters/${id}/call-next`, {})
                : await intent.submit(`/staff/assignments/${encoded(assignment.id)}/${button.id}`,
                    {expectedState: button.id === 'start' ? 'CALLED' : 'IN_SERVICE'});
            if (result) outcome(result);
        } catch (error) { showError(error); retry(); }
        finally { busy = false; flow.refresh(); }
    });
    request('/catalog/calendar').then(calendar => {zone = calendar.zone;}).catch(() => {}).finally(flow.refresh);
}

byId('receipt-print')?.addEventListener('click', () => window.print());
addEventListener('pagehide', clearReceipt);
addEventListener('pageshow', event => {
    if (event.persisted && ['tracking','counter','counters','reception'].includes(page?.dataset.page)) location.reload();
});
if (page) ({
    book: () => bookingSelection(false), access, tracking, reception, counters: counterList, counter
})[page.dataset.page]?.();
