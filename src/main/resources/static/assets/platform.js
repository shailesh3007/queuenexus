'use strict';
(() => {
  const token = document.querySelector('meta[name="platform-csrf"]').content;
  const message = document.getElementById('platform-message');
  const keys = new Map();
  async function request(path, body, action, sensitive = false) {
    const headers = { 'Accept': 'application/json' };
    const options = { headers, credentials: 'same-origin' };
    if (body !== undefined) {
      const payload = JSON.stringify(body);
      const prior = keys.get(action);
      if (prior && !sensitive && prior.payload !== payload) throw new Error('Retry the previous request before changing its details.');
      const entry = prior || { payload: sensitive ? null : payload, key: crypto.randomUUID() };
      keys.set(action, entry);
      headers['Content-Type'] = 'application/json'; headers['X-CSRF-TOKEN'] = token; headers['Idempotency-Key'] = entry.key;
      options.method = 'POST'; options.body = payload;
    }
    const result = await fetch(path, options);
    const data = await result.json().catch(() => ({}));
    if (!result.ok) {
      if (body !== undefined && result.status >= 400 && result.status < 500 && result.status !== 429) keys.delete(action);
      throw new Error(data.detail || `Request unavailable (${result.status}).`);
    }
    if (body !== undefined) keys.delete(action);
    return data;
  }
  async function refresh() {
    const [clients, audit] = await Promise.all([request('/platform/api/v1/clients'),request('/platform/api/v1/audit')]);
    const list = document.getElementById('clients'); list.replaceChildren();
    clients.forEach(c => { const item = document.createElement('li'); item.textContent = `${c.name} — ${c.slug} — ${c.lifecycle} / ${c.entitlement} — ${c.id}`; list.append(item); });
    if (!clients.length) { const item=document.createElement('li'); item.textContent='No clients yet.'; list.append(item); }
    const log=document.getElementById('audit'); log.replaceChildren();
    audit.forEach(a => { const item=document.createElement('li'); item.textContent=`${a.recordedAt} — ${a.action} — ${a.reason}`; log.append(item); });
    if (!audit.length) { const item=document.createElement('li'); item.textContent='No platform audit activity yet.'; log.append(item); }
    message.textContent='Client information loaded.';
  }
  async function perform(action, fn) { try { message.textContent='Working…'; await fn(); await refresh(); message.textContent='Change saved.'; } catch (e) { message.textContent=e.message || 'Request unavailable. Try again.'; } }
  document.getElementById('refresh').addEventListener('click', () => perform('refresh', refresh));
  document.getElementById('create-client').addEventListener('submit', e => { e.preventDefault(); const data=Object.fromEntries(new FormData(e.currentTarget)); perform('create',()=>request('/platform/api/v1/clients',data,'create')); });
  document.getElementById('create-admin').addEventListener('submit', e => { e.preventDefault(); const form=e.currentTarget, data=new FormData(form); const body={username:data.get('username'),password:data.get('password'),permissions:data.getAll('permissions')}; if(confirm('Create the initial client administrator with the selected permissions?')) perform('admin',async()=>{await request(clientPath('admin'),body,'admin',true);form.reset();}); });
  function clientPath(suffix) { const id=document.getElementById('client-id').value.trim(); if(!/^[0-9a-f-]{36}$/i.test(id)) throw new Error('Enter a valid client ID.'); return `/platform/api/v1/clients/${id}/${suffix}`; }
  document.getElementById('entitlement').addEventListener('click',()=>{ if(confirm('Change this client’s entitlement?')) perform('entitlement',()=>request(clientPath('entitlement'),{state:document.getElementById('state').value},'entitlement')); });
  document.getElementById('lifecycle').addEventListener('click',()=>{ if(confirm('Change this client’s lifecycle state?')) perform('lifecycle',()=>request(clientPath('lifecycle'),{state:document.getElementById('state').value},'lifecycle')); });
  document.getElementById('load-ceiling').addEventListener('click',()=>perform('ceiling-read',async()=>{ const value=await request(clientPath('ceiling')); document.getElementById('ceiling').value=value.permissions.join(', '); }));
  document.getElementById('change-ceiling').addEventListener('click',()=>perform('ceiling',()=>{if(!confirm('Replace the client permission ceiling? Revoked grants take effect immediately.')) return; const permissions=document.getElementById('ceiling').value.split(',').map(s=>s.trim()).filter(Boolean); return request(clientPath('ceiling'),{permissions},'ceiling');}));
  refresh().catch(e=>{message.textContent=e.message || 'Unable to load clients.';});
})();
