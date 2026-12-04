document.addEventListener('DOMContentLoaded', async () => {
  const grid = document.getElementById('doctorGrid');
  const department = document.getElementById('departmentFilter');
  const message = document.getElementById('message');
  try {
    const departments = await api('/api/departments');
    department.innerHTML = '<option value="">All departments</option>' + departments.map(d => `<option value="${d.id}">${escapeHtml(d.name)}</option>`).join('');
  } catch (error) { showMessage(message, error.message); }

  async function loadDoctors() {
    grid.innerHTML = '<div class="empty">Loading doctors…</div>';
    try {
      const query = department.value ? `?departmentId=${encodeURIComponent(department.value)}` : '';
      const doctors = await api('/api/doctors' + query);
      if (!doctors.length) { grid.innerHTML = '<div class="empty">No doctors found for this department.</div>'; return; }
      grid.innerHTML = doctors.map(d => `<article class="card doctor-card">
        <div class="avatar">${escapeHtml(d.fullName.split(' ').filter(Boolean).slice(-1)[0]?.[0] || 'D')}</div>
        <div><span class="tag">${escapeHtml(d.department)}</span><h3 style="margin-top:12px">${escapeHtml(d.fullName)}</h3>
        <div class="small-text muted">${escapeHtml(d.qualification)} · ${d.experienceYears} years experience</div></div>
        <p class="small-text">${escapeHtml(d.bio || 'Available for consultations.')}</p>
        <div class="toolbar" style="justify-content:space-between;margin-top:auto"><strong>₹${Number(d.consultationFee).toFixed(0)} <span class="muted small-text">/ visit</span></strong>
        <a class="btn small" href="/booking.html?doctorId=${d.id}">Book appointment</a></div>
      </article>`).join('');
    } catch (error) { grid.innerHTML = `<div class="empty">${escapeHtml(error.message)}</div>`; }
  }
  department.addEventListener('change', loadDoctors);
  await loadDoctors();
});
