document.addEventListener('DOMContentLoaded', async () => {
  await refreshCsrf();
  const form = document.getElementById('loginForm');
  const message = document.getElementById('message');
  form.addEventListener('submit', async event => {
    event.preventDefault();
    const button = form.querySelector('button[type="submit"]'); button.disabled = true;
    try {
      const user = await api('/api/auth/login', { method:'POST', body:JSON.stringify({
        email:form.email.value.trim(), password:form.password.value
      }) });
      window.location.href = roleHome(user.role);
    } catch (error) { showMessage(message, error.message); }
    finally { button.disabled = false; }
  });
});
