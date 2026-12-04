document.addEventListener('DOMContentLoaded', async () => {
  const user = await requireRole('PATIENT'); if (!user) return;
  document.getElementById('welcome').textContent = `Welcome, ${user.fullName}`;
  const body = document.getElementById('appointmentsBody');
  const message = document.getElementById('message');
  async function load() {
    try {
      const items = await api('/api/patient/appointments');
      document.getElementById('totalCount').textContent = items.length;
      document.getElementById('upcomingCount').textContent = items.filter(a => ['PENDING','CONFIRMED'].includes(a.status) && a.date >= new Date().toISOString().slice(0,10)).length;
      if (!items.length) { body.innerHTML = '<tr><td colspan="6" class="empty">No appointments yet. Browse doctors to book your first visit.</td></tr>'; return; }
      body.innerHTML = items.map(a => `<tr><td>#${a.id}</td><td><strong>${escapeHtml(a.doctorName)}</strong><div class="muted small-text">${escapeHtml(a.department)}</div></td><td>${formatDate(a.date)}</td><td>${a.startTime.slice(0,5)}</td><td><span class="status ${a.status}">${a.status}</span></td><td>${['PENDING','CONFIRMED'].includes(a.status) && a.date >= new Date().toISOString().slice(0,10) ? `<button class="btn danger small" data-cancel="${a.id}">Cancel</button>` : '—'}</td></tr>`).join('');
      body.querySelectorAll('[data-cancel]').forEach(button => button.addEventListener('click', async () => {
        if (!confirm('Cancel this appointment?')) return;
        try { await api(`/api/patient/appointments/${button.dataset.cancel}/cancel`, {method:'PATCH'}); showMessage(message, 'Appointment cancelled.', 'success'); await load(); }
        catch (error) { showMessage(message, error.message); }
      }));
    } catch (error) { showMessage(message, error.message); }
  }
  await load();
});
