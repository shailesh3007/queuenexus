'use strict';
(() => {
  const form=document.getElementById('password-change');
  if(!form) return;
  const platform=form.dataset.realm==='platform';
  const base=document.querySelector('meta[name="qn-base"]')?.content||'/';
  const message=document.getElementById('password-message');
  const token=document.querySelector(platform?'meta[name="platform-csrf"]':'meta[name="qn-csrf"]')?.content;
  form.addEventListener('submit',async event=>{
    event.preventDefault();
    const data={currentPassword:form.elements.currentPassword.value,
      newPassword:form.elements.newPassword.value,
      confirmPassword:form.elements.confirmPassword.value};
    if(data.newPassword!==data.confirmPassword) { message.textContent='The new passwords do not match.';return; }
    message.textContent='Saving…';
    try {
      const response=await fetch(platform?'/platform/api/v1/account/password':base+'api/v1/staff/account/password',{
        method:'POST',credentials:'same-origin',headers:{'Content-Type':'application/json','X-CSRF-TOKEN':token},
        body:JSON.stringify(data)
      });
      if(!response.ok) { throw new Error(response.status===401?'Your session has expired. Sign in again.':response.status===403?'Password change was not authorized. Refresh and try again.':response.status===429?'Too many attempts. Wait before retrying.':'Password change was not saved. Check the passwords and try again.'); }
      form.reset();
      location.assign(platform?'/platform/login':base+'staff/login?logout');
    } catch(error) { message.textContent=error.message||'Password change was not saved.'; }
  });
  form.querySelector('button[type=submit]').disabled=false;
})();
