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
    RECONCILIATION_REQUIRED: 'Normal operations are suspended pending supervisor reconciliation.',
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
    byId('receipt-summary').textContent = label + (booking && value.displayNumber != null ? ` Display number ${value.displayNumber}.` : '') + (booking ? ` Arrival deadline ${format(value.deadline)}.` : '');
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
    let sessions = [];
    const sequenceMode = () => sessions.find(value => value.id === session.value)?.mode === 'SEQUENCE_BASED';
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
            ? sequenceMode() ? `Arrival deadline ${format(selected.deadline)}. Booking cutoff ${format(selected.cutoff)}.`
                : `Selected ${format(selected.start)} to ${format(selected.end)}. Booking cutoff ${format(selected.cutoff)}.`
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
            optionList(windowField, windows.map(item => [item.inventoryId, sequenceMode()
                ? 'Sequence reservation for this session' : `${format(item.start)} to ${format(item.end)}`]),
                windows.length ? 'Select a booking option' : 'No booking options available');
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
            sessions = items;
            optionList(session, items.map(value => [value.id, `${format(value.opensAt)} to ${format(value.scheduledEndAt)}`
                + (value.capacityReduced ? ' · Reduced counter capacity' : '')]),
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
    ABSENT: 'Reception has recorded a temporary absence. Confirm your return with staff.',
    SKIPPED: 'Your call was missed. Please contact staff.',
    INTERRUPTED: 'Your service was interrupted. Staff will advise you before it resumes.',
    ABORTED: 'Staff ended this service attempt. Contact reception for assistance.',
    EXPIRED: 'This visit ended without service. Contact reception for assistance.'
};

function tracking() {
    const booking = page.dataset.kind === 'bookings';
    const endpoint = '/' + page.dataset.kind + '/' + encoded(page.dataset.resource);
    const details = byId('visit-details');
    const cancel = byId('cancel-form');
    const intent = new Intent();
    let submitting = false;
    const recovery = booking ? replacementForm(endpoint, () => flow.refresh()) : null;
    byId('receipt-close').addEventListener('click', clearReceipt);
    const flow = poll(endpoint, 10, value => {
        const ticket = booking ? value.ticket : value;
        fields(details, [
            ['Service', value.service], ['Business date', value.date],
            ['Booked window', value.start && `${format(value.start)} to ${format(value.end)}`],
            ['Arrival opens', value.early && format(value.early)], ['Arrival deadline', value.claimDeadline && format(value.claimDeadline)],
            ['Booking reference', value.bookingReference], ['Booking status', booking ? value.status : null],
            ['Display number', ticket?.displayNumber ?? value.displayNumber], ['Ticket status', ticket?.status], ['Counter', ticket?.counter]
        ]);
        byId('visit-message').textContent = value.nextAction === 'RECOVERY_DECLINED'
            ? 'Recovery was declined. You can still check for options if eligible.'
            : value.lateArrivalWindowOpen ? 'The reservation expired. Reception can check whether late recovery is available.'
            : messages[ticket?.status ?? value.status] ?? '';
        byId('disruption-warning').hidden = !value.capacityReduced
            || ['COMPLETED', 'CANCELLED', 'ABORTED', 'FULFILLED', 'WITHDRAWN'].includes(ticket?.status ?? value.status);
        recovery?.available(value.mayReplace);
        cancel.hidden = !(booking && value.manage && value.status === 'CONFIRMED');
        byId('restore-access').hidden = true;
        return ticket ? ['COMPLETED', 'CANCELLED', 'ABORTED', 'EXPIRED'].includes(ticket.status) : booking && (['FULFILLED', 'CANCELLED'].includes(value.status)
            || (value.status === 'EXPIRED' && !value.lateArrivalWindowOpen));
    }, (error, denied) => {
        byId('disruption-warning').hidden = true;
        cancel.hidden = true;
        recovery?.available(false);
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

function replacementForm(endpoint, refresh) {
    const form = byId('replacement-form');
    const date = byId('replacement-date');
    const options = byId('replacement-option');
    const browse = byId('browse-replacements');
    const confirm = form.querySelector('[value="replace"]');
    const intent = new Intent();
    let choices = [];
    let busy = false;
    function controls() {
        confirm.disabled = busy || !options.value || intent.uncertain;
        browse.disabled = busy || intent.uncertain;
        date.disabled = busy || intent.uncertain;
    }
    function resolved(value) {
        intent.reset();
        if (value.bookingId) renderReceipt(value, true);
        else say('Recovery declined.');
        options.value = '';
        controls();
        refresh();
    }
    const retry = retryAction(intent, resolved);
    request('/catalog/calendar').then(calendar => {
        date.min = calendar.firstDate;
        date.max = calendar.lastDate;
        date.value = calendar.firstDate;
    }).catch(() => {});
    date.addEventListener('change', () => {
        choices = [];
        optionList(options, [], 'Show options for this date');
        controls();
    });
    options.addEventListener('change', controls);
    browse.addEventListener('click', async () => {
        if (busy || !date.value || !date.reportValidity()) return;
        busy = true;
        controls();
        try {
            const result = await request(endpoint + '/replacement-options?' + new URLSearchParams({date: date.value}));
            choices = result.sessions.flatMap(group => group.options.map(option => ({
                sessionId: group.session.id, inventoryId: option.inventoryId, serviceCode: result.serviceCode,
                businessDate: group.session.date, label: group.session.mode === 'SEQUENCE_BASED'
                    ? `Sequence reservation · ${format(group.session.opensAt)}` : `${format(option.start)} to ${format(option.end)}`
            })));
            optionList(options, choices.map(option => [option.inventoryId, option.label]),
                choices.length ? 'Select a booking option' : 'No options on this date');
        } catch (error) {
            choices = [];
            optionList(options, [], 'Options unavailable');
            showError(error);
        } finally { busy = false; controls(); }
    });
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const action = event.submitter?.value;
        if (!action || busy || form.hidden || intent.uncertain) return;
        const selected = choices.find(option => option.inventoryId === options.value);
        if (action === 'replace' && !selected) return;
        const payload = action === 'decline' ? {} : {
            sessionId: selected.sessionId, inventoryId: selected.inventoryId,
            serviceCode: selected.serviceCode, businessDate: selected.businessDate
        };
        busy = true;
        controls();
        try {
            const result = await intent.submit(endpoint + '/' + action, payload);
            if (result) resolved(result);
        } catch (error) { showError(error); retry(); }
        finally { busy = false; controls(); }
    });
    return {available(value) { form.hidden = !value; controls(); }};
}

function reception() {
    bookingSelection(true);
    ticketPresence();
    const lookup = byId('lookup-form');
    const claim = byId('claim-form');
    const feedback = byId('claim-feedback');
    const intent = new Intent();
    let selected;
    let running = false;
    let submittedAction;
    const conversionSession = byId('convert-session');
    let conversionDate;
    function updateActions() {
        claim.hidden = selected?.status !== 'CONFIRMED' && !selected?.mayAdmitLate;
        claim.querySelector('[value="check-in"]').hidden = selected?.status !== 'CONFIRMED' || selected.veryEarly;
        claim.querySelector('[value="admit-late"]').hidden = !selected?.mayAdmitLate;
        claim.querySelector('[value="verify-early"]').hidden = !selected?.veryEarly || selected.earlyVerified;
        claim.querySelector('[value="convert-early"]').hidden = !selected?.mayConvert;
        claim.querySelector('[value="convert-early"]').disabled = !conversionSession.value;
        byId('early-consent').hidden = !selected?.mayConvert;
    }
    function arrived(receipt) {
        intent.reset();
        if (receipt.verifiedAt) {
            selected.earlyVerified = true;
            updateActions();
            say('Early arrival verified. Staff can call the customer when compatible capacity is spare.', feedback);
        } else {
            const converted = submittedAction === 'convert-early';
            if (converted) renderReceipt(receipt, false);
            const late = submittedAction === 'admit-late';
            const label = converted ? 'Converted to a walk-in' : late ? 'Admitted for late recovery' : 'Checked in';
            say(`${label}. Display number ${receipt.displayNumber}.`, feedback);
            claim.hidden = true;
            byId('lookup-result').textContent = converted ? 'Reservation cancelled.'
                : late ? 'Late recovery ticket admitted.' : 'Reservation claimed.';
        }
    }
    const retry = retryAction(intent, arrived, feedback);
    conversionSession.addEventListener('change', updateActions);
    async function loadConversionSessions() {
        optionList(conversionSession, [], 'Select a walk-in session');
        if (!selected.mayConvert) return;
        const calendar = await request('/catalog/calendar');
        conversionDate = calendar.firstDate;
        const sessions = await request('/catalog/services/' + encoded(selected.serviceCode) + '/sessions?' +
            new URLSearchParams({date: conversionDate}));
        const now = Date.now();
        const available = sessions.filter(value => Date.parse(value.opensAt) <= now && now < Date.parse(value.scheduledEndAt));
        optionList(conversionSession, available.map(value => [value.id,
            `${format(value.opensAt)} to ${format(value.scheduledEndAt)}`]),
        available.length ? 'Select a walk-in session' : 'No walk-in session currently open');
        if (available.some(value => value.id === selected.sessionId)) conversionSession.value = selected.sessionId;
    }
    lookup.addEventListener('submit', async event => {
        event.preventDefault();
        if (running || intent.uncertain) return;
        running = true;
        claim.hidden = true;
        selected = null;
        byId('lookup-result').textContent = '';
        byId('claim-verified').checked = false;
        byId('convert-consent').checked = false;
        try {
            selected = await request('/staff/bookings/lookup?' +
                new URLSearchParams({reference: byId('booking-reference').value.trim()}));
            byId('lookup-result').textContent = `${selected.service} · ${selected.businessDate} · ${selected.status}. Arrival ${format(selected.early)} to ${format(selected.deadline)}.`;
            await loadConversionSessions();
            updateActions();
            say('', feedback);
        } catch (error) { showError(error, feedback); }
        finally { running = false; }
    });
    claim.addEventListener('submit', async event => {
        event.preventDefault();
        if (running || !selected) return;
        running = true;
        const button = event.submitter;
        const action = button?.value || 'check-in';
        if (action === 'convert-early' && !byId('convert-consent').checked) {
            running = false;
            say('Confirm customer consent before converting this booking.', feedback, true);
            return;
        }
        try {
            const admission = {sessionId: selected.sessionId, serviceCode: selected.serviceCode,
                businessDate: selected.businessDate, verifiedPresent: byId('claim-verified').checked};
            if (action === 'convert-early') {
                admission.sessionId = conversionSession.value;
                admission.businessDate = conversionDate;
                admission.consent = true;
            }
            if (!intent.uncertain) submittedAction = action;
            const receipt = await intent.submit('/staff/bookings/' + encoded(selected.id) + '/' + action, admission);
            if (receipt) arrived(receipt);
        } catch (error) { showError(error, feedback); retry(); }
        finally { running = false; }
    });
}

function ticketPresence() {
    const finder = byId('ticket-finder');
    const form = byId('presence-form');
    const feedback = byId('presence-feedback');
    const intent = new Intent();
    let selected;
    let busy = false;
    function render(ticket) {
        selected = ticket;
        const canReturn = ['SKIPPED', 'ABSENT'].includes(ticket.status);
        const canMarkAbsent = ticket.status === 'WAITING';
        form.hidden = !canReturn && !canMarkAbsent;
        form.querySelector('[value="return"]').hidden = !canReturn;
        form.querySelector('[value="absence"]').hidden = !canMarkAbsent;
        form.querySelector('[value="withdraw"]').hidden = !canReturn && !canMarkAbsent;
        byId('withdraw-consent').checked = false;
        byId('presence-ticket').textContent = `Display number ${ticket.displayNumber} · ${ticket.status}`;
        byId('presence-verified').checked = false;
    }
    function resolved(ticket) {
        render({...ticket, id: ticket.ticketId});
        intent.reset();
        say('Presence recorded.', feedback);
    }
    const retry = retryAction(intent, resolved, feedback);
    request('/catalog/calendar').then(calendar => { byId('presence-date').value = calendar.firstDate; })
        .catch(error => showError(error, feedback));
    finder.addEventListener('submit', async event => {
        event.preventDefault();
        if (busy || intent.uncertain) return;
        busy = true;
        form.hidden = true;
        byId('presence-ticket').textContent = '';
        try {
            const query = new URLSearchParams({date: byId('presence-date').value, displayNumber: byId('presence-display').value});
            render(await request('/staff/tickets/lookup?' + query));
            say('', feedback);
        } catch (error) { showError(error, feedback); }
        finally { busy = false; }
    });
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (busy || !selected || !event.submitter) return;
        busy = true;
        try {
            const action = event.submitter.value;
            const verified = byId('presence-verified').checked;
            const consent = byId('withdraw-consent').checked;
            const ticket = await intent.submit('/staff/tickets/' + encoded(selected.id) + '/' + action,
                action === 'withdraw' ? {consent} : {verified});
            if (ticket) resolved(ticket);
        } catch (error) { showError(error, feedback); retry(); }
        finally { busy = false; }
    });
}

const dispatchReasons = {
    FIFO_ORDER: 'Ordinary queue order',
    FAIRNESS_PROTECTION: 'Fairness protection',
    VERIFIED_PRIORITY: 'Verified administrative priority',
    RESERVATION_PREFERENCE: 'Earned reservation preference',
    EARLY_SERVICE_AVAILABLE_CAPACITY: 'Early service with spare capacity',
    MISSED_TURN_RECOVERY: 'Missed-turn recovery',
    LATE_ARRIVAL_RECOVERY: 'Late-arrival recovery',
    NO_ELIGIBLE_CUSTOMER: 'No eligible customer'
};

function counterList() {
    const list = byId('counter-list');
    const remedy = byId('remedy-form');
    if (remedy) remedyClaim(remedy);
    if (byId('correction-form')) verifiedCorrection();
    if (byId('session-closing')) sessionClosing();
    if (byId('incident-state')) outageReconciliation();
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

function verifiedCorrection() {
    const form = byId('correction-form');
    const reason = byId('correction-reason');
    const feedback = byId('correction-feedback');
    const intent = new Intent();
    const resolved = ticket => {
        intent.reset();
        form.reset();
        controls();
        say(`Correction recorded. Display number ${ticket.displayNumber}.`, feedback);
    };
    const retry = retryAction(intent, resolved, feedback);
    function controls() {
        const assignment = ['MISSED_TURN_RECORDED_IN_ERROR', 'START_RECORDED_IN_ERROR',
            'RECOVERY_WRONGLY_CONSUMED'].includes(reason.value);
        const destination = reason.value === 'WRONG_SERVICE';
        byId('correction-assignment-field').hidden = !assignment;
        byId('correction-assignment').required = assignment;
        byId('correction-destination').hidden = !destination;
        for (const field of ['correction-session', 'correction-service']) byId(field).required = destination;
        byId('correction-verified').checked = false;
    }
    reason.addEventListener('change', controls);
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (intent.uncertain) return;
        const ticket = byId('correction-ticket').value.trim();
        const payload = {reason: reason.value, verified: byId('correction-verified').checked};
        if (!byId('correction-assignment-field').hidden) payload.assignmentId = byId('correction-assignment').value.trim();
        if (!byId('correction-destination').hidden) {
            payload.destinationSessionId = byId('correction-session').value.trim();
            payload.destinationService = byId('correction-service').value.trim();
        }
        try {
            const value = await intent.submit('/staff/corrections/' + encoded(ticket), payload);
            if (value) resolved(value);
        } catch (error) { showError(error, feedback); retry(); }
    });
}

function outageReconciliation() {
    const route = '/staff/incidents';
    const feedback = byId('incident-feedback');
    const declare = byId('incident-declare');
    const observe = byId('incident-observe');
    const resolve = byId('incident-resolve');
    const declaration = new Intent();
    const observation = new Intent();
    const release = new Intent();
    let current;

    async function refresh() {
        current = await request(route + '/current');
        const active = Boolean(current.incidentId);
        declare.hidden = active && !declaration.uncertain;
        observe.hidden = !active && !observation.uncertain;
        resolve.hidden = !active && !release.uncertain;
        const references = current.unresolvedReferences;
        say(active ? `Hold active. ${current.activeAssignments} active assignment(s), ${current.unverifiedAssignments} awaiting verification. Unresolved references: ${references.join(', ') || 'none'}.`
            : current.awaitingDeclaration ? 'Normal operations are suspended. Declare a hold before reconciliation.'
                : 'No reconciliation hold is active.', byId('incident-state'));
        const selection = byId('offline-resolves');
        const selected = selection.value;
        selection.replaceChildren(new Option('None', ''), ...references.map(ref => new Option(ref, ref)));
        if (references.includes(selected)) selection.value = selected;
        byId('incident-release').disabled = !release.uncertain && (current.unverifiedAssignments > 0 || references.length > 0);
    }

    function submit(form, intent, action, message) {
        form.addEventListener('submit', async event => {
            event.preventDefault();
            try {
                const result = await (intent.uncertain ? intent.retry() : action());
                if (!result) return;
                intent.reset();
                form.reset();
                say(message, feedback);
                await refresh();
            } catch (error) {
                showError(error, feedback);
            }
        });
    }
    submit(declare, declaration, () => declaration.submit(route, {reason: byId('incident-reason').value}),
        'Reconciliation hold declared.');
    submit(observe, observation, () => {
        const outcome = byId('offline-outcome').value;
        return observation.submit(`${route}/${encoded(current.incidentId)}/observe`, {
            reference: byId('offline-reference').value.trim(),
            ticketId: byId('offline-ticket').value.trim() || null,
            counterId: byId('offline-counter').value.trim() || null,
            observedAt: new Date(byId('offline-time').value).toISOString(),
            outcome, reason: outcome === 'CONFLICT' ? 'CONFLICT_REQUIRES_REVIEW' : 'OFFLINE_FACT_VERIFIED',
            resolvesReference: byId('offline-resolves').value || null
        });
    }, 'Offline observation recorded.');
    submit(resolve, release, () => release.submit(`${route}/${encoded(current.incidentId)}/resolve`, {verified: true}),
        'Reconciliation hold released.');
    byId('incident-refresh').addEventListener('click', () => refresh().catch(error => showError(error, feedback)));
    refresh().catch(error => showError(error, feedback));
}

function sessionClosing() {
    const chooser = byId('closing-session');
    const date = byId('session-date');
    const feedback = byId('session-feedback');
    const unserved = byId('unserved-form');
    const finalize = byId('finalize-form');
    const intent = new Intent();
    let sessions = [];
    let revision = 0;
    const resolved = result => {
        intent.reset();
        say(result.phase === 'FINALIZED' ? 'Session finalized.' : 'Unserved visit recorded.', feedback);
        refresh();
    };
    const retry = retryAction(intent, resolved, feedback);
    async function details() {
        const current = sessions.find(session => session.sessionId === chooser.value);
        const requestId = ++revision;
        unserved.hidden = true;
        finalize.hidden = true;
        finalize.reset();
        fields(byId('session-guards'), current ? [['Phase', current.phase], ['Admission or claim entitlements', current.entitlements],
            ['Waiting, absent or skipped visits', current.unresolvedTickets], ['Active assignments', current.activeAssignments],
            ['Active alternatives', current.activeAlternatives], ['Reconciliation hold', current.reconciliationHold ? 'Yes' : 'No']] : []);
        if (current?.phase !== 'CLOSING') return;
        finalize.hidden = Boolean(current.entitlements || current.unresolvedTickets || current.activeAssignments
            || current.activeAlternatives || current.reconciliationHold);
        try {
            const tickets = await request('/staff/sessions/' + encoded(current.sessionId) + '/unserved-candidates');
            if (revision !== requestId) return;
            optionList(byId('unserved-ticket'), tickets.map(ticket =>
                [ticket.ticketId, `Display ${ticket.displayNumber} · ${ticket.status}`]), 'Select a visit');
            unserved.hidden = !tickets.length;
        } catch (error) { if (revision === requestId) showError(error, feedback); }
    }
    async function refresh() {
        const previous = chooser.value;
        const requestId = ++revision;
        try {
            const values = await request('/staff/sessions?' + new URLSearchParams({date: date.value}));
            if (revision !== requestId) return;
            sessions = values;
            optionList(chooser, sessions.map(session => [session.sessionId,
                `${format(session.opensAt)} to ${format(session.scheduledEndAt)} · ${session.phase}`]), 'Select a session');
            if (sessions.some(session => session.sessionId === previous)) chooser.value = previous;
            await details();
        } catch (error) { if (revision === requestId) showError(error, feedback); }
    }
    async function mutate(event, suffix, body) {
        event.preventDefault();
        if (!chooser.value || intent.uncertain) return;
        try {
            const result = await intent.submit('/staff/sessions/' + encoded(chooser.value) + suffix, body);
            if (result) resolved(result);
        } catch (error) { showError(error, feedback); retry(); }
    }
    chooser.addEventListener('change', details);
    date.addEventListener('change', refresh);
    byId('session-refresh').addEventListener('click', refresh);
    finalize.addEventListener('submit', event => mutate(event, '/finalize', {reason: 'SESSION_WORK_RESOLVED'}));
    unserved.addEventListener('submit', event => mutate(event, '/resolve-unserved', {
        ticketId: byId('unserved-ticket').value, reason: byId('unserved-reason').value
    }));
    request('/catalog/calendar').then(calendar => {
        zone = calendar.zone;
        date.value = calendar.firstDate;
        return refresh();
    }).catch(error => showError(error, feedback));
}

function remedyClaim(form) {
    const feedback = byId('remedy-feedback');
    const button = form.querySelector('button');
    const intent = new Intent();
    const retry = retryAction(intent, resolved, feedback);
    function resolved(ticket) {
        intent.reset();
        form.reset();
        say(`Check-in corrected. Display number ${ticket.displayNumber}.`, feedback);
    }
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (button.disabled || intent.uncertain) return;
        button.disabled = true;
        try {
            const ticket = await intent.submit('/staff/corrections', {
                action: 'REMEDY', reservationId: byId('remedy-reservation').value.trim(),
                expectedTicketId: byId('remedy-ticket').value.trim(),
                verifiedPresent: byId('remedy-verified').checked, reason: 'ERRONEOUS_CHECK_IN'
            });
            if (ticket) resolved(ticket);
        } catch (error) { showError(error, feedback); retry(); }
        finally { button.disabled = false; }
    });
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
    const buttons = ['call','early-call','start','complete','pause','restore','close','interrupt','release'].map(byId);
    const resolutionForm = byId('resolve-interruption');
    const resolutionField = byId('interruption-resolution');
    const observedCompletion = byId('observed-completion');
    const counterStates = {
        pause: ['PAUSED', 'PLANNED_PAUSE'],
        restore: ['OPEN', 'OPERATION_RESTORED'],
        close: ['CLOSED', 'OPERATIONAL_DISRUPTION']
    };
    const resolutionReasons = {
        RESUME: 'SAME_ATTEMPT_SAFE', COMPLETE: 'ACTUAL_COMPLETION_VERIFIED',
        REQUEUE: 'NEW_ATTEMPT_SAFE', ABORT: 'SERVICE_ABORTED'
    };
    const intent = new Intent();
    let busy = false;
    let current;
    function controls() {
        const info = current?.counters[0];
        const active = current?.assignment;
        byId('call').hidden = !(current?.mayCall && info?.operational === 'OPEN' && info?.occupancy === 'IDLE');
        byId('early-call').hidden = byId('call').hidden;
        byId('start').hidden = !(current?.mayServe && active?.status === 'CALLED' && info?.operational !== 'CLOSED');
        byId('complete').hidden = !(current?.mayServe && active?.status === 'IN_SERVICE');
        byId('pause').hidden = !(current?.mayManageCounter && info?.operational === 'OPEN');
        byId('restore').hidden = !(current?.mayManageCounter && info?.operational !== 'OPEN');
        byId('close').hidden = !(current?.mayResolve && info?.operational !== 'CLOSED');
        byId('interrupt').hidden = !(current?.mayServe && active?.status === 'IN_SERVICE');
        byId('release').hidden = !(current?.mayResolve && active?.status === 'CALLED');
        resolutionForm.hidden = !(current?.mayResolve && active?.status === 'INTERRUPTED');
        for (const button of buttons) button.disabled = busy || !current || intent.uncertain;
        byId('resolve-submit').disabled = busy || !current || intent.uncertain;
    }
    const flow = poll('/staff/dashboard?counter=' + id, 5, value => {
        if (current?.assignment?.id !== value.assignment?.id || current?.assignment?.status !== value.assignment?.status) {
            resolutionForm.reset();
            byId('observed-completion-field').hidden = true;
        }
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
            result.operational ? `Counter is ${result.operational.toLowerCase()}. Occupancy: ${result.occupancy.toLowerCase()}.` :
            result.status === 'IN_SERVICE' ? 'Service started.' :
            result.status === 'COMPLETED' ? 'Service completed.' :
            `Assignment ${result.status.toLowerCase()}.`);
        resolutionForm.reset();
        byId('observed-completion-field').hidden = true;
        intent.reset();
        flow.refresh();
    }
    const retry = retryAction(intent, outcome);
    async function submit(route, payload) {
        busy = true;
        controls();
        flow.invalidate();
        try {
            const result = await intent.submit(route, payload);
            if (result) outcome(result);
        } catch (error) { showError(error); retry(); }
        finally { busy = false; flow.refresh(); }
    }
    for (const button of buttons) button.addEventListener('click', () => {
        if (busy || !current || button.hidden || intent.uncertain) return;
        const action = button.id;
        const stateChange = counterStates[action];
        if (stateChange) {
            submit(`/staff/counters/${id}/state`, {expectedState: current.counters[0].operational,
                state: stateChange[0], reason: stateChange[1]});
        } else if (action === 'call' || action === 'early-call') {
            submit(`/staff/counters/${id}/${action === 'call' ? 'call-next' : action}`, {});
        } else {
            const payload = action === 'interrupt' ? {reason: 'OPERATIONAL_DISRUPTION'} :
                action === 'release' ? {reason: 'ERRONEOUS_ASSIGNMENT'} :
                {expectedState: action === 'start' ? 'CALLED' : 'IN_SERVICE'};
            submit(`/staff/assignments/${encoded(current.assignment.id)}/${action}`, payload);
        }
    });
    resolutionField.addEventListener('change', () => {
        byId('observed-completion-field').hidden = resolutionField.value !== 'COMPLETE';
    });
    resolutionForm.addEventListener('submit', event => {
        event.preventDefault();
        if (busy || resolutionForm.hidden || !current?.assignment || intent.uncertain) return;
        const resolution = resolutionField.value;
        const actualCompletion = resolution === 'COMPLETE' && observedCompletion.value
            ? new Date(observedCompletion.value).toISOString() : null;
        submit(`/staff/assignments/${encoded(current.assignment.id)}/resolve`, {
            resolution, reason: resolutionReasons[resolution], verified: byId('interruption-verified').checked,
            actualCompletion
        });
    });
    request('/catalog/calendar').then(calendar => {zone = calendar.zone;}).catch(() => {}).finally(flow.refresh);
}

function administration() {
    byId('retention-preview').addEventListener('click', async () => {
        const feedback = byId('retention-feedback');
        const counts = byId('retention-counts');
        counts.replaceChildren();
        try {
            const preview = await request('/staff/admin/retention');
            for (const [label, key] of [
                ['Expired delivery envelopes', 'deliveries'], ['Expired outcomes', 'outcomes'],
                ['Eligible standalone visits', 'standaloneTickets'], ['Eligible retired visit audit', 'retiredVisitAudit'],
                ['Aged reservations for review', 'terminalReservationsForReview'], ['Aged audit for review', 'auditForReview']
            ]) {
                const title = document.createElement('dt');
                const value = document.createElement('dd');
                title.textContent = label;
                value.textContent = preview[key];
                counts.append(title, value);
            }
            say(preview.protectedByHold ? 'Cleanup is blocked during reconciliation.' : `Batch limit per category is ${preview.limit}.`, feedback);
        } catch (error) {
            showError(error, feedback);
        }
    });
}

byId('receipt-print')?.addEventListener('click', () => window.print());
addEventListener('pagehide', clearReceipt);
addEventListener('pageshow', event => {
    if (event.persisted && ['tracking','counter','counters','reception'].includes(page?.dataset.page)) location.reload();
});
if (page) ({
    book: () => bookingSelection(false), access, tracking, reception, counters: counterList, counter, admin: administration
})[page.dataset.page]?.();
