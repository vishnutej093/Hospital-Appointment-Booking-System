document.addEventListener('DOMContentLoaded', async () => {
  const doctorId = new URLSearchParams(location.search).get('doctorId');
  const doctorTitle = document.getElementById('doctorTitle');
  const dateInput = document.getElementById('date');
  const slotsContainer = document.getElementById('slots');
  const form = document.getElementById('bookingForm');
  const message = document.getElementById('message');
  let selectedSlot = null;
  const today = new Date(); today.setMinutes(today.getMinutes() - today.getTimezoneOffset());
  dateInput.min = today.toISOString().slice(0,10);
  dateInput.value = dateInput.min;
  if (!doctorId) { showMessage(message, 'No doctor selected. Go back to the doctor directory.'); form.classList.add('hidden'); return; }
  try {
    const doctor = await api(`/api/doctors/${doctorId}`);
    doctorTitle.textContent = `${doctor.fullName} · ${doctor.department}`;
  } catch (error) { showMessage(message, error.message); return; }

  async function loadSlots() {
    selectedSlot = null;
    slotsContainer.innerHTML = '<div class="muted small-text">Loading available slots…</div>';
    try {
      const slots = await api(`/api/doctors/${doctorId}/slots?date=${dateInput.value}`);
      if (!slots.length) { slotsContainer.innerHTML = '<div class="empty">No slots available on this date. Try another date.</div>'; return; }
      slotsContainer.innerHTML = slots.map(slot => `<button type="button" class="slot" data-slot="${slot.id}">${slot.startTime.slice(0,5)}</button>`).join('');
      slotsContainer.querySelectorAll('.slot').forEach(button => button.addEventListener('click', () => {
        slotsContainer.querySelectorAll('.slot').forEach(item => item.classList.remove('selected'));
        button.classList.add('selected'); selectedSlot = Number(button.dataset.slot);
      }));
    } catch (error) { slotsContainer.innerHTML = `<div class="empty">${escapeHtml(error.message)}</div>`; }
  }
  dateInput.addEventListener('change', loadSlots);
  await loadSlots();

  form.addEventListener('submit', async event => {
    event.preventDefault();
    if (!selectedSlot) return showMessage(message, 'Please select an available time slot.');
    try {
      await api('/api/patient/appointments', { method:'POST', body:JSON.stringify({slotId:selectedSlot, reason:form.reason.value.trim()}) });
      showMessage(message, 'Appointment booked successfully. View it in your patient dashboard.', 'success');
      setTimeout(() => location.href = '/patient-dashboard.html', 1000);
    } catch (error) {
      if (error.status === 401) location.href = '/login.html';
      else showMessage(message, error.message);
    }
  });
});
