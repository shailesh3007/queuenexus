'use strict';
(() => {
  const token = document.querySelector('meta[name="platform-csrf"]')?.content;
  const message = document.getElementById('platform-message');
  if (!token || !message) return;
  const keys = new Map();
  const byId = id => document.getElementById(id);
  const selector = byId('client-id');
  const groups = [
    ['Business and portal', [
      ['BUSINESS_PROFILE_MANAGE', 'Business profile'], ['PORTAL_BRANDING_MANAGE', 'Portal branding'],
      ['SERVICES_MANAGE', 'Services'], ['SERVICE_DURATION_MANAGE', 'Service duration']]],
    ['Sessions and capacity', [
      ['SESSIONS_MANAGE', 'Operating sessions'], ['ARRIVAL_WINDOW_POLICY_MANAGE', 'Arrival windows'],
      ['BOOKING_MODE_MANAGE', 'Booking modes'], ['CAPACITY_MANAGE', 'Capacity'],
      ['COUNTERS_MANAGE', 'Counters'], ['COUNTER_SERVICE_COMPATIBILITY_MANAGE', 'Counter compatibility'],
      ['SCHEDULING_POLICY_MANAGE', 'Scheduling policy']]],
    ['People and oversight', [
      ['STAFF_ACCOUNTS_MANAGE', 'Staff accounts'], ['STAFF_ROLE_ASSIGN', 'Staff roles and delegation'],
      ['OPERATIONAL_REPORTS_VIEW', 'Operational reports'], ['TENANT_AUDIT_VIEW', 'Tenant audit']]]
  ];
  const allCodes = groups.flatMap(([, entries]) => entries.map(([code]) => code));
  function renderPermissions(container, name) {
    for (const [title, entries] of groups) {
      const fieldset = document.createElement('fieldset'); fieldset.className = 'permission-fieldset';
      const legend = document.createElement('legend'); legend.className = 'h6'; legend.textContent = title;
      fieldset.append(legend);
      for (const [code, label] of entries) {
        const item = document.createElement('label'); item.className = 'permission-option';
        const input = document.createElement('input'); input.type = 'checkbox'; input.name = name; input.value = code;
        const caption = document.createElement('span'); caption.textContent = label;
        item.append(input, caption); fieldset.append(item);
      }
      container.append(fieldset);
    }
  }
  renderPermissions(byId('ceiling-options'), 'ceilingPermission');
  renderPermissions(byId('initial-permission-options'), 'permissions');
  const ceilingInputs = () => [...byId('ceiling-options').querySelectorAll('input[type=checkbox]')];
  byId('ceiling-select-all').addEventListener('click', () => ceilingInputs().forEach(input => { input.checked = true; }));
  byId('ceiling-clear-all').addEventListener('click', () => ceilingInputs().forEach(input => { input.checked = false; }));

  async function request(path, body, action, sensitive = false) {
    const headers = {'Accept': 'application/json'};
    const options = {headers, credentials: 'same-origin', cache: 'no-store', redirect: 'error'};
    if (body !== undefined) {
      const payload = JSON.stringify(body);
      const prior = keys.get(action);
      if (prior && !sensitive && prior.payload !== payload) throw new Error('Retry the previous request before changing its details.');
      const entry = prior || {payload: sensitive ? null : payload, key: crypto.randomUUID()};
      keys.set(action, entry);
      headers['Content-Type'] = 'application/json'; headers['X-CSRF-TOKEN'] = token; headers['Idempotency-Key'] = entry.key;
      options.method = 'POST'; options.body = payload;
    }
    let result;
    try { result = await fetch(path, options); }
    catch { throw new Error('Connection unavailable. Check your connection and retry the same action.'); }
    const data = await result.json().catch(() => ({}));
    if (!result.ok) {
      if (body !== undefined && result.status >= 400 && result.status < 500 && result.status !== 429) keys.delete(action);
      const exact = result.status === 409 && data.code === 'INVALID_STATE_TRANSITION' ? ({
        'An enabled client administrator is required.': 'Create an enabled client administrator before activating this client.',
        'Suspend the client first.': 'Suspend this client before making its entitlement inactive.',
        'Client setup is unavailable.': 'Initial administrator setup is available only while the client is a draft.',
        'An initial administrator already exists.': 'This client already has an initial administrator.'
      })[data.detail] : undefined;
      const safe = {VALIDATION_FAILED: 'Check the selected client and fields, then retry.', ACCESS_DENIED: 'Your current platform permissions do not allow this action.', RESOURCE_NOT_FOUND: 'That client or resource is unavailable.', IDEMPOTENCY_KEY_CONFLICT: 'A previous request used these details differently. Refresh before retrying.', RATE_LIMIT_EXCEEDED: 'Too many attempts. Wait before retrying.'};
      const createFields = {'Invalid client code.': ['code','Enter a valid client code.'], 'Invalid business name.': ['name','Enter a business name of at most 100 characters.'], 'Invalid workspace slug.': ['slug','Use a valid lowercase workspace slug.'], 'Invalid business timezone.': ['zone','Enter a valid timezone such as Asia/Kolkata.'], 'Invalid scheduling policy.': ['policy','Choose a supported scheduling policy.']};
      const field = action === 'create' && data.code === 'VALIDATION_FAILED' ? createFields[data.detail] : null;
      const error = new Error(field ? field[1] : (action === 'create' && data.code === 'VALIDATION_FAILED' ? 'Check the business details and try again.' : exact || safe[data.code] || (result.status === 401 ? 'Your session expired. Sign in again.' : `Request unavailable (${result.status}). Refresh and try again.`)));
      if (field) error.field = field[0];
      throw error;
    }
    if (body !== undefined) keys.delete(action);
    return data;
  }
  function clientPath(suffix) {
    const id = selector.value.trim();
    if (!/^[0-9a-f-]{36}$/i.test(id)) throw new Error('Select a client first.');
    return `/platform/api/v1/clients/${id}/${suffix}`;
  }
  function selectedContext() {
    const text = selector.selectedOptions[0]?.textContent;
    byId('selected-client').textContent = selector.value ? `Selected: ${text}` : 'No client selected.';
  }
  selector.addEventListener('change', selectedContext);
  async function refresh() {
    const [clients, audit] = await Promise.all([request('/platform/api/v1/clients'), request('/platform/api/v1/audit')]);
    const list = byId('clients'); list.replaceChildren();
    const selected = selector.value; selector.replaceChildren(new Option('Select an authorized client', ''));
    for (const c of clients) {
      const item = document.createElement('li'); item.className = 'client-row';
      const name = document.createElement('strong'); name.textContent = c.name;
      const meta = document.createElement('span'); meta.textContent = `${c.slug} · ${c.code}`;
      const state = document.createElement('span'); state.className = 'status-chip'; state.dataset.status = c.lifecycle; state.textContent = `${c.lifecycle} / ${c.entitlement}`;
      item.append(name, meta, state); list.append(item);
      selector.add(new Option(`${c.name} (${c.slug}) · ${c.lifecycle} / ${c.entitlement}`, c.id));
    }
    if ([...selector.options].some(option => option.value === selected)) selector.value = selected;
    selectedContext();
    if (!clients.length) { const item = document.createElement('li'); item.textContent = 'No clients yet. Create a draft client to begin.'; list.append(item); }
    const log = byId('audit'); log.replaceChildren();
    for (const a of audit) { const item = document.createElement('li'); item.textContent = `${a.recordedAt} — ${a.action} — ${a.reason}`; log.append(item); }
    if (!audit.length) { const item = document.createElement('li'); item.textContent = 'No platform audit activity yet.'; log.append(item); }
    message.textContent = 'Client information loaded.';
  }
  async function perform(action, fn, feedback = message) {
    feedback.textContent = 'Working…'; feedback.dataset.error = 'false';
    try {
      const value = await fn();
      if (value === false) { feedback.textContent = ''; return; }
      if (!['refresh', 'ceiling-read', 'featured-load'].includes(action)) await refresh();
      if (action === 'create' && value?.id) { selector.value = value.id; selectedContext(); }
      if (action.startsWith('featured-')) showFeatured(value);
      else feedback.textContent = ({refresh: 'Client information refreshed.', 'ceiling-read': 'Current ceiling loaded.'})[action] || 'Change saved.';
      message.textContent = feedback.textContent; message.dataset.error = 'false';
    } catch (error) {
      feedback.textContent = error.message || 'Request unavailable. Try again.';
      feedback.dataset.error = 'true'; message.textContent = feedback.textContent; message.dataset.error = 'true';
    }
  }
  byId('refresh').addEventListener('click', () => perform('refresh', refresh));
  let creating = false;
  byId('create-client').addEventListener('submit', async event => {
    event.preventDefault(); if (creating) return;
    const form = event.currentTarget;
    form.querySelectorAll('.create-field-error').forEach(node => node.remove());
    for (const field of ['code','name','slug','zone','policy']) { form.elements[field].removeAttribute('aria-invalid'); form.elements[field].removeAttribute('aria-describedby'); }
    const data = Object.fromEntries(new FormData(form));
    data.zone = data.zone.trim();
    form.elements.zone.value = data.zone;
    creating = true;
    try { await perform('create', async () => {
      try { return await request('/platform/api/v1/clients', data, 'create'); }
      catch (error) {
        if (error.field && form.elements[error.field]) {
          const input = form.elements[error.field];
          const note = document.createElement('span'); note.className = 'create-field-error form-text'; note.id = `create-${error.field}-error`; note.textContent = error.message;
          input.setAttribute('aria-invalid', 'true'); input.setAttribute('aria-describedby', note.id); input.insertAdjacentElement('afterend', note);
        }
        throw error;
      }
    }, byId('create-client-feedback')); }
    finally { creating = false; }
  });
  byId('create-admin').addEventListener('submit', event => {
    event.preventDefault(); const form = event.currentTarget; const data = new FormData(form);
    const body = {username: data.get('username'), password: data.get('password'), permissions: data.getAll('permissions')};
    if (!confirm('Create the initial client administrator with the selected permissions?')) return;
    perform('admin', async () => { const value = await request(clientPath('admin'), body, 'admin', true); form.reset(); return value; }, byId('create-admin-feedback'));
  });
  function showFeatured(value) {
    byId('featured-state').textContent = `Publication: ${value.state}. Consent recorded: ${value.consentRecorded ? 'yes' : 'no'}.`;
    for (const name of ['industry', 'description', 'website', 'displayOrder']) byId('featured-form').elements[name].value = value[name] ?? '';
  }
  byId('featured-load').addEventListener('click', () => perform('featured-load', () => request(clientPath('featured')), byId('featured-state')));
  byId('featured-form').addEventListener('submit', event => {
    event.preventDefault(); const data = new FormData(event.currentTarget);
    if (!confirm('Publish the consented public business profile for this client?')) return;
    perform('featured-publish', () => request(clientPath('featured'), {
      publish: true, withdrawConsent: false, industry: data.get('industry'), description: data.get('description'),
      website: data.get('website') || null, consentReference: data.get('consentReference'),
      consentAt: new Date(data.get('consentAt')).toISOString(), displayOrder: Number(data.get('displayOrder'))
    }, 'featured-publish'), byId('featured-state'));
  });
  for (const [id, withdraw] of [['featured-unpublish', false], ['featured-withdraw', true]]) {
    byId(id).addEventListener('click', () => {
      if (!confirm(withdraw ? 'Withdraw recorded consent and unpublish?' : 'Unpublish this client?')) return;
      perform(id, () => request(clientPath('featured'), {
        publish: false, withdrawConsent: withdraw, industry: null, description: null, website: null,
        consentReference: null, consentAt: null, displayOrder: null
      }, id), byId('featured-state'));
    });
  }
  byId('entitlement').addEventListener('click', () => {
    if (!confirm('Change this client’s entitlement?')) return;
    perform('entitlement', () => request(clientPath('entitlement'), {state: byId('entitlement-state').value}, 'entitlement'), byId('entitlement-feedback'));
  });
  byId('lifecycle').addEventListener('click', () => {
    if (!confirm('Change this client’s lifecycle state?')) return;
    perform('lifecycle', () => request(clientPath('lifecycle'), {state: byId('lifecycle-state').value}, 'lifecycle'), byId('lifecycle-feedback'));
  });
  byId('load-ceiling').addEventListener('click', () => perform('ceiling-read', async () => {
    const value = await request(clientPath('ceiling'));
    for (const input of ceilingInputs()) input.checked = value.permissions.includes(input.value);
  }, byId('ceiling-feedback')));
  byId('change-ceiling').addEventListener('click', () => {
    if (!confirm('Replace this client’s permission ceiling? Revoked grants take effect immediately.')) return;
    const permissions = ceilingInputs().filter(input => input.checked).map(input => input.value);
    perform('ceiling', () => request(clientPath('ceiling'), {permissions}, 'ceiling'), byId('ceiling-feedback'));
  });
  if (allCodes.length !== 15) throw new Error('Permission control configuration is incomplete.');
  refresh().catch(() => { message.textContent = 'Unable to load clients. Check your connection and refresh.'; message.dataset.error = 'true'; });
})();
