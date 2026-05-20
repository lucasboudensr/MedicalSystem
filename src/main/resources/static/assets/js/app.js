const api = {
  specialties: "/api/specialties",
  patients: "/api/patients",
  doctors: "/api/doctors",
  appointments: "/api/appointments"
};

const state = {
  specialties: [],
  patients: [],
  doctors: [],
  appointments: [],
  view: "dashboard"
};

const viewTitles = {
  dashboard: ["Operacao", "Painel"],
  appointments: ["Agenda", "Consultas"],
  patients: ["Cadastro", "Pacientes"],
  doctors: ["Cadastro", "Medicos"],
  specialties: ["Cadastro", "Especialidades"]
};

document.addEventListener("DOMContentLoaded", () => {
  bindNavigation();
  bindForms();
  bindSearch();
  document.getElementById("refresh-button").addEventListener("click", loadAll);
  loadAll();
});

function bindNavigation() {
  document.querySelectorAll(".nav-item").forEach((button) => {
    button.addEventListener("click", () => {
      state.view = button.dataset.view;
      document.querySelectorAll(".nav-item").forEach((item) => item.classList.remove("active"));
      button.classList.add("active");
      document.querySelectorAll(".view").forEach((view) => view.classList.remove("active"));
      document.getElementById(`${state.view}-view`).classList.add("active");
      document.getElementById("view-eyebrow").textContent = viewTitles[state.view][0];
      document.getElementById("view-title").textContent = viewTitles[state.view][1];
    });
  });
}

function bindForms() {
  document.getElementById("specialty-form").addEventListener("submit", saveSpecialty);
  document.getElementById("patient-form").addEventListener("submit", savePatient);
  document.getElementById("doctor-form").addEventListener("submit", saveDoctor);
  document.getElementById("appointment-form").addEventListener("submit", saveAppointment);

  document.getElementById("specialty-clear").addEventListener("click", clearSpecialtyForm);
  document.getElementById("patient-clear").addEventListener("click", clearPatientForm);
  document.getElementById("doctor-clear").addEventListener("click", clearDoctorForm);
  document.getElementById("appointment-clear").addEventListener("click", clearAppointmentForm);
}

function bindSearch() {
  ["specialty", "patient", "doctor", "appointment"].forEach((scope) => {
    document.getElementById(`${scope}-search`).addEventListener("input", renderAll);
  });
}

async function loadAll() {
  try {
    const [specialties, patients, doctors, appointments] = await Promise.all([
      request(api.specialties),
      request(api.patients),
      request(api.doctors),
      request(api.appointments)
    ]);

    state.specialties = specialties;
    state.patients = patients;
    state.doctors = doctors;
    state.appointments = appointments;

    setApiState(true);
    renderAll();
  } catch (error) {
    setApiState(false);
    showToast(error.message, true);
  }
}

async function request(url, options = {}) {
  const response = await fetch(url, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    },
    ...options
  });

  if (!response.ok) {
    throw new Error(await readError(response));
  }

  if (response.status === 204) {
    return null;
  }

  return response.json();
}

async function readError(response) {
  try {
    const body = await response.json();
    if (body.fields) {
      return Object.entries(body.fields)
        .map(([field, message]) => `${field}: ${message}`)
        .join("; ");
    }
    return body.detail || "Operacao nao concluida.";
  } catch {
    return "Operacao nao concluida.";
  }
}

function renderAll() {
  renderMetrics();
  renderSelects();
  renderSpecialties();
  renderPatients();
  renderDoctors();
  renderAppointments();
  renderDashboardAppointments();
}

function renderMetrics() {
  document.getElementById("metric-appointments").textContent = state.appointments.length;
  document.getElementById("metric-patients").textContent = state.patients.length;
  document.getElementById("metric-doctors").textContent = state.doctors.length;
  document.getElementById("metric-specialties").textContent = state.specialties.length;
}

function renderSelects() {
  fillSelect("doctor-specialty", state.specialties, "Selecione", (item) => item.name);
  fillSelect("appointment-patient", state.patients, "Selecione", (item) => item.name);
  fillSelect("appointment-doctor", state.doctors, "Selecione", (item) => `${item.name} - ${item.specialty?.name || ""}`);
}

function fillSelect(id, items, placeholder, labelFactory) {
  const select = document.getElementById(id);
  const currentValue = select.value;
  select.innerHTML = `<option value="">${placeholder}</option>`;

  items.forEach((item) => {
    const option = document.createElement("option");
    option.value = item.id;
    option.textContent = labelFactory(item);
    select.appendChild(option);
  });

  if ([...select.options].some((option) => option.value === currentValue)) {
    select.value = currentValue;
  }
}

function renderSpecialties() {
  const rows = filterItems(state.specialties, "specialty-search", (item) => item.name)
    .map((specialty) => `
      <tr>
        <td>${escapeHtml(specialty.name)}</td>
        <td>
          <div class="row-actions">
            <button class="row-button" type="button" onclick="editSpecialty(${specialty.id})">Editar</button>
            <button class="row-button danger" type="button" onclick="deleteItem('specialties', ${specialty.id})">Excluir</button>
          </div>
        </td>
      </tr>
    `);

  setRows("specialties-table", rows, 2);
}

function renderPatients() {
  const rows = filterItems(state.patients, "patient-search", (item) => `${item.name} ${item.cpf} ${item.email} ${item.phone}`)
    .map((patient) => `
      <tr>
        <td>${escapeHtml(patient.name)}</td>
        <td>${escapeHtml(patient.cpf)}</td>
        <td>${escapeHtml(patient.email || "")}</td>
        <td>${escapeHtml(patient.phone)}</td>
        <td>
          <div class="row-actions">
            <button class="row-button" type="button" onclick="editPatient(${patient.id})">Editar</button>
            <button class="row-button danger" type="button" onclick="deleteItem('patients', ${patient.id})">Excluir</button>
          </div>
        </td>
      </tr>
    `);

  setRows("patients-table", rows, 5);
}

function renderDoctors() {
  const rows = filterItems(state.doctors, "doctor-search", (item) => `${item.name} ${item.crm} ${item.email} ${item.specialty?.name}`)
    .map((doctor) => `
      <tr>
        <td>${escapeHtml(doctor.name)}</td>
        <td>${escapeHtml(doctor.crm)}</td>
        <td>${escapeHtml(doctor.email || "")}</td>
        <td>${escapeHtml(doctor.specialty?.name || "")}</td>
        <td>
          <div class="row-actions">
            <button class="row-button" type="button" onclick="editDoctor(${doctor.id})">Editar</button>
            <button class="row-button danger" type="button" onclick="deleteItem('doctors', ${doctor.id})">Excluir</button>
          </div>
        </td>
      </tr>
    `);

  setRows("doctors-table", rows, 5);
}

function renderAppointments() {
  const rows = filterItems(state.appointments, "appointment-search", appointmentSearchText)
    .sort((a, b) => new Date(a.scheduledAt) - new Date(b.scheduledAt))
    .map((appointment) => `
      <tr>
        <td>${formatDateTime(appointment.scheduledAt)}</td>
        <td>${escapeHtml(appointment.patient?.name || "")}</td>
        <td>${escapeHtml(appointment.doctor?.name || "")}</td>
        <td>${escapeHtml(appointment.room || "")}</td>
        <td>${statusPill(appointment.status)}</td>
        <td>
          <div class="row-actions">
            <button class="row-button" type="button" onclick="editAppointment(${appointment.id})">Editar</button>
            <button class="row-button danger" type="button" onclick="changeAppointmentStatus(${appointment.id}, 'cancel')">Cancelar</button>
            <button class="row-button success" type="button" onclick="changeAppointmentStatus(${appointment.id}, 'complete')">Concluir</button>
          </div>
        </td>
      </tr>
    `);

  setRows("appointments-table", rows, 6);
}

function renderDashboardAppointments() {
  const rows = state.appointments
    .filter((appointment) => appointment.status === "SCHEDULED")
    .sort((a, b) => new Date(a.scheduledAt) - new Date(b.scheduledAt))
    .slice(0, 8)
    .map((appointment) => `
      <tr>
        <td>${formatDateTime(appointment.scheduledAt)}</td>
        <td>${escapeHtml(appointment.patient?.name || "")}</td>
        <td>${escapeHtml(appointment.doctor?.name || "")}</td>
        <td>${escapeHtml(appointment.room || "")}</td>
        <td>${statusPill(appointment.status)}</td>
      </tr>
    `);

  setRows("dashboard-appointments", rows, 5);
}

function setRows(tableId, rows, colspan) {
  document.getElementById(tableId).innerHTML = rows.length
    ? rows.join("")
    : `<tr><td class="empty-row" colspan="${colspan}">Nenhum registro encontrado</td></tr>`;
}

function filterItems(items, inputId, textFactory) {
  const term = document.getElementById(inputId).value.trim().toLowerCase();
  if (!term) {
    return items;
  }
  return items.filter((item) => textFactory(item).toLowerCase().includes(term));
}

function appointmentSearchText(appointment) {
  return [
    appointment.patient?.name,
    appointment.doctor?.name,
    appointment.room,
    appointment.status,
    formatDateTime(appointment.scheduledAt)
  ].join(" ");
}

async function saveSpecialty(event) {
  event.preventDefault();
  const id = document.getElementById("specialty-id").value;
  const payload = {
    name: document.getElementById("specialty-name").value.trim()
  };

  await saveEntity(id, api.specialties, payload, "Especialidade salva.", clearSpecialtyForm);
}

async function savePatient(event) {
  event.preventDefault();
  const id = document.getElementById("patient-id").value;
  const payload = {
    name: document.getElementById("patient-name").value.trim(),
    cpf: document.getElementById("patient-cpf").value.trim(),
    email: emptyToNull(document.getElementById("patient-email").value),
    phone: document.getElementById("patient-phone").value.trim()
  };

  await saveEntity(id, api.patients, payload, "Paciente salvo.", clearPatientForm);
}

async function saveDoctor(event) {
  event.preventDefault();
  const id = document.getElementById("doctor-id").value;
  const payload = {
    name: document.getElementById("doctor-name").value.trim(),
    crm: document.getElementById("doctor-crm").value.trim(),
    email: emptyToNull(document.getElementById("doctor-email").value),
    specialtyId: Number(document.getElementById("doctor-specialty").value)
  };

  await saveEntity(id, api.doctors, payload, "Medico salvo.", clearDoctorForm);
}

async function saveAppointment(event) {
  event.preventDefault();
  const id = document.getElementById("appointment-id").value;
  const payload = {
    patientId: Number(document.getElementById("appointment-patient").value),
    doctorId: Number(document.getElementById("appointment-doctor").value),
    scheduledAt: toApiDateTime(document.getElementById("appointment-scheduled-at").value),
    room: document.getElementById("appointment-room").value.trim()
  };

  await saveEntity(id, api.appointments, payload, "Consulta salva.", clearAppointmentForm);
}

async function saveEntity(id, baseUrl, payload, message, clearForm) {
  try {
    await request(id ? `${baseUrl}/${id}` : baseUrl, {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(payload)
    });
    clearForm();
    await loadAll();
    showToast(message);
  } catch (error) {
    showToast(error.message, true);
  }
}

async function deleteItem(scope, id) {
  if (!confirm("Confirmar exclusao?")) {
    return;
  }

  try {
    await request(`${api[scope]}/${id}`, { method: "DELETE" });
    await loadAll();
    showToast("Registro excluido.");
  } catch (error) {
    showToast(error.message, true);
  }
}

async function changeAppointmentStatus(id, action) {
  try {
    await request(`${api.appointments}/${id}/${action}`, { method: "PATCH" });
    await loadAll();
    showToast(action === "cancel" ? "Consulta cancelada." : "Consulta concluida.");
  } catch (error) {
    showToast(error.message, true);
  }
}

function editSpecialty(id) {
  const specialty = state.specialties.find((item) => item.id === id);
  if (!specialty) return;
  document.getElementById("specialty-id").value = specialty.id;
  document.getElementById("specialty-name").value = specialty.name;
  document.getElementById("specialty-form-title").textContent = "Editar especialidade";
}

function editPatient(id) {
  const patient = state.patients.find((item) => item.id === id);
  if (!patient) return;
  document.getElementById("patient-id").value = patient.id;
  document.getElementById("patient-name").value = patient.name;
  document.getElementById("patient-cpf").value = patient.cpf;
  document.getElementById("patient-email").value = patient.email || "";
  document.getElementById("patient-phone").value = patient.phone;
  document.getElementById("patient-form-title").textContent = "Editar paciente";
}

function editDoctor(id) {
  const doctor = state.doctors.find((item) => item.id === id);
  if (!doctor) return;
  document.getElementById("doctor-id").value = doctor.id;
  document.getElementById("doctor-name").value = doctor.name;
  document.getElementById("doctor-crm").value = doctor.crm;
  document.getElementById("doctor-email").value = doctor.email || "";
  document.getElementById("doctor-specialty").value = doctor.specialty?.id || "";
  document.getElementById("doctor-form-title").textContent = "Editar medico";
}

function editAppointment(id) {
  const appointment = state.appointments.find((item) => item.id === id);
  if (!appointment) return;
  document.getElementById("appointment-id").value = appointment.id;
  document.getElementById("appointment-patient").value = appointment.patient?.id || "";
  document.getElementById("appointment-doctor").value = appointment.doctor?.id || "";
  document.getElementById("appointment-scheduled-at").value = toInputDateTime(appointment.scheduledAt);
  document.getElementById("appointment-room").value = appointment.room || "";
  document.getElementById("appointment-form-title").textContent = "Editar consulta";
}

function clearSpecialtyForm() {
  document.getElementById("specialty-form").reset();
  document.getElementById("specialty-id").value = "";
  document.getElementById("specialty-form-title").textContent = "Nova especialidade";
}

function clearPatientForm() {
  document.getElementById("patient-form").reset();
  document.getElementById("patient-id").value = "";
  document.getElementById("patient-form-title").textContent = "Novo paciente";
}

function clearDoctorForm() {
  document.getElementById("doctor-form").reset();
  document.getElementById("doctor-id").value = "";
  document.getElementById("doctor-form-title").textContent = "Novo medico";
}

function clearAppointmentForm() {
  document.getElementById("appointment-form").reset();
  document.getElementById("appointment-id").value = "";
  document.getElementById("appointment-form-title").textContent = "Nova consulta";
}

function formatDateTime(value) {
  if (!value) return "";
  return new Intl.DateTimeFormat("pt-BR", {
    dateStyle: "short",
    timeStyle: "short"
  }).format(new Date(value));
}

function toInputDateTime(value) {
  if (!value) return "";
  const date = new Date(value);
  const offsetDate = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
  return offsetDate.toISOString().slice(0, 16);
}

function toApiDateTime(value) {
  return value ? `${value}:00` : value;
}

function statusPill(status) {
  const labels = {
    SCHEDULED: "Agendada",
    CANCELED: "Cancelada",
    COMPLETED: "Concluida"
  };
  return `<span class="status-pill status-${status}">${labels[status] || status}</span>`;
}

function emptyToNull(value) {
  const trimmed = value.trim();
  return trimmed ? trimmed : null;
}

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

function setApiState(online) {
  const element = document.getElementById("api-state");
  element.textContent = online ? "Online" : "Offline";
  element.classList.toggle("online", online);
  element.classList.toggle("offline", !online);
}

function showToast(message, isError = false) {
  const toast = document.getElementById("toast");
  toast.textContent = message;
  toast.classList.toggle("error", isError);
  toast.classList.add("show");
  clearTimeout(showToast.timer);
  showToast.timer = setTimeout(() => toast.classList.remove("show"), 3600);
}
