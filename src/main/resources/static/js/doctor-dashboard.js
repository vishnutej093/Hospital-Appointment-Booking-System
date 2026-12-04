document.addEventListener('DOMContentLoaded', async () => {
  const user = await requireRole('DOCTOR'); if (!user) return;
  document.getElementById('welcome').textContent = `Welcome, ${user.fullName}`;
  const message = document.getElementById('message');
  const body = document.getElementById('appointmentsBody');
  async function loadAppointments() {
    try {
      const items = await api('/api/doctor/appointments');
      document.getElementById('totalCount').textContent = items.length;
      document.getElementById('pendingCount').textContent = items.filter(a => a.status === 'PENDING').length;
      if (!items.length) { body.innerHTML = '<tr><td colspan="6" class="empty">No appointments assigned yet.</td></tr>'; return; }
      body.innerHTML = items.map(a => `<tr><td>#${a.id}</td><td>${escapeHtml(a.patientName)}<div class="muted small-text">${escapeHtml(a.reason || 'No reason provided')}</div></td><td>${formatDate(a.date)}</td><td>${a.startTime.slice(0,5)}</td><td><span class="status ${a.status}">${a.status}</span></td><td>${a.status === 'PENDING' ? `<div class="toolbar"><button class="btn small" data-status="CONFIRMED" data-id="${a.id}">Confirm</button><button class="btn danger small" data-status="REJECTED" data-id="${a.id}">Reject</button></div>` : '—'}</td></tr>`).join('');
      body.querySelectorAll('[data-status]').forEach(button => button.addEventListener('click', async () => {
        try { await api(`/api/doctor/appointments/${button.dataset.id}/status`, {method:'PATCH', body:JSON.stringify({status:button.dataset.status})}); showMessage(message, `Appointment ${button.dataset.status.toLowerCase()}.`, 'success'); await loadAppointments(); }
        catch (error) { showMessage(message, error.message); }
      }));
    } catch (error) { showMessage(message, error.message); }
  }

  const scheduleForm = document.getElementById('scheduleForm');
  scheduleForm.addEventListener('submit', async event => {
    event.preventDefault();
    try {
      await api('/api/doctor/schedules', {method:'POST', body:JSON.stringify({
        dayOfWeek:Number(scheduleForm.dayOfWeek.value), startTime:scheduleForm.startTime.value,
        endTime:scheduleForm.endTime.value, slotDurationMinutes:Number(scheduleForm.slotDurationMinutes.value)
      })});
      showMessage(message, 'Weekly schedule saved.', 'success');
      await loadSchedules();
    } catch (error) { showMessage(message, error.message); }
  });

  async function loadSchedules() {
    try {
      const items = await api('/api/doctor/schedules');
      document.getElementById('scheduleList').innerHTML = items.length ? items.map(s => `<div class="hero-stat"><span><strong>${s.dayName}</strong><div class="muted small-text">${s.startTime.slice(0,5)}–${s.endTime.slice(0,5)}</div></span><span class="tag">${s.slotDurationMinutes} min slots</span></div>`).join('') : '<p class="muted small-text">No schedule configured yet.</p>';
    } catch (error) { showMessage(message, error.message); }
  }

  const generateForm = document.getElementById('generateForm');
  const minDate = new Date(); minDate.setMinutes(minDate.getMinutes() - minDate.getTimezoneOffset());
  generateForm.date.min = minDate.toISOString().slice(0,10);
  generateForm.addEventListener('submit', async event => {
    event.preventDefault();
    try { const result = await api(`/api/doctor/slots/generate?date=${generateForm.date.value}`, {method:'POST'}); showMessage(message, result.message, 'success'); }
    catch (error) { showMessage(message, error.message); }
  });
  await Promise.all([loadAppointments(), loadSchedules()]);
});
