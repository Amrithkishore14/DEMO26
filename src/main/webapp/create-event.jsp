<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Create Event — NTU Meet-Up</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
  <style>
    :root{--bg:#0a0a12;--surface:#12121e;--surface2:#1c1c2e;--border:#2a2a45;--accent:#7c3aed;--accent2:#4f46e5;--glow:rgba(124,58,237,.35);--text:#e2e8f0;--muted:#94a3b8;--success:#10b981;--danger:#ef4444;}
    *{box-sizing:border-box;} body{background:var(--bg);color:var(--text);font-family:'Segoe UI',system-ui,sans-serif;margin:0;}
    ::-webkit-scrollbar{width:6px;} ::-webkit-scrollbar-track{background:var(--bg);} ::-webkit-scrollbar-thumb{background:var(--accent);border-radius:3px;}
    .navbar{background:rgba(10,10,18,.9);backdrop-filter:blur(20px);border-bottom:1px solid var(--border);padding:.9rem 0;position:sticky;top:0;z-index:100;}
    .navbar-brand{font-size:1.3rem;font-weight:800;background:linear-gradient(135deg,#a78bfa,#818cf8);-webkit-background-clip:text;-webkit-text-fill-color:transparent;text-decoration:none;}
    .btn-nav{background:transparent;border:1px solid var(--border);color:var(--muted);padding:.35rem .9rem;border-radius:8px;font-size:.82rem;text-decoration:none;transition:all .2s;cursor:pointer;}
    .btn-nav:hover{border-color:var(--accent);color:var(--text);}
    .page-header{margin-bottom:2rem;}
    .page-header h2{font-size:1.7rem;font-weight:800;margin:0 0 .3rem;}
    .page-header p{color:var(--muted);margin:0;font-size:.92rem;}
    .form-card{background:var(--surface);border:1px solid var(--border);border-radius:20px;padding:2rem;}
    .section-divider{font-size:.72rem;font-weight:700;color:var(--muted);text-transform:uppercase;letter-spacing:.1em;padding:.5rem 0;margin-bottom:1rem;border-bottom:1px solid var(--border);display:flex;align-items:center;gap:.5rem;}
    .form-label{color:var(--muted);font-size:.83rem;font-weight:600;margin-bottom:.45rem;display:block;}
    .form-label .req{color:var(--danger);}
    .form-control,.form-select{background:var(--surface2);border:1px solid var(--border);color:var(--text);border-radius:10px;padding:.7rem 1rem;font-size:.92rem;transition:all .2s;width:100%;}
    .form-control:focus,.form-select:focus{background:var(--surface2);border-color:var(--accent);color:var(--text);box-shadow:0 0 0 3px rgba(124,58,237,.2);outline:none;}
    .form-control::placeholder{color:#4a4a6a;}
    .form-select option{background:var(--surface2);}
    .form-hint{color:var(--muted);font-size:.75rem;margin-top:.35rem;}
    .form-control.is-invalid{border-color:var(--danger);}
    textarea.form-control{resize:vertical;min-height:90px;}
    .btn-submit{background:linear-gradient(135deg,var(--accent),var(--accent2));border:none;color:white;padding:.85rem;border-radius:12px;font-size:1rem;font-weight:700;width:100%;cursor:pointer;transition:all .25s;margin-top:.75rem;}
    .btn-submit:hover{box-shadow:0 8px 24px var(--glow);transform:translateY(-2px);}
    .btn-submit:disabled{opacity:.6;cursor:not-allowed;transform:none;}
    .alert-custom{border-radius:10px;padding:.75rem 1rem;font-size:.875rem;margin-bottom:1rem;}
    .alert-danger-custom{background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.3);color:#f87171;}
    .alert-success-custom{background:rgba(16,185,129,.1);border:1px solid rgba(16,185,129,.3);color:#6ee7b7;}
    .alert-warning-custom{background:rgba(245,158,11,.1);border:1px solid rgba(245,158,11,.3);color:#fbbf24;}
    .g-3{gap:.75rem;}
    .row{display:flex;flex-wrap:wrap;margin:0 -8px;}
    .col-6{flex:0 0 50%;max-width:50%;padding:0 8px;}
    .col-12{flex:0 0 100%;max-width:100%;padding:0 8px;}
    @media(max-width:576px){.col-6{flex:0 0 100%;max-width:100%;}}
    .mb-3{margin-bottom:1rem;}
    .mb-4{margin-bottom:1.5rem;}
  </style>
</head>
<body>
<nav class="navbar">
  <div class="container d-flex justify-content-between align-items-center gap-2">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
    <div class="d-flex gap-2">
      <a href="dashboard.jsp" class="btn-nav"><i class="fa-solid fa-gauge me-1"></i>Dashboard</a>
      <button class="btn-nav" onclick="logout()"><i class="fa-solid fa-right-from-bracket me-1"></i>Logout</button>
    </div>
  </div>
</nav>

<div class="container py-4" style="max-width:680px;">
  <div class="page-header">
    <h2><i class="fa-solid fa-calendar-plus me-2" style="color:var(--accent);"></i>Create a New Event</h2>
    <p>Fill in the details to publish your meet-up event for other students to find and join.</p>
  </div>

  <div class="form-card">
    <div id="alertBox" class="alert-custom" style="display:none;"></div>
    <form id="createEventForm" novalidate>

      <div class="section-divider"><i class="fa-solid fa-info-circle"></i>Basic Details</div>
      <div class="mb-3">
        <label class="form-label"><i class="fa-solid fa-heading me-1"></i>Event Title <span class="req">*</span></label>
        <input id="title" type="text" class="form-control" placeholder="e.g. Friday Badminton Session" required>
      </div>
      <div class="mb-3">
        <label class="form-label"><i class="fa-solid fa-align-left me-1"></i>Description <span class="req">*</span></label>
        <textarea id="description" class="form-control" rows="3" placeholder="What's this event about? Who should attend?" required></textarea>
      </div>

      <div class="row mb-3">
        <div class="col-6">
          <label class="form-label"><i class="fa-solid fa-tag me-1"></i>Event Type <span class="req">*</span></label>
          <select id="type" class="form-select" required>
            <option value="">Select type…</option>
            <option>SPORT</option><option>CONCERT</option><option>STUDY</option>
            <option>SOCIETY</option><option>SIGHTSEEING</option><option>GAMING</option><option>OTHER</option>
          </select>
        </div>
        <div class="col-6">
          <label class="form-label"><i class="fa-regular fa-calendar me-1"></i>Date &amp; Time <span class="req">*</span></label>
          <input id="date" type="datetime-local" class="form-control" required>
        </div>
      </div>

      <div class="section-divider"><i class="fa-solid fa-location-dot"></i>Location &amp; Capacity</div>
      <div class="mb-3">
        <label class="form-label"><i class="fa-solid fa-map-pin me-1"></i>Venue / Address <span class="req">*</span></label>
        <input id="venue" type="text" class="form-control" placeholder="e.g. Nottingham Arena, Nottingham, UK" required>
        <div class="form-hint"><i class="fa-solid fa-sparkles me-1"></i>Venue is geocoded automatically for live weather display.</div>
      </div>

      <div class="row mb-4">
        <div class="col-6">
          <label class="form-label"><i class="fa-solid fa-sterling-sign me-1"></i>Cost (£)</label>
          <input id="cost" type="number" class="form-control" value="0" min="0" step="0.01" placeholder="0">
          <div class="form-hint">Set to 0 for a free event.</div>
        </div>
        <div class="col-6">
          <label class="form-label"><i class="fa-solid fa-users me-1"></i>Max Participants <span class="req">*</span></label>
          <input id="maxParticipants" type="number" class="form-control" placeholder="e.g. 20" min="1" required>
        </div>
      </div>

      <button type="submit" class="btn-submit" id="submitBtn"><i class="fa-solid fa-rocket me-2"></i>Publish Event</button>
    </form>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
const token = sessionStorage.getItem('token');
if (!token) { window.location.href = 'login.jsp'; }
document.getElementById('date').min = new Date().toISOString().slice(0,16);

document.getElementById('createEventForm').addEventListener('submit', async function(e) {
  e.preventDefault(); clearAlert();
  const title = document.getElementById('title').value.trim();
  const description = document.getElementById('description').value.trim();
  const type = document.getElementById('type').value;
  const dateLocal = document.getElementById('date').value;
  const venue = document.getElementById('venue').value.trim();
  const cost = parseFloat(document.getElementById('cost').value) || 0;
  const maxParticipants = parseInt(document.getElementById('maxParticipants').value);
  if (!title || !description || !type || !dateLocal || !venue || maxParticipants < 1) {
    showAlert('Please fill in all required fields.', 'warning'); return;
  }
  const btn = document.getElementById('submitBtn');
  btn.disabled = true; btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-2"></i>Publishing…';
  try {
    const res = await fetch('/api/events', {
      method:'POST',
      headers:{'Content-Type':'application/json','Authorization':'Bearer '+token},
      body:JSON.stringify({title,description,type,date:new Date(dateLocal).toISOString(),venue,cost,maxParticipants})
    });
    const data = await res.json();
    if (res.ok) {
      showAlert('Event published! Redirecting to event page…', 'success');
      setTimeout(() => window.location.href = 'event-detail.jsp?id=' + data.eventId, 1200);
    } else {
      showAlert(data.message || 'Failed to create event.', 'danger');
      btn.disabled=false; btn.innerHTML='<i class="fa-solid fa-rocket me-2"></i>Publish Event';
    }
  } catch(err) {
    showAlert('Network error: ' + err.message, 'danger');
    btn.disabled=false; btn.innerHTML='<i class="fa-solid fa-rocket me-2"></i>Publish Event';
  }
});
function showAlert(msg, type) {
  const b = document.getElementById('alertBox');
  b.className = 'alert-custom alert-' + type + '-custom';
  b.innerHTML = '<i class="fa-solid fa-' + (type==='danger'?'circle-xmark':type==='success'?'circle-check':'triangle-exclamation') + ' me-2"></i>' + msg;
  b.style.display = 'block';
}
function clearAlert() { document.getElementById('alertBox').style.display='none'; }
function logout() { sessionStorage.clear(); window.location.href='login.jsp'; }
</script>
</body>
</html>
