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
    ACTIVE_BOOKING_LIMIT_REACHED: 'You have reached the limit of three active unclaimed bookings. Use or cancel one before booking another.',
    DUPLICATE_SERVICE_DATE: 'You already have an active booking for this service and date. Open that booking or choose another date.',
    IDEMPOTENCY_KEY_CONFLICT: 'This request changed. Check the original outcome before submitting another action.',
    RECONCILIATION_REQUIRED: 'Normal operations are suspended pending supervisor reconciliation.',
    INVALID_STATE_TRANSITION: 'This action is unavailable in the current state. Refresh to check the latest state.',
    RESERVATION_EXPIRED: 'The original arrival deadline has passed.',
    RESERVATION_ALREADY_CLAIMED: 'This reservation already has a check-in.',
    COUNTER_NOT_IDLE: 'The counter is occupied. Refresh to view the current assignment.',
    COUNTER_UNAVAILABLE: 'This counter or its configured dispatch policy is unavailable.'
};

class RequestProblem extends Error {
    constructor(status, problem, retryAfterSeconds = 0, route = '') {
        const wait = Number.isSafeInteger(retryAfterSeconds) && retryAfterSeconds > 0
            ? retryAfterSeconds : 0;
        const throttleGuidance = route === '/customer/credentials/exchange'
            ? 'Too many credential attempts. Wait ' + wait + ' seconds before trying again.'
            : 'Too many requests. Wait ' + wait + ' seconds before trying again.';
        const adminDetail = page?.dataset.page === 'admin' && (status === 400 || status === 409)
            && ['VALIDATION_FAILED', 'INVALID_STATE_TRANSITION'].includes(problem?.code) ? ({
                'Staffed capacity cannot support every configured arrival window and service duration.': 'Each arrival window needs enough staffed reservation minutes for at least one whole service. Increase the window or reservation allocation, shorten the service, or add compatible staffing.',
                'The staffed counter capacity cannot serve this sequence configuration.': 'The sequence needs enough staffed reservation minutes for at least one whole service. Increase compatible staffing or reservation allocation, or shorten the service.',
                'The shared staffed capacity does not support that increase.': 'That inventory increase exceeds shared staffed capacity. Reduce the capacity or add compatible staffing.',
                'Only a future scheduled session can be edited.': 'Only a future scheduled session can be edited. Refresh the session list.',
                'Resolve existing customer and service obligations before editing this session.': 'This session has customer or service obligations. Resolve them before changing its schedule.',
                'An operating session already exists for this date and opening time.': 'A session already uses this date and opening time. Choose a different time.'
            })[problem?.detail] : undefined;
        super(adminDetail ?? errors[problem?.code] ?? ({
            400: errors.VALIDATION_FAILED, 401: errors.AUTHENTICATION_REQUIRED, 403: errors.ACCESS_DENIED,
            404: errors.RESOURCE_NOT_FOUND, 409: errors.INVALID_STATE_TRANSITION,
            429: wait ? throttleGuidance : 'Too many requests. Wait before retrying.',
            503: 'Service is temporarily unavailable. Try again shortly.'
        })[status] ?? 'The request could not be confirmed. Retry the same action to check the result.');
        this.status = status;
        this.code = problem?.code;
        this.retryAfterSeconds = wait;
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
    if (!response.ok || value === null) {
        const retry = Number(response.headers.get('Retry-After'));
        throw new RequestProblem(response.ok ? 0 : response.status, value,
            Number.isSafeInteger(retry) && retry > 0 && retry <= 86400 ? retry : 0, route);
    }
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
    const guidance = page?.dataset.page === 'admin' && error.code === 'VALIDATION_FAILED' && error.message === errors.VALIDATION_FAILED
        ? 'Review the selected record, required fields, schedule dates, allocation totals and current permissions, then retry.'
        : (error.message || 'The request failed.');
    say(guidance + reference +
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

function clearReceipt(card = null) {
    if (card) card.remove();
    else byId('receipt-cards')?.replaceChildren();
    if (!byId('receipt-cards')?.children.length && byId('receipt-history')) byId('receipt-history').hidden = true;
}

function markEarlierReceipts() {
    byId('receipt-cards')?.querySelectorAll('.receipt-card').forEach(item => {
        const label = item.querySelector('.receipt-label');
        if (label) label.textContent = 'Earlier receipt · kept for your records';
        const heading = item.querySelector('h3');
        if (heading && heading.textContent.includes('visit is confirmed')) heading.textContent = 'Previously confirmed visit';
    });
}

async function renderReceipt(value, customer, receiptKind = 'booking') {
    const card = byId('receipt-card-template')?.content.firstElementChild.cloneNode(true);
    if (!card) return;
    const booking = Boolean(value.bookingId);
    const receiptKey = receiptKind === 'credential' ? `credential:${value.credentialId}`
        : booking ? `booking:${value.bookingId}` : `ticket:${value.ticketId}`;
    const existing = [...(byId('receipt-cards')?.children ?? [])].find(item => item.dataset.receiptKey === receiptKey);
    existing?.remove();
    card.dataset.receiptKey = receiptKey;
    card.dataset.receiptKind = receiptKind === 'credential' ? 'credential' : booking ? 'booking' : 'walk-in';
    card.querySelector('h3').textContent = receiptKind === 'credential' ? 'New private access detail'
        : booking ? 'Booking confirmed' : 'Walk-in admitted';
    card.querySelector('.receipt-label').textContent = receiptKind === 'credential' ? 'Credential update'
        : booking ? 'Booking receipt' : 'Walk-in receipt';
    const delivery = value.delivery?.grants ?? [];
    const summary = card.querySelector('.receipt-summary');
    let details;
    if (booking) {
        try { details = await request('/bookings/' + encoded(value.bookingId)); } catch { details = null; }
        const sequence = details?.mode === 'SEQUENCE_BASED';
        const items = [value.service ?? details?.service, value.businessDate ?? details?.date,
            details?.start && details?.end ? `${sequence ? 'Session' : 'Arrival window'} ${format(details.start)}–${format(details.end)}` : null,
            value.deadline ? `${sequence ? 'Admission closes' : 'Arrive by'} ${format(value.deadline)}` : null,
            value.displayNumber != null ? `${sequence ? 'Sequence token' : 'Display number'} ${value.displayNumber}` : null].filter(Boolean);
        summary.textContent = receiptKind === 'credential'
            ? `Your private credential was replaced for ${items.slice(0,2).join(' · ')}. The previous credential is no longer valid.`
            : `${value.status === 'CONFIRMED' ? 'Booking confirmed.' : 'Booking result recorded.'} ${items.join(' · ')}${value.bookingReference ? ` · Reference ${value.bookingReference}` : ''}${sequence ? ' · Your token does not guarantee an immediate service start.' : ''}.`;
    } else {
        summary.textContent = `Walk-in admitted. Display number ${value.displayNumber}.`;
    }
    const credentialList = card.querySelector('.receipt-private-values');
    for (const grant of delivery) {
        const row = document.createElement('div');
        row.className = 'credential-row';
        const label = document.createElement('dt');
        label.textContent = grant.scope === 'MANAGE' ? 'Management credential' : 'Status credential';
        const valueNode = document.createElement('dd');
        const secret = document.createElement('code');
        secret.textContent = grant.secret;
        secret.className = 'credential-secret';
        const copy = document.createElement('button');
        copy.type = 'button'; copy.className = 'btn btn-sm btn-outline-secondary ms-2'; copy.textContent = 'Copy';
        copy.setAttribute('aria-label',`Copy ${label.textContent.toLowerCase()}`);
        copy.addEventListener('click', async () => {
            try { await navigator.clipboard.writeText(grant.secret); card.querySelector('.receipt-copy-result').textContent = `${label.textContent} copied. Keep it private.`; }
            catch { card.querySelector('.receipt-copy-result').textContent = 'Copy is unavailable. Select the credential and copy it using your browser.'; }
        });
        valueNode.append(secret, copy); row.append(label, valueNode); credentialList.append(row);
    }
    const privateDetails = card.querySelector('.private-details');
    privateDetails.hidden = delivery.length === 0;
    card.querySelector('.receipt-help').textContent = delivery.length
        ? 'Your private access details are available only in this one-time delivery. Save them before leaving this page.'
        : 'Credential delivery is unavailable here. Use a previously saved private credential or ask staff for verified assistance.';
    const link = card.querySelector('.receipt-status');
    if (receiptKind === 'credential') {
        card.querySelector('h3').textContent = 'Save your new private access detail';
        card.querySelector('.receipt-label').textContent = 'Credential update';
        card.querySelector('.receipt-help').textContent = 'Save the new private detail before leaving this page.';
    }
    if (customer && booking) { link.href = path('/booking/' + encoded(value.bookingId)); link.hidden = false; }
    const print = card.querySelector('.receipt-print');
    print.hidden = false;
    card.querySelector('.include-private-print').addEventListener('change', event => {
        card.dataset.privatePrint = String(event.target.checked);
    });
    print.addEventListener('click', () => {
        if (card.querySelector('.include-private-print').checked) privateDetails.open = true;
        document.querySelectorAll('.receipt-card[data-print-selected]').forEach(item => item.removeAttribute('data-print-selected'));
        card.dataset.printSelected = 'true';
        printReceiptCard = card;
        window.print();
    });
    card.querySelector('.receipt-clear').addEventListener('click', () => clearReceipt(card));
    if (byId('receipt-cards')?.children.length) {
        byId('receipt-cards').querySelectorAll('.receipt-label').forEach(item => {
            item.textContent = 'Earlier ' + ({credential:'credential update',booking:'booking receipt',
                'walk-in':'walk-in receipt'})[item.closest('.receipt-card').dataset.receiptKind];
        });
    }
    byId('receipt-cards')?.prepend(card);
    byId('receipt-history').hidden = false;
    say(receiptKind === 'credential' ? 'Credential replaced. Save the new private access detail.'
        : booking ? 'Booking confirmed. Keep your private access details safe.'
            : 'Walk-in admitted. Keep your private access details safe.', byId('current-outcome') ?? byId('feedback'));
}

let printReceiptCard;
addEventListener('afterprint', () => {
    printReceiptCard?.removeAttribute('data-print-selected');
    printReceiptCard = undefined;
});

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
    let customerPolicy;
    const fieldNames = [['fullName','Full name','text',120],['mobile','Mobile number','tel',20],
        ['dateOfBirth','Date of birth','date',null],['gender','Gender','text',24],
        ['email','Email','email',254],['address','Address','text',300],
        ['visitComments','Visit comments','text',500]];
    const captureSection=document.createElement('fieldset');
    captureSection.className='mt-3';
    captureSection.id='customer-capture';
    const captureLegend=document.createElement('legend'); captureLegend.className='h5';
    captureLegend.textContent='Customer information'; captureSection.append(captureLegend);
    for(const [name,label,type,max] of fieldNames) {
        const row=document.createElement('div');row.className='mb-2';row.dataset.customerField=name;
        const control=document.createElement('input');control.className='form-control';control.type=type;
        control.name=name;control.id='customer-'+name;control.autocomplete=name==='email'?'email':name==='mobile'?'tel':'off';
        if(max) control.maxLength=max;
        const title=document.createElement('label');title.className='form-label';title.htmlFor=control.id;title.textContent=label;
        row.append(title,control);captureSection.append(row);
    }
    const notice=document.createElement('label'); notice.className='form-check mt-2';
    const noticeBox=document.createElement('input');noticeBox.type='checkbox';noticeBox.id='customer-notice';
    noticeBox.className='form-check-input';
    const noticeText=document.createElement('span');noticeText.className='form-check-label';
    noticeText.textContent='I have read the privacy notice for this information.';
    notice.append(noticeBox,noticeText);captureSection.append(notice);
    const anonymous=document.createElement('label');anonymous.className='form-check mt-2';anonymous.hidden=true;
    const anonymousBox=document.createElement('input');anonymousBox.type='checkbox';anonymousBox.className='form-check-input';
    const anonymousText=document.createElement('span');anonymousText.className='form-check-label';
    anonymousText.textContent='Book anonymously with verified physical handoff.';
    anonymous.append(anonymousBox,anonymousText);captureSection.append(anonymous);
    (reception?byId('intake-verified').parentElement:byId('booking-review')).before(captureSection);
    function applyCustomerPolicy(policy) {
        customerPolicy=policy;
        let shown=0;
        for(const [name] of fieldNames) {
            const row=captureSection.querySelector(`[data-customer-field="${name}"]`);
            const input=row.querySelector('input');const choice=policy[name];
            row.hidden=choice==='HIDDEN' || (reception && anonymousBox.checked && !isWalk());
            input.disabled=row.hidden;
            if(row.hidden) input.value=''; else shown++;
            input.required=choice==='REQUIRED' && !isWalk() && !anonymousBox.checked;
            row.querySelector('label').textContent=fieldNames.find(f=>f[0]===name)[1]+(input.required?' (required)':'');
        }
        captureSection.hidden=shown===0 && !(reception && policy.anonymousAssistedBooking);
        anonymous.hidden=!reception || !policy.anonymousAssistedBooking || isWalk();
        if(anonymous.hidden) anonymousBox.checked=false;
        notice.hidden=shown===0 || (reception && anonymousBox.checked);
        noticeText.textContent=`I acknowledge privacy notice ${policy.privacyNoticeVersion} for the details supplied.`;
    }
    function customerData() {
        if(!customerPolicy) throw new Error('Customer information policy is unavailable. Retry loading.');
        if(anonymousBox.checked && !isWalk()) return null;
        const data={};let any=false;
        for(const [name] of fieldNames) {
            const input=captureSection.querySelector(`[data-customer-field="${name}"] input`);
            if(!input.disabled && input.value.trim()) {data[name]=input.value.trim();any=true;}
        }
        if(!any) return null;
        if(any && !noticeBox.checked) {noticeBox.setCustomValidity('Acknowledge the privacy notice.');noticeBox.reportValidity();return false;}
        noticeBox.setCustomValidity('');
        data.noticeAcknowledged=noticeBox.checked;
        return data;
    }
    anonymousBox.addEventListener('change',()=>applyCustomerPolicy(customerPolicy));
    noticeBox.addEventListener('change',()=>noticeBox.setCustomValidity(''));
    const sequenceMode = () => sessions.find(value => value.id === session.value)?.mode === 'SEQUENCE_BASED';
    const retry = retryAction(intent, result => renderReceipt(result, !reception));
    let context;
    let currentStep = reception ? 1 : 1;

    function showStep(value, moveFocus = true) {
        if (reception) return;
        currentStep = value;
        byId('booking-step-one').hidden = value !== 1;
        byId('booking-step-two').hidden = value !== 2;
        byId('booking-step-three').hidden = value !== 3;
        document.querySelectorAll('[data-progress]').forEach(item => {
            if (Number(item.dataset.progress) === value) item.setAttribute('aria-current', 'step');
            else item.removeAttribute('aria-current');
        });
        if (moveFocus) (value === 1 ? service : value === 2 ? session : byId('booking-back-two')).focus();
    }

    function isWalk() { return mode?.value === 'walk'; }
    function setAllowed() {
        if(customerPolicy) applyCustomerPolicy(customerPolicy);
        const needsWindowChoice = !isWalk() && !sequenceMode();
        const inventorySelected = isWalk() || Boolean(windowField.value);
        submit.disabled = busy || !ready || !session.value || !inventorySelected || (needsWindowChoice && !windowField.value);
        submit.textContent = isWalk() ? 'Admit walk-in' : 'Confirm booking';
        byId('window-field').hidden = isWalk() || sequenceMode();
        windowField.required = !isWalk() && !sequenceMode();
        if (!reception && byId('booking-continue-two')) byId('booking-continue-two').disabled = !ready || !session.value || !inventorySelected || (needsWindowChoice && !windowField.value);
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
            optionList(windowField, windows.map(item => [item.inventoryId, `${format(item.start)} to ${format(item.end)}`]),
                windows.length ? 'Select an available arrival window' : 'No booking options available');
            if (sequenceMode() && windows.length === 1) windowField.value = windows[0].inventoryId;
            byId('window-note').textContent = windows.length
                ? sequenceMode()
                    ? `Sequence session. Booking closes ${format(windows[0].cutoff)}; admission closes ${format(windows[0].deadline)}. A token does not guarantee an immediate service start.`
                    : 'Choose an arrival window. It is not a guaranteed service-start time.'
                : 'No booking option is currently available for this session. Choose another session or date.';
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
            optionList(session, items.map(value => [value.id, `${value.mode === 'SEQUENCE_BASED' ? 'Sequence booking' : 'Arrival-window booking'} · ${format(value.opensAt)} to ${format(value.scheduledEndAt)}`
                + (value.capacityReduced ? ' · Reduced counter capacity' : '')]),
                items.length ? 'Select an operating session' : 'No sessions available');
            byId('session-empty') && (byId('session-empty').textContent = items.length ? '' : 'No sessions are available for this service and date. Choose another date.');
        } catch (error) {
            if (revision === version) showError(error);
        }
    }

    service.addEventListener('change', loadSessions);
    date.addEventListener('change', loadSessions);
    session.addEventListener('change', loadOptions);
    windowField.addEventListener('change', describeWindow);
    mode?.addEventListener('change', loadOptions);
    if (!reception) {
        byId('booking-continue-one').addEventListener('click', async () => {
            if (!service.value || !date.reportValidity()) { service.focus(); return; }
            await loadSessions();
            showStep(2);
        });
        byId('booking-back-one').addEventListener('click', () => showStep(1));
        byId('booking-continue-two').addEventListener('click', () => {
            if (!ready || !session.value || !windowField.value) return;
            const selectedSession = sessions.find(value => value.id === session.value);
            const selectedWindow = windows.find(value => value.inventoryId === windowField.value);
            const sequential = selectedSession?.mode === 'SEQUENCE_BASED';
            fields(byId('booking-review'), [
                ['Service', service.selectedOptions[0]?.textContent], ['Business date', date.value],
                ['Booking mode', sequential ? 'Sequence booking' : 'Arrival-window booking'],
                [sequential ? 'Operating session' : 'Arrival window', sequential
                    ? selectedSession ? `${format(selectedSession.opensAt)} to ${format(selectedSession.scheduledEndAt)}` : null
                    : selectedWindow ? `${format(selectedWindow.start)} to ${format(selectedWindow.end)}` : null],
                [sequential ? 'Admission closes' : 'Booking cutoff', selectedWindow
                    ? format(sequential ? selectedWindow.deadline : selectedWindow.cutoff) : null]
            ]);
            showStep(3);
        });
        byId('booking-back-two').addEventListener('click', () => showStep(2));
        showStep(1, false);
    }
    byId('availability-refresh').addEventListener('click', () => {
        if (!context && !reception) {
            start().catch(showError);
        } else if (session.value) loadOptions();
        else loadSessions();
    });
    byId('receipt-clear')?.addEventListener('click', () => {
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
        if (!reception && byId('current-outcome')) {
            markEarlierReceipts();
            byId('current-outcome').textContent = 'Submitting your booking request…';
        }
        setAllowed();
        const elements = [service, date, session, windowField, mode, byId('intake-verified'), byId('availability-refresh')]
            .filter(Boolean);
        for (const element of elements) element.disabled = true;
        const selection = {serviceCode: service.value, businessDate: date.value, sessionId: session.value};
        try {
            const details=customerData();
            if(details===false || !form.reportValidity()) return;
            selection.customerPolicyVersion=customerPolicy.version;
            if(details) selection.customer=details;
            let result;
            if (isWalk()) {
                result = await intent.submit('/staff/walk-ins', {...selection, verifiedPresent: byId('intake-verified').checked});
            } else {
                const booking = {...selection, inventoryId: windowField.value};
                result = reception
                    ? await intent.submit('/staff/bookings', {booking, verifiedPresent: byId('intake-verified').checked,
                        anonymousCustomer:anonymousBox.checked}, {recipient: true})
                    : await intent.submit('/bookings', booking);
            }
            if (result) {
                if (!reception && byId('current-outcome')) byId('current-outcome').textContent = '';
                await renderReceipt(result, !reception);
            }
        } catch (error) {
            if(error.code==='CUSTOMER_POLICY_CHANGED') {
                try { applyCustomerPolicy(await request('/catalog/customer-policy')); intent.reset(); }
                catch { /* Existing error remains visible. */ }
            }
            if (!reception && byId('current-outcome')) {
                byId('current-outcome').textContent = error.status === 0 || error.status >= 500
                    ? 'We could not confirm this attempt. Any earlier receipt below belongs to a previous visit. Retry this same booking to check its outcome.'
                    : 'This attempt was not confirmed. Any earlier receipt below belongs to a previous visit.';
            }
            showError(error, reception ? byId('feedback') : byId('current-outcome'));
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
        say('Loading services and booking dates…');
        const [calendar, services, policy] = await Promise.all([request('/catalog/calendar'),
            request('/catalog/services'),request('/catalog/customer-policy')]);
        applyCustomerPolicy(policy);
        zone = calendar.zone;
        date.min = calendar.firstDate;
        date.max = calendar.lastDate;
        date.value = calendar.firstDate;
        byId('zone').textContent = calendar.zone;
        optionList(service, services.map(value => [value.code, value.label]), 'Select a service');
        const requestedService = new URLSearchParams(location.search).get('service');
        if (requestedService && services.some(value => value.code === requestedService)) service.value = requestedService;
        say(services.length ? '' : 'No services are available for booking right now.', byId('feedback'), !services.length);
        setAllowed();
        // Preserve the document's initial focus so keyboard users encounter the skip link first.
    }
    start().catch(error => {
        showError(error, byId('feedback'));
        let retryStart = byId('booking-start-retry');
        if (!retryStart) {
            retryStart = document.createElement('button');
            retryStart.id = 'booking-start-retry'; retryStart.type = 'button'; retryStart.className = 'btn btn-outline-primary';
            retryStart.textContent = 'Retry loading booking options';
            byId('feedback').after(retryStart);
            retryStart.addEventListener('click', () => { retryStart.disabled = true; start().catch(next => showError(next, byId('feedback'))).finally(() => { retryStart.disabled = false; }); });
        }
    });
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

function customerHome() {
    const cards = byId('service-cards');
    const load = () => request('/catalog/services').then(services => {
        cards.replaceChildren(...services.map(service => {
            const article = document.createElement('article'); article.className = 'service-card';
            const title = document.createElement('h3'); title.textContent = service.label;
            const text = document.createElement('p'); text.textContent = 'Choose an available date and arrival session when booking.';
            const link = document.createElement('a'); link.className = 'btn btn-outline-primary mt-auto align-self-start';
            link.href = `${path('/book')}?service=${encoded(service.code)}`; link.textContent = 'Book this service';
            article.append(title, text, link); return article;
        }));
        if (!services.length) cards.textContent = 'No services are currently listed.';
        byId('service-load-error').textContent = '';
    }).catch(() => {
        cards.replaceChildren();
        const message = byId('service-load-error');
        message.textContent = 'Services are temporarily unavailable.';
        const retry = document.createElement('button'); retry.type = 'button'; retry.className = 'btn btn-outline-primary ms-2'; retry.textContent = 'Retry';
        retry.addEventListener('click', () => { retry.disabled = true; load().finally(() => { retry.disabled = false; }); });
        message.append(retry);
    });
    load();
}

const friendlyStatus = status => ({
    CONFIRMED: 'Confirmed', CLAIMED: 'Arrival verified', WAITING: 'Waiting for service', ABSENT: 'Temporarily away',
    CALLED: 'Please go to your counter', IN_SERVICE: 'Service in progress', COMPLETED: 'Service complete',
    FULFILLED: 'Visit complete', CANCELLED: 'Cancelled', EXPIRED: 'Arrival window ended', SKIPPED: 'Missed call',
    INTERRUPTED: 'Service paused for assistance', ABORTED: 'Service ended', WITHDRAWN: 'Visit withdrawn'
}[status] ?? 'Status updated');

function myVisits() {
    const target = byId('my-visits-list');
    const feedback = byId('my-visits-feedback');
    let loading = false;
    const explainError = error => {
        byId('allowance-text').textContent = 'Active booking allowance is unavailable until this browser context is available.';
        feedback.textContent = error.status === 401
            ? 'No visit credentials are linked to this browser yet. Book a visit here, or open a private status or management credential first.'
            : error.status === 429 ? 'You have refreshed recently. Wait a moment and try again.'
                : 'Your visits are temporarily unavailable. Try again shortly.';
        target.replaceChildren();
        const retry = document.createElement('button');
        retry.type = 'button'; retry.className = 'btn btn-outline-primary mt-2'; retry.textContent = 'Retry loading visits';
        retry.addEventListener('click', () => { retry.disabled = true; load().finally(() => { retry.disabled = false; }); });
        target.append(retry);
    };
    const load = async () => {
        if (loading) return;
        loading = true;
        const loadingText = document.createElement('p'); loadingText.textContent = 'Loading your visits…'; target.replaceChildren(loadingText);
        const [calendarResult, visitsResult] = await Promise.allSettled([
            request('/catalog/calendar'), request('/customer/visits')
        ]);
        if (calendarResult.status === 'fulfilled') zone = calendarResult.value.zone;
        if (visitsResult.status === 'rejected') {
            loading = false;
            explainError(visitsResult.reason);
            return;
        }
        const data = visitsResult.value;
        byId('allowance-text').textContent = `${data.allowance.active} of ${data.allowance.maximum} active unclaimed bookings used · ${Math.max(0, data.allowance.maximum - data.allowance.active)} remaining. This allowance counts active unclaimed bookings in this browser context; linked past or cancelled visits remain visible below.`;
        if (!data.visits.length) {
            const empty = document.createElement('article'); empty.className = 'qn-panel empty-state';
            const title = document.createElement('h2'); title.className = 'h5'; title.textContent = 'No linked visits yet';
            const text = document.createElement('p'); text.textContent = 'Open a status or management credential in this browser to add its visit here. A booking reference by itself cannot open a visit.';
            const link = document.createElement('a'); link.className = 'btn btn-primary'; link.href = path('/access'); link.textContent = 'Open a private credential';
            empty.append(title, text, link); target.replaceChildren(empty); loading = false; return;
        }
        feedback.textContent = '';
        target.replaceChildren(...data.visits.map(visit => {
            const article = document.createElement('article'); article.className = 'visit-card';
            const visitStatus = visit.ticketStatus ?? visit.reservationStatus;
            article.dataset.status = visitStatus;
            const header = document.createElement('header');
            const heading = document.createElement('div');
            const title = document.createElement('h2'); title.className = 'h5'; title.textContent = visit.service;
            const sequence = visit.mode === 'SEQUENCE_BASED';
            const customerTime = instant => zone ? format(instant) : 'time unavailable until the tenant timezone is available';
            const date = document.createElement('p'); date.className = 'text-secondary mb-2'; date.textContent = `${visit.date}${visit.start && visit.end ? ` · ${sequence ? 'Session' : 'Arrival window'} ${customerTime(visit.start)}–${customerTime(visit.end)}` : ''}${sequence ? ` · Sequence token ${visit.displayNumber}` : ''}`;
            heading.append(title, date);
            if (visit.displayNumber != null) {
                const token = document.createElement('p'); token.className = 'visit-token';
                token.textContent = `${sequence ? 'Sequence token' : 'Display number'} ${visit.displayNumber}`;
                heading.append(token);
            }
            const status = document.createElement('span'); status.className = 'status-chip'; status.textContent = friendlyStatus(visit.ticketStatus ?? visit.reservationStatus); status.dataset.status = visit.ticketStatus ?? visit.reservationStatus;
            header.append(heading, status); article.append(header);
            if (visit.reservationStatus === 'CONFIRMED' && !visit.ticketStatus
                    && (visit.early || visit.claimDeadline)) {
                const guidance = document.createElement('p'); guidance.textContent = sequence
                    ? `Complete physical check-in by ${customerTime(visit.claimDeadline)}. A sequence token does not guarantee an immediate service start.`
                    : visit.early ? `Arrival window opens ${customerTime(visit.early)}; arrive by ${customerTime(visit.claimDeadline)}.` : `Please arrive by ${customerTime(visit.claimDeadline)}.`; article.append(guidance);
            }
            if (visit.capacityReduced) { const note=document.createElement('p'); note.className='alert alert-warning'; note.textContent='Counter capacity is reduced. Check with reception if you need help.'; article.append(note); }
            const actions = document.createElement('div'); actions.className='d-flex flex-wrap gap-2';
            const view = document.createElement('a'); view.className='btn btn-primary'; view.href=path('/booking/'+encoded(visit.bookingId)); view.textContent='View visit status'; actions.append(view);
            if (visit.manage && (visit.viewCredentialId || visit.manageCredentialId)) {
                const replace = document.createElement('button'); replace.type='button'; replace.className='btn btn-outline-secondary'; replace.textContent='Replace a private credential';
                const form = document.createElement('form'); form.className='credential-replace-form mt-3'; form.hidden=true;
                const label = document.createElement('label'); label.className='form-label'; label.textContent='Credential to replace';
                const select = document.createElement('select'); select.className='form-select mb-2';
                if (visit.viewCredentialId) select.add(new Option('Status credential','VIEW'));
                if (visit.manageCredentialId) select.add(new Option('Management credential','MANAGE'));
                const reasonLabel=document.createElement('label'); reasonLabel.className='form-label'; reasonLabel.textContent='Reason';
                const reason=document.createElement('select'); reason.className='form-select mb-2'; reason.add(new Option('Lost','LOST')); reason.add(new Option('May be compromised','COMPROMISED'));
                const explanation=document.createElement('p'); explanation.className='small';
                explanation.textContent='A status credential opens this visit. A management credential allows currently permitted actions. You can retain private access to a cancelled visit, but cannot reinstate it by replacing a credential.';
                const warning=document.createElement('p'); warning.className='text-warning-emphasis';
                warning.textContent='Replacing the selected credential revokes that old credential immediately. Save the new one before leaving this page.';
                const submit=document.createElement('button'); submit.type='submit'; submit.className='btn btn-outline-primary'; submit.textContent='Review replacement';
                const dialog=document.createElement('dialog'); dialog.setAttribute('aria-label','Confirm private credential replacement');
                const dialogText=document.createElement('p'); dialogText.textContent='Replace this credential? The selected old credential will stop working immediately.';
                const back=document.createElement('button'); back.type='button'; back.className='btn btn-outline-secondary me-2'; back.textContent='Keep current credential';
                const confirm=document.createElement('button'); confirm.type='button'; confirm.className='btn btn-primary'; confirm.textContent='Confirm replacement';
                dialog.append(dialogText,back,confirm); back.addEventListener('click',()=>dialog.close());
                dialog.addEventListener('close',()=>submit.focus());
                const formMessage=document.createElement('p'); formMessage.className='qn-message mt-2'; formMessage.setAttribute('role','status'); formMessage.setAttribute('aria-live','polite');
                label.append(select); reasonLabel.append(reason); form.append(explanation,label,reasonLabel,warning,submit,formMessage,dialog); article.append(actions,form);
                replace.addEventListener('click',()=>{form.hidden=!form.hidden; if(!form.hidden) select.focus();}); actions.append(replace);
                const intent=new Intent();
                form.addEventListener('submit',event=>{
                    event.preventDefault();
                    if (!form.reportValidity() || submit.disabled || dialog.open) return;
                    dialog.showModal(); confirm.focus();
                });
                confirm.addEventListener('click',async()=>{
                    if (confirm.disabled) return;
                    confirm.disabled=true; submit.disabled=true;
                    const scope=select.value; const credentialId=scope==='VIEW'?visit.viewCredentialId:visit.manageCredentialId;
                    dialog.close();
                    try {
                        const receipt=await intent.submit(`/customer/credentials/${encoded(credentialId)}/replace`,{expectedCredentialId:credentialId,scope,reason:reason.value});
                        formMessage.textContent='';
                        if(scope==='VIEW') visit.viewCredentialId=receipt.credentialId; else visit.manageCredentialId=receipt.credentialId;
                        await renderReceipt(receipt,true,'credential');
                    } catch(error) { showError(error,formMessage); }
                    finally { confirm.disabled=false; submit.disabled=false; }
                });
            } else article.append(actions);
            return article;
        }));
        if (calendarResult.status === 'rejected') {
            feedback.textContent = 'Visit details loaded, but tenant timezone information is temporarily unavailable. Retry to show local times.';
            const retry = document.createElement('button');
            retry.type = 'button'; retry.className = 'btn btn-outline-primary ms-2'; retry.textContent = 'Retry timezone';
            retry.addEventListener('click', () => { retry.disabled = true; load().finally(() => { retry.disabled = false; }); });
            feedback.append(retry);
        }
        loading = false;
    };
    load();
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
    RESERVATION_EXPIRED: 'Your original arrival window has ended. Its reservation preference no longer applies. Ask reception whether late arrival or a replacement booking is available.',
    ABSENT: 'Reception has recorded a temporary absence. Confirm your return with staff.',
    SKIPPED: 'Your call was missed. Please contact staff.',
    INTERRUPTED: 'Your service was interrupted. Staff will advise you before it resumes.',
    ABORTED: 'Staff ended this service attempt. Contact reception for assistance.',
    TICKET_EXPIRED: 'This visit ended without service. Contact reception for assistance.'
};

function trackingMessage(value, ticket) {
    if (ticket?.status === 'EXPIRED') return messages.TICKET_EXPIRED;
    if (value.status === 'EXPIRED') {
        return value.lateArrivalWindowOpen
            ? 'The reservation expired. Reception can check whether late recovery is available.'
            : messages.RESERVATION_EXPIRED;
    }
    return messages[ticket?.status ?? value.status] ?? '';
}

function tracking() {
    const booking = page.dataset.kind === 'bookings';
    const endpoint = '/' + page.dataset.kind + '/' + encoded(page.dataset.resource);
    const details = byId('visit-details');
    const cancel = byId('cancel-form');
    const intent = new Intent();
    let submitting = false;
    const recovery = booking ? replacementForm(endpoint, () => flow.refresh()) : null;
    const flow = poll(endpoint, 10, value => {
        const ticket = booking ? value.ticket : value;
        const currentStatus = ticket?.status ?? value.status;
        fields(details, [
            ['Service', value.service], ['Business date', value.date],
            [value.mode === 'SEQUENCE_BASED' ? 'Operating session' : 'Arrival window', value.start && `${format(value.start)} to ${format(value.end)}`],
            [value.mode === 'SEQUENCE_BASED' ? 'Sequence token' : 'Arrival opens', value.mode === 'SEQUENCE_BASED' ? value.displayNumber : value.early && format(value.early)],
            [value.mode === 'SEQUENCE_BASED' ? 'Admission deadline' : 'Arrival deadline', value.claimDeadline && format(value.claimDeadline)],
            ['Booking reference', value.bookingReference],
            ['Display number', ticket?.displayNumber ?? value.displayNumber], ['Counter', ticket?.counter]
        ]);
        byId('visit-message').textContent = value.nextAction === 'RECOVERY_DECLINED'
            ? 'Recovery was declined. You can still check for options if eligible.'
            : trackingMessage(value, ticket);
        renderTimeline(byId('visit-timeline'), currentStatus);
        byId('disruption-warning').hidden = !value.capacityReduced
            || ['COMPLETED', 'CANCELLED', 'ABORTED', 'FULFILLED', 'WITHDRAWN'].includes(currentStatus);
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
    const retry = retryAction(intent, () => flow.refresh());
    const cancelDialog = byId('cancel-dialog');
    const button = byId('cancel-submit');
    byId('cancel-dialog-back').addEventListener('click', () => cancelDialog.close());
    cancelDialog.addEventListener('close', () => button.focus());
    cancel.addEventListener('submit', event => {
        event.preventDefault();
        if (submitting || cancel.hidden || !cancel.reportValidity()) return;
        cancelDialog.showModal(); byId('cancel-dialog-confirm').focus();
    });
    byId('cancel-dialog-confirm').addEventListener('click', async () => {
        if (submitting || cancel.hidden) return;
        cancelDialog.close(); submitting = true;
        button.disabled = true;
        flow.invalidate();
        try {
            await intent.submit(endpoint + '/cancel', {});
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

function renderTimeline(list, status) {
    if (!list) return;
    const terminal = ['CANCELLED','EXPIRED','ABORTED','WITHDRAWN'].includes(status);
    if (terminal) {
        const item=document.createElement('li'); item.className='timeline-terminal'; item.textContent=friendlyStatus(status);
        list.replaceChildren(item); return;
    }
    const stages=['Booking confirmed','Arrival check-in',status === 'SKIPPED' ? 'Missed call — contact staff' : 'Waiting for service','Service'];
    const index = ({CONFIRMED:0,CLAIMED:1,WAITING:2,ABSENT:2,SKIPPED:2,CALLED:2,IN_SERVICE:3,COMPLETED:4,FULFILLED:4})[status] ?? 0;
    list.replaceChildren(...stages.map((label,position)=>{
        const item=document.createElement('li'); item.textContent=label;
        if(position<index)item.dataset.done='true'; if(position===index && index<stages.length)item.setAttribute('aria-current','step');
        return item;
    }));
    if(index===4){ const done=document.createElement('li');done.textContent='Complete';done.dataset.done='true';list.append(done); }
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

const policyLabels = {ARRIVAL_AWARE_FAIR:'Arrival-aware fair order',FIFO:'First in, first out',
    FIFO_COMPATIBLE:'Compatible first in, first out'};
const stateLabels = {OPEN:'Open',PAUSED:'Paused',CLOSED:'Closed',IDLE:'Available',CALLED:'Customer called',
    IN_SERVICE:'Service in progress',INTERRUPTED:'Service interrupted',COMPLETED:'Service complete'};
const readable = (value, labels) => labels[value] ?? (value ? value.toLowerCase().replaceAll('_',' ') : 'Unknown');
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
    if (byId('staff-credential-recovery')) staffCredentialRecovery();
    const form = byId('coordinate-form');
    const coordinate = form ? coordinateDispatch(form) : null;
    const flow = poll('/staff/dashboard', 5, value => {
        byId('policy').textContent = readable(value.policy, policyLabels);
        list.replaceChildren(...value.counters.map(counter => {
            const row = document.createElement('li');
            const link = document.createElement('a');
            link.href = path('/staff/counters/' + encoded(counter.id));
            link.textContent = counter.code;
            row.className='visit-card mb-2';
            row.append(link, ` · ${readable(counter.operational,stateLabels)} · ${readable(counter.occupancy,stateLabels)}`);
            const services=document.createElement('p'); services.className='mb-0';
            services.textContent='Compatible services: '+(counter.services || 'None configured'); row.append(services);
            return row;
        }));
        coordinate?.update(value.counters);
        if (!value.counters.length) {
            const row = document.createElement('li');
            row.textContent = 'No counters are assigned to your current staff permissions. Ask an administrator if you need counter access.';
            list.append(row);
        }
    }, (_, denied) => {
        coordinate?.update([]);
        if (denied) list.replaceChildren();
    });
    coordinate?.attach(flow);
    flow.refresh();
}

function staffCredentialRecovery() {
    const form = byId('staff-credential-recovery');
    const feedback = byId('recovery-feedback');
    const submit = byId('recovery-submit');
    const intent = new Intent();
    const retry = retryAction(intent, resolved, feedback);
    let privateGrants = null;
    function resolved(result) {
        intent.reset();
        byId('recovery-private-credential').value = '';
        form.reset();
        byId('recovery-secret').textContent = '';
        byId('recovery-secret').hidden = true;
        byId('recovery-clear').hidden = true;
        privateGrants = result.delivery?.grants ?? null;
        byId('recovery-delivery').hidden = !privateGrants?.length;
        say(privateGrants?.length ? 'Credential replaced. The presented credential is revoked. Reveal the new value only for secure handoff.'
            : 'The replacement committed, but encrypted delivery is unavailable now. The operation will not issue another credential on retry.', feedback);
    }
    form.addEventListener('submit', async event => {
        event.preventDefault();
        if (!form.reportValidity() || submit.disabled || intent.uncertain) return;
        submit.disabled = true;
        submit.setAttribute('aria-busy', 'true');
        say('Verifying the visit-bound credential and supervisor authority…', feedback);
        try {
            const result = await intent.submit('/staff/credentials/recovery', {
                targetKind: byId('recovery-target-kind').value,
                visitId: byId('recovery-visit-id').value.trim(),
                proofCredentialId: byId('recovery-credential-id').value.trim(),
                privateCredential: byId('recovery-private-credential').value,
                replacementScope: byId('recovery-scope').value,
                reason: byId('recovery-reason').value,
                customerRequested: byId('recovery-customer-requested').checked,
                confirmed: byId('recovery-confirmed').checked
            });
            if (result) resolved(result);
        } catch (error) {
            showError(error, feedback);
            retry();
        } finally {
            submit.disabled = false;
            submit.removeAttribute('aria-busy');
        }
    });
    byId('recovery-reveal').addEventListener('click', () => {
        if (!privateGrants?.length) return;
        byId('recovery-secret').textContent = privateGrants.map(grant => `${grant.scope}: ${grant.secret}`).join('\n');
        byId('recovery-secret').hidden = false;
        byId('recovery-clear').hidden = false;
    });
    byId('recovery-clear').addEventListener('click', () => {
        privateGrants = null;
        byId('recovery-secret').textContent = '';
        byId('recovery-secret').hidden = true;
        byId('recovery-clear').hidden = true;
        byId('recovery-delivery').hidden = true;
    });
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
            ['Configured policy',readable(value.policy,policyLabels)],['Compatible services',info.services],
            ['Operational state',readable(info.operational,stateLabels)],['Occupancy',readable(info.occupancy,stateLabels)],
            ['Display number',assignment?.displayNumber],['Service',assignment?.service],
            ['Last served display number',value.lastServed?.displayNumber],['Last served service',value.lastServed?.service],
            ['Last completed at',value.lastServed?.completedAt && format(value.lastServed.completedAt)],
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
    const feedback = byId('admin-feedback');
    let version = 0;
    let customerPolicyVersion=0;
    const customerFields=[['fullName','Full name'],['mobile','Mobile number'],['dateOfBirth','Date of birth'],
        ['gender','Gender'],['email','Email'],['address','Address'],['visitComments','Visit comments']];
    const policyFields=byId('customer-policy-fields');
    for(const [name,label] of customerFields) {
        const field=document.createElement('label');field.className='col-md-4';field.textContent=label+' ';
        const select=document.createElement('select');select.name=name;select.className='form-select';
        for(const value of ['HIDDEN','OPTIONAL','REQUIRED']) {
            const option=document.createElement('option');option.value=value;option.textContent=value;select.append(option);
        }
        field.append(select);policyFields.append(field);
    }
    let services = [];
    let counters = [];
    let staff = [];
    const updateStaffingRows = () => {
        const rows=Array.from(document.querySelectorAll('.admin-staffing-row'));
        rows.forEach(row=>{
            const select=row.querySelector('select[name="staffedCounterId"]'); const selected=select.value; select.replaceChildren();
            counters.forEach(counter=>{const option=document.createElement('option');option.value=counter.id;option.textContent=`${counter.label} (${counter.code})`;option.selected=counter.id===selected;select.append(option);});
            row.querySelector('button').disabled=rows.length===1;
        });
    };
    const addStaffingRow = () => {
        const row=document.createElement('div'); row.className='admin-staffing-row row g-2 align-items-end mb-2';
        const counterLabel=document.createElement('label'); counterLabel.className='col'; counterLabel.textContent='Counter';
        const counterSelect=document.createElement('select'); counterSelect.name='staffedCounterId'; counterSelect.required=true; counterSelect.className='form-select'; counterLabel.append(counterSelect);
        const startLabel=document.createElement('label'); startLabel.className='col'; startLabel.textContent='Staffed from';
        const starts=document.createElement('input'); starts.name='staffedStartsAt'; starts.type='datetime-local'; starts.required=true; starts.className='form-control'; startLabel.append(starts);
        const endLabel=document.createElement('label'); endLabel.className='col'; endLabel.textContent='Staffed through';
        const ends=document.createElement('input'); ends.name='staffedEndsAt'; ends.type='datetime-local'; ends.required=true; ends.className='form-control'; endLabel.append(ends);
        const remove=document.createElement('button'); remove.type='button'; remove.className='col-auto btn btn-outline-secondary'; remove.textContent='Remove interval'; remove.setAttribute('aria-label','Remove this staffed interval');
        remove.addEventListener('click',()=>{row.remove();updateStaffingRows();}); row.append(counterLabel,startLabel,endLabel,remove); byId('admin-staffing-intervals').append(row); updateStaffingRows();
    };
    byId('admin-add-staffing-interval')?.addEventListener('click',addStaffingRow);
    if (!document.querySelector('.admin-staffing-row')) addStaffingRow();
    const submitForm = (id, route, build, success, refresh = false) => {
        const form = byId(id);
        form?.addEventListener('submit', async event => {
            event.preventDefault(); const button = event.submitter || form.querySelector('button[type="submit"]'); if (!button) { say('This action is unavailable. Refresh and try again.', feedback, true); return; } button.disabled = true;
            try { const value = await request(route, build(new FormData(form)), crypto.randomUUID()); say(success(value), feedback); form.reset(); if (refresh) await loadConfig(); }
            catch (error) { showError(error, feedback); } finally { button.disabled = false; }
        });
    };
    const loadConfig = async () => {
        try {
            const capabilities=await request('/staff/admin/capabilities');
            const has=(...values)=>values.some(value=>capabilities.includes(value));
            const canManageProfile=has('BUSINESS_PROFILE_MANAGE'); const canManageBranding=has('PORTAL_BRANDING_MANAGE');
            const profile = canManageProfile||canManageBranding?await request('/staff/admin/profile'):null;
            const customerPolicy=canManageProfile?await request('/staff/admin/customer-policy'):null;
            const customerForm=byId('admin-customer-policy');customerForm.hidden=!canManageProfile;
            if(customerPolicy) {
                customerPolicyVersion=customerPolicy.version;
                for(const [name] of customerFields) customerForm.elements[name].value=customerPolicy[name];
                customerForm.elements.anonymousAssistedBooking.checked=customerPolicy.anonymousAssistedBooking;
                customerForm.elements.privacyNoticeVersion.value=customerPolicy.privacyNoticeVersion;
                customerForm.elements.retentionDays.value=customerPolicy.retentionDays;
            }
            if(profile){version = profile.version;const form = byId('admin-profile'); form.elements.name.value = profile.name;
                form.elements.name.disabled=!canManageProfile;form.elements.primaryColor.disabled=!canManageBranding;form.elements.accentColor.disabled=!canManageBranding;
                form.elements.primaryColor.value = profile.primaryColor || '#0F766E'; form.elements.accentColor.value = profile.accentColor || '#14243B';
                form.hidden=!(canManageProfile||canManageBranding);}
            services = has('SERVICES_MANAGE','SERVICE_DURATION_MANAGE')?await request('/staff/admin/services'):[];
            counters = has('COUNTERS_MANAGE','COUNTER_SERVICE_COMPATIBILITY_MANAGE')?await request('/staff/admin/counters'):[];
            staff = has('STAFF_ACCOUNTS_MANAGE')?await request('/staff/admin/staff'):[];
            if(has('SCHEDULING_POLICY_MANAGE')){const config=await request('/staff/admin/config');version=config.version;byId('admin-policy').elements.policy.value=config.policy;}
            const serviceList = byId('admin-service-list'); serviceList.replaceChildren();
            services.forEach(service => { const item=document.createElement('li'); item.textContent=`${service.label} (${service.code}) · ${service.durationMinutes} minutes · ${service.enabled?'enabled':'disabled'}`; serviceList.append(item); });
            const counterList = byId('admin-counter-list'); counterList.replaceChildren();
            counters.forEach(counter => { const item=document.createElement('li'); item.textContent=`${counter.label} (${counter.code}) · ${counter.compatibleServices?.length ? counter.compatibleServices.join(', ') : 'No compatible services'}`; counterList.append(item); });
            byId('admin-compatibility').textContent=counters.length?'Current counter-service relationships loaded. Changes below refresh this list.':'No counters are configured.';
            const staffList=byId('admin-staff-list'); staffList.replaceChildren();
            staff.forEach(member=>{const item=document.createElement('li');item.textContent=`${member.username} · ${member.roles.join(', ')} · ${member.enabled?'enabled':'disabled'}`;staffList.append(item);});
            for(const select of formSelects()) {
                const values=select.name==='counterId'?counters:select.name==='staffId'?staff:services; select.replaceChildren();
                values.forEach(row=>{const option=document.createElement('option');option.value=row.id;
                    option.textContent=select.name==='staffId'?`${row.username} · ${row.roles.join(', ')}`:`${row.label} (${row.code})`;
                    select.append(option);});
            }
            updateStaffingRows();
            byId('admin-service').hidden=!(has('SERVICES_MANAGE')&&has('SERVICE_DURATION_MANAGE'));
            byId('admin-service-edit').hidden=!(has('SERVICES_MANAGE')||has('SERVICE_DURATION_MANAGE'));
            byId('admin-service-edit').elements.label.disabled=!has('SERVICES_MANAGE');
            byId('admin-service-edit').elements.enabled.disabled=!has('SERVICES_MANAGE');
            byId('admin-service-edit').elements.durationMinutes.disabled=!has('SERVICE_DURATION_MANAGE');
            byId('admin-counter').hidden=!has('COUNTERS_MANAGE');
            byId('admin-link').hidden=!has('COUNTER_SERVICE_COMPATIBILITY_MANAGE');
            byId('admin-counter-edit').hidden=!(has('COUNTERS_MANAGE')||has('COUNTER_SERVICE_COMPATIBILITY_MANAGE'));
            const counterActions=byId('admin-counter-edit').elements.action;
            Array.from(counterActions.options).forEach(option=>{option.disabled=option.value==='RENAME'?!has('COUNTERS_MANAGE'):!has('COUNTER_SERVICE_COMPATIBILITY_MANAGE');});
            byId('admin-session').hidden=!(has('SESSIONS_MANAGE')&&has('COUNTERS_MANAGE')&&has('CAPACITY_MANAGE')&&has('BOOKING_MODE_MANAGE'));
            const modeSelect=byId('admin-session').elements.mode;
            Array.from(modeSelect.options).forEach(option=>{if(option.value==='TIME_WINDOW_BASED')option.disabled=!has('ARRIVAL_WINDOW_POLICY_MANAGE');});
            if(modeSelect.value==='TIME_WINDOW_BASED'&&!has('ARRIVAL_WINDOW_POLICY_MANAGE'))modeSelect.value='SEQUENCE_BASED';
            byId('admin-provision').hidden=!(has('STAFF_ACCOUNTS_MANAGE')&&has('STAFF_ROLE_ASSIGN'));
            const resetForm=byId('admin-password-reset');resetForm.hidden=!has('STAFF_ACCOUNTS_MANAGE');
            const resetSelect=resetForm.elements.staffId;resetSelect.replaceChildren();
            staff.filter(member=>member.enabled&&!member.roles.includes('ADMINISTRATOR')).forEach(member=>{
                const option=document.createElement('option');option.value=member.id;option.textContent=member.username;
                resetSelect.append(option);
            });
            byId('admin-staff-counter').hidden=!has('STAFF_ROLE_ASSIGN');
            byId('admin-delegation').hidden=!(has('STAFF_ROLE_ASSIGN')&&staff.length>0);
            byId('admin-report').hidden=!has('OPERATIONAL_REPORTS_VIEW');
            byId('admin-inventory').hidden=!has('CAPACITY_MANAGE');
            byId('admin-policy').hidden=!has('SCHEDULING_POLICY_MANAGE');
            byId('admin-audit-section').hidden=!has('TENANT_AUDIT_VIEW');
            if(has('TENANT_AUDIT_VIEW')) await loadAdminAudit();
        } catch(error) { showError(error,feedback); }
    };
    const formSelects = () => [byId('admin-link').elements.counterId,byId('admin-link').elements.serviceId,
        byId('admin-service-edit').elements.id,byId('admin-counter-edit').elements.counterId,byId('admin-counter-edit').elements.serviceId,
        byId('admin-session').elements.serviceId,
        byId('admin-staff-counter').elements.counterId,byId('admin-staff-counter').elements.staffId,
        byId('admin-delegation').elements.staffId];
    byId('admin-profile')?.addEventListener('submit',async event=>{event.preventDefault();const form=event.currentTarget;const f=new FormData(form);const button=form.querySelector('button[type="submit"]');button.disabled=true;try{
        await request('/staff/admin/profile',{name:form.elements.name.disabled?null:f.get('name'),primaryColor:form.elements.primaryColor.disabled?null:f.get('primaryColor'),accentColor:form.elements.accentColor.disabled?null:f.get('accentColor'),updateBranding:!form.elements.primaryColor.disabled,expectedVersion:version},crypto.randomUUID());
        say('Authorized profile settings saved.',feedback);await loadConfig();
    }catch(error){showError(error,feedback);}finally{button.disabled=false;}});
    byId('customer-demo-preset')?.addEventListener('click',()=>{
        const form=byId('admin-customer-policy');
        for(const [name] of customerFields)
            form.elements[name].value=['fullName','mobile','dateOfBirth','gender'].includes(name)?'REQUIRED':'OPTIONAL';
        say('Synthetic demo preset selected. Review the privacy notice version, then save.',feedback);
    });
    byId('admin-customer-policy')?.addEventListener('submit',async event=>{
        event.preventDefault();const form=event.currentTarget;const button=form.querySelector('button[type="submit"]');
        const input={expectedVersion:customerPolicyVersion,
            anonymousAssistedBooking:form.elements.anonymousAssistedBooking.checked,
            privacyNoticeVersion:form.elements.privacyNoticeVersion.value,
            retentionDays:Number(form.elements.retentionDays.value)};
        for(const [name] of customerFields) input[name]=form.elements[name].value;
        button.disabled=true;
        try {await request('/staff/admin/customer-policy',input,crypto.randomUUID());
            say('Customer information policy saved for future intake.',feedback);await loadConfig();
        }catch(error){showError(error,feedback);}finally{button.disabled=false;}
    });
    byId('admin-password-reset')?.addEventListener('submit',async event=>{
        event.preventDefault();const form=event.currentTarget;const data=new FormData(form);
        if(data.get('temporaryPassword')!==data.get('confirmPassword')) {
            say('Temporary passwords do not match.',feedback,true);return;
        }
        const button=form.querySelector('button[type="submit"]');button.disabled=true;
        try {await request(`/staff/admin/accounts/${encoded(data.get('staffId'))}/password-reset`,
            {temporaryPassword:data.get('temporaryPassword'),confirmPassword:data.get('confirmPassword')},crypto.randomUUID());
            form.elements.temporaryPassword.value='';form.elements.confirmPassword.value='';
            say('Temporary password set. Ask the staff member to log in and change it.',feedback);
        }catch(error){showError(error,feedback);}finally{button.disabled=false;}
    });
    submitForm('admin-service','/staff/admin/services', f=>({code:f.get('code'),label:f.get('label'),durationMinutes:Number(f.get('durationMinutes')),enabled:true,expectedVersion:version}),()=> 'Service saved.',true);
    submitForm('admin-service-edit','/staff/admin/services',f=>({id:f.get('id'),label:f.get('label')||null,durationMinutes:f.get('durationMinutes')?Number(f.get('durationMinutes')):null,enabled:f.get('enabled')===''?null:f.get('enabled')==='true',expectedVersion:version}),()=> 'Service updated.',true);
    submitForm('admin-counter','/staff/admin/counters', f=>({action:'CREATE',code:f.get('code'),label:f.get('label'),expectedVersion:version}),()=> 'Counter saved.',true);
    submitForm('admin-link','/staff/admin/counters', f=>({action:'LINK',counterId:f.get('counterId'),serviceId:f.get('serviceId'),expectedVersion:version}),()=> 'Compatibility saved.',true);
    submitForm('admin-counter-edit','/staff/admin/counters',f=>({action:f.get('action'),counterId:f.get('counterId'),label:f.get('action')==='RENAME'?f.get('label'):null,serviceId:f.get('action')==='UNLINK'?f.get('serviceId'):null,expectedVersion:version}),()=> 'Counter updated.',true);
    submitForm('admin-provision','/staff/admin/provision', f=>({username:f.get('username'),password:f.get('password'),role:f.get('role')}),()=> 'Staff account created. The password field was cleared.',true);
    byId('admin-staff-counter')?.addEventListener('submit',async event=>{event.preventDefault();const f=new FormData(event.currentTarget);try{
        await request(`/staff/admin/accounts/${encodeURIComponent(f.get('staffId'))}/access`,{action:'GRANT_COUNTER',reason:'COUNTER_AUTHORIZED',counterId:f.get('counterId')},crypto.randomUUID());say('Counter access assigned.',feedback);await loadConfig();
    }catch(error){showError(error,feedback);}});
    submitForm('admin-delegation','/staff/admin/permissions',f=>({staffId:f.get('staffId'),permission:f.get('permission'),grant:f.get('grant')==='true'}),()=> 'Delegated permission updated.',true);
    submitForm('admin-policy','/staff/admin/config',f=>({policy:f.get('policy'),expectedVersion:version}),()=> 'Scheduling policy updated for future configuration.',true);
    const loadAdminAudit=async()=>{try{const rows=await request('/staff/admin/audit');const list=byId('admin-audit-list');list.replaceChildren();rows.slice(0,20).forEach(row=>{const item=document.createElement('li');item.textContent=`${row.recordedAt} · ${row.action} · ${row.reason} · ${row.targetKind}`;list.append(item);});}catch(error){showError(error,feedback);}};
    byId('admin-audit-refresh')?.addEventListener('click',loadAdminAudit);
    byId('admin-session')?.addEventListener('submit',async event=>{event.preventDefault();const form=event.currentTarget;const f=new FormData(form);const button=form.querySelector('button[type="submit"]');button.disabled=true;try{
        const instant=name=>f.get(name)?new Date(f.get(name)).toISOString():null;const mode=f.get('mode');
        const staffedIntervals=Array.from(form.querySelectorAll('.admin-staffing-row')).map(row=>({
            counterId:row.querySelector('[name="staffedCounterId"]').value,
            startsAt:new Date(row.querySelector('[name="staffedStartsAt"]').value).toISOString(),
            endsAt:new Date(row.querySelector('[name="staffedEndsAt"]').value).toISOString()
        }));
        const counterIds=[...new Set(staffedIntervals.map(interval=>interval.counterId))];
        const payload={businessDate:f.get('businessDate'),opensAt:instant('opensAt'),scheduledEndAt:instant('scheduledEndAt'),graceSupportUntil:instant('graceSupportUntil'),
            reservationPercent:Number(f.get('reservationPercent')),walkInPercent:Number(f.get('walkInPercent')),bufferPercent:Number(f.get('bufferPercent')),counterIds,
            staffedIntervals,
            ordinaryCutoffAt:instant('ordinaryCutoffAt'),lateRecoveryCutoffAt:instant('lateRecoveryCutoffAt'),expectedVersion:version,
            services:[{serviceId:f.get('serviceId'),mode,arrivalWindowMinutes:mode==='TIME_WINDOW_BASED'?Number(f.get('arrivalWindowMinutes')):null,
                bookingCutoffMinutesBeforeSlot:mode==='TIME_WINDOW_BASED'?Number(f.get('bookingCutoffMinutesBeforeSlot')):null,
                sequenceBookingCutoff:mode==='SEQUENCE_BASED'?instant('sequenceBookingCutoff'):null,sequenceAdmissionCutoff:mode==='SEQUENCE_BASED'?instant('sequenceAdmissionCutoff'):null}]};
        const id=String(f.get('editSessionId')||'').trim();const result=await request(id?`/staff/admin/sessions/${encodeURIComponent(id)}`:'/staff/admin/sessions',payload,crypto.randomUUID());
        say(`Session saved with ${result.inventoryRows} inventory rows.`,feedback);form.reset();await loadConfig();
    }catch(error){showError(error,feedback);}finally{button.disabled=false;}});
    byId('admin-report')?.addEventListener('submit',async event=>{event.preventDefault();const f=new FormData(event.currentTarget);try{const result=await request(`/staff/admin/reports?from=${encodeURIComponent(f.get('from'))}&through=${encodeURIComponent(f.get('through'))}`);byId('admin-report-result').textContent=JSON.stringify(result,null,2);}catch(error){showError(error,feedback);}});
    byId('admin-inventory')?.addEventListener('submit',async event=>{event.preventDefault();const f=new FormData(event.currentTarget);try{const rows=await request(`/staff/admin/inventory?from=${encodeURIComponent(f.get('from'))}&through=${encodeURIComponent(f.get('through'))}`);const list=byId('admin-inventory-result');list.replaceChildren();rows.forEach(row=>{const item=document.createElement('li');const summary=document.createElement('span');summary.textContent=`${row.service} · ${row.mode}${row.arrivalWindowMinutes?` · ${row.arrivalWindowMinutes} minute window`:''} · ${row.usedUnits}/${row.unitCapacity}${row.suspended?' · suspended':''}`;item.append(summary);const edit=document.createElement('button');edit.type='button';edit.className='btn btn-sm btn-outline-secondary';edit.textContent=`Edit session ${row.sessionId}`;edit.addEventListener('click',()=>{byId('admin-session').elements.editSessionId.value=row.sessionId;byId('admin-session').scrollIntoView({behavior:'smooth',block:'start'});byId('admin-feedback').textContent='Enter the replacement schedule and staffing configuration. The server allows edits only before bookings or operational obligations exist.';});item.append(edit);const cap=document.createElement('input');cap.type='number';cap.min=String(row.usedUnits);cap.value=String(row.unitCapacity);cap.setAttribute('aria-label',`Capacity for ${row.service}`);item.append(cap);const suspended=document.createElement('input');suspended.type='checkbox';suspended.checked=row.suspended;suspended.setAttribute('aria-label',`Suspend ${row.service} inventory`);item.append(suspended);const save=document.createElement('button');save.type='button';save.className='btn btn-sm btn-outline-primary';save.textContent='Save capacity';save.addEventListener('click',async()=>{save.disabled=true;try{await request('/staff/admin/inventory',{inventoryId:row.inventoryId,unitCapacity:Number(cap.value),suspended:suspended.checked,expectedVersion:version},crypto.randomUUID());say('Inventory capacity updated.',feedback);await loadConfig();byId('admin-inventory').requestSubmit();}catch(error){showError(error,feedback);}finally{save.disabled=false;}});item.append(save);list.append(item);});}catch(error){showError(error,feedback);}});
    loadConfig();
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
                ,['Customer profiles eligible for erasure','customerProfilesForErasure'],
                ['Comments-only visits eligible for erasure','commentsOnlyVisitsForErasure']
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

addEventListener('pagehide', () => clearReceipt());
addEventListener('pageshow', event => {
    if (event.persisted && ['tracking','counter','counters','reception'].includes(page?.dataset.page)) location.reload();
});
if (page) ({
    home: customerHome, book: () => bookingSelection(false), access, tracking, 'my-visits': myVisits,
    reception, counters: counterList, counter, admin: administration
})[page.dataset.page]?.();

const enquiryForm = byId('public-enquiry-form');
enquiryForm?.addEventListener('submit', async event => {
    event.preventDefault();
    const feedback = byId('enquiry-feedback');
    const button = byId('enquiry-submit');
    if (!enquiryForm.reportValidity() || button.disabled) return;
    const values = new FormData(enquiryForm);
    const payload = {
        fullName: values.get('fullName'), businessName: values.get('businessName'),
        email: values.get('email'), industry: values.get('industry'), description: values.get('description'),
        contactNumber: values.get('contactNumber'), location: values.get('location'),
        dailyVisitors: values.get('dailyVisitors'), bookingPreference: values.get('bookingPreference'),
        consent: values.get('consent') === 'on', honeypot: values.get('website')
    };
    button.disabled = true;
    button.setAttribute('aria-busy', 'true');
    say('Submitting your enquiry…', feedback);
    try {
        const headers = {'Accept': 'application/json', 'Content-Type': 'application/json'};
        const csrfName = csrf('-header');
        if (csrfName && csrf('')) headers[csrfName] = csrf('');
        const response = await fetch(path(api('/public/enquiries')), {
            method: 'POST', headers, credentials: 'same-origin', cache: 'no-store', redirect: 'error',
            body: JSON.stringify(payload), signal: AbortSignal.timeout(12000)
        });
        if (!response.ok) throw new Error('not-accepted');
        say('Your enquiry has been submitted. Thank you for your interest in QueueNexus.', feedback);
        feedback.dataset.error = 'false';
        // Do not retain submitted personal details in the page after confirmed SMTP acceptance.
        enquiryForm.reset();
    } catch {
        say('We could not confirm submission. To avoid duplicate enquiries, please contact queuenexus30@gmail.com directly. Your entered details are still in this form.', feedback, true);
    } finally {
        button.disabled = false;
        button.removeAttribute('aria-busy');
    }
});

byId('client-login-form')?.addEventListener('submit', event => {
    event.preventDefault();
    const form = event.currentTarget;
    if (!form.reportValidity()) return;
    const slug = String(new FormData(form).get('slug') ?? '');
    if (!/^(?=.{3,63}$)[a-z0-9]+(?:-[a-z0-9]+)*$/.test(slug)) { byId('client-slug-feedback').textContent='Use the lowercase workspace slug supplied by your organization.'; return; }
    location.assign(path('/t/' + encodeURIComponent(slug) + '/staff/login'));
});
