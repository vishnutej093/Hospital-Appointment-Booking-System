document.addEventListener('DOMContentLoaded', async () => {
  await refreshCsrf();
  const form = document.getElementById('registerForm');
  const message = document.getElementById('message');
  form.addEventListener('submit', async event => {
    event.preventDefault();
    if (form.password.value !== form.confirmPassword.value) return showMessage(message, 'Passwords do not match');
    const button = form.querySelector('button[type="submit"]'); button.disabled = true;
    try {
      await api('/api/auth/register', { method:'POST', body:JSON.stringify({
        fullName:form.fullName.value.trim(), email:form.email.value.trim(),
        password:form.password.value, phone:form.phone.value.trim()
      }) });
      showMessage(message, 'Account created. You can now log in.', 'success');
      setTimeout(() => window.location.href = '/login.html', 900);
    } catch (error) { showMessage(message, error.message); }
    finally { button.disabled = false; }
  });
});
