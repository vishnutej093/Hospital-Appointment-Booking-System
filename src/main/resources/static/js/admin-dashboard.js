document.addEventListener('DOMContentLoaded', async () => {
  const user = await requireRole('ADMIN'); if (!user) return;
  document.getElementById('welcome').textContent = `Welcome, ${user.fullName}`;
  const message = document.getElementById('message');
  const departmentSelect = document.getElementById('doctorDepartment');
  async function loadDepartments() {
    const departments = await api('/api/departments');
    departmentSelect.innerHTML = departments.map(d => `<option value="${d.id}">${escapeHtml(d.name)}</option>`).join('');
    document.getElementById('departmentList').innerHTML = departments.map(d => `<span class="tag">${escapeHtml(d.name)}</span>`).join(' ');
  }
  document.getElementById('departmentForm').addEventListener('submit', async event => {
    event.preventDefault(); const form = event.currentTarget;
    try { await api('/api/admin/departments', {method:'POST', body:JSON.stringify({name:form.name.value.trim(), description:form.description.value.trim()})}); form.reset(); showMessage(message, 'Department created.', 'success'); await loadDepartments(); }
    catch (error) { showMessage(message, error.message); }
  });
  document.getElementById('doctorForm').addEventListener('submit', async event => {
    event.preventDefault(); const form = event.currentTarget;
    try {
      await api('/api/admin/doctors', {method:'POST', body:JSON.stringify({
        fullName:form.fullName.value.trim(), email:form.email.value.trim(), password:form.password.value,
        phone:form.phone.value.trim(), departmentId:Number(form.departmentId.value), qualification:form.qualification.value.trim(),
        experienceYears:Number(form.experienceYears.value), consultationFee:Number(form.consultationFee.value), bio:form.bio.value.trim()
      })}); form.reset(); showMessage(message, 'Doctor account created. Share the login details securely.', 'success'); await loadDoctors();
    } catch (error) { showMessage(message, error.message); }
  });
  async function loadDoctors() {
    const doctors = await api('/api/admin/doctors');
    document.getElementById('doctorCount').textContent = doctors.length;
    document.getElementById('doctorList').innerHTML = doctors.map(d => `<div class="hero-stat"><span><strong>${escapeHtml(d.fullName)}</strong><div class="muted small-text">${escapeHtml(d.department)} · ${escapeHtml(d.email)}</div></span><span class="muted small-text">₹${Number(d.consultationFee).toFixed(0)}</span></div>`).join('') || '<p class="muted">No doctors added.</p>';
  }
  async function loadAppointments() {
    const items = await api('/api/admin/appointments');
    document.getElementById('appointmentCount').textContent = items.length;
    document.getElementById('appointmentsBody').innerHTML = items.length ? items.map(a => `<tr><td>#${a.id}</td><td>${escapeHtml(a.patientName)}</td><td>${escapeHtml(a.doctorName)}</td><td>${formatDate(a.date)} · ${a.startTime.slice(0,5)}</td><td><span class="status ${a.status}">${a.status}</span></td></tr>`).join('') : '<tr><td colspan="5" class="empty">No appointments yet.</td></tr>';
  }
  try { await loadDepartments(); await Promise.all([loadDoctors(), loadAppointments()]); }
  catch (error) { showMessage(message, error.message); }
});
