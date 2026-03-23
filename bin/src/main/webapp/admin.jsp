<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Admin Panel — NTU Meet-Up</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
  <style>
    :root{--bg:#0a0a12;--surface:#12121e;--surface2:#1c1c2e;--border:#2a2a45;--accent:#7c3aed;--accent2:#4f46e5;--glow:rgba(124,58,237,.35);--text:#e2e8f0;--muted:#94a3b8;--success:#10b981;--warning:#f59e0b;--danger:#ef4444;}
    *{box-sizing:border-box;} body{background:var(--bg);color:var(--text);font-family:'Segoe UI',system-ui,sans-serif;margin:0;}
    ::-webkit-scrollbar{width:6px;} ::-webkit-scrollbar-track{background:var(--bg);} ::-webkit-scrollbar-thumb{background:var(--accent);border-radius:3px;}
    .navbar{background:rgba(10,10,18,.9);backdrop-filter:blur(20px);border-bottom:1px solid var(--border);padding:.9rem 0;position:sticky;top:0;z-index:100;}
    .navbar-brand{font-size:1.3rem;font-weight:800;background:linear-gradient(135deg,#a78bfa,#818cf8);-webkit-background-clip:text;-webkit-text-fill-color:transparent;text-decoration:none;}
    .btn-nav{background:transparent;border:1px solid var(--border);color:var(--muted);padding:.35rem .9rem;border-radius:8px;font-size:.82rem;text-decoration:none;transition:all .2s;}
    .btn-nav:hover{border-color:var(--accent);color:var(--text);}
    .admin-banner{background:linear-gradient(135deg,rgba(239,68,68,.18),rgba(124,58,237,.12));border:1px solid rgba(239,68,68,.3);border-radius:20px;padding:1.8rem 2.2rem;margin-bottom:2rem;position:relative;overflow:hidden;}
    .admin-banner::after{content:'\f3ed';font-family:'Font Awesome 6 Free';font-weight:900;position:absolute;right:2rem;top:50%;transform:translateY(-50%);font-size:5rem;color:rgba(239,68,68,.1);}
    .admin-banner h2{font-size:1.5rem;font-weight:800;margin:0 0 .3rem;color:#f87171;}
    .admin-banner p{color:var(--muted);margin:0;font-size:.9rem;}
    .card-dark{background:var(--surface);border:1px solid var(--border);border-radius:16px;padding:1.5rem;}
    .nav-tabs{border-bottom:1px solid var(--border);}
    .nav-tabs .nav-link{color:var(--muted);border:none;border-bottom:2px solid transparent;border-radius:0;padding:.6rem 1.2rem;font-size:.88rem;font-weight:600;background:transparent;}
    .nav-tabs .nav-link:hover{color:var(--text);border-bottom-color:var(--border);}
    .nav-tabs .nav-link.active{color:#a78bfa;border-bottom-color:#a78bfa;background:transparent;}
    .tab-content{padding-top:1.5rem;}
    table{width:100%;border-collapse:collapse;font-size:.875rem;}
    th{color:var(--muted);font-weight:700;font-size:.75rem;text-transform:uppercase;letter-spacing:.06em;padding:.6rem .8rem;border-bottom:1px solid var(--border);text-align:left;}
    td{padding:.75rem .8rem;border-bottom:1px solid rgba(42,42,69,.5);vertical-align:middle;}
    tr:last-child td{border-bottom:none;}
    tr:hover td{background:rgba(124,58,237,.05);}
    .btn-del{background:rgba(239,68,68,.12);border:1px solid rgba(239,68,68,.3);color:#f87171;padding:.3rem .75rem;border-radius:7px;font-size:.78rem;cursor:pointer;transition:all .2s;}
    .btn-del:hover{background:rgba(239,68,68,.25);border-color:#ef4444;}
    .badge-type{padding:.25rem .6rem;border-radius:6px;font-size:.72rem;font-weight:700;letter-spacing:.04em;}
    .stat-card{background:var(--surface2);border:1px solid var(--border);border-radius:12px;padding:1.2rem;text-align:center;}
    .stat-num{font-size:2rem;font-weight:800;background:linear-gradient(135deg,#a78bfa,#818cf8);-webkit-background-clip:text;-webkit-text-fill-color:transparent;}
    .stat-lbl{font-size:.75rem;color:var(--muted);text-transform:uppercase;letter-spacing:.06em;margin-top:.2rem;}
    .spinner-wrap{text-align:center;padding:2.5rem;color:var(--muted);}
    .empty-state{text-align:center;padding:3rem;color:var(--muted);font-size:.9rem;}
    .top-event-row{display:flex;align-items:center;gap:.75rem;padding:.7rem 0;border-bottom:1px solid var(--border);}
    .top-event-row:last-child{border-bottom:none;}
    .top-rank{width:28px;height:28px;border-radius:8px;display:flex;align-items:center;justify-content:center;font-weight:800;font-size:.85rem;flex-shrink:0;}
    .rank-1{background:rgba(251,191,36,.2);color:#fbbf24;}
    .rank-2{background:rgba(148,163,184,.15);color:#94a3b8;}
    .rank-3{background:rgba(180,120,80,.15);color:#cd7f32;}
  </style>
</head>
<body>

<nav class="navbar">
  <div class="container d-flex justify-content-between align-items-center gap-2 flex-wrap">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
    <div class="d-flex align-items-center gap-2">
      <span style="color:#f87171;font-size:.82rem;font-weight:700;"><i class="fa-solid fa-shield-halved me-1"></i>Admin Panel</span>
      <a href="dashboard.jsp" class="btn-nav"><i class="fa-solid fa-arrow-left me-1"></i>Dashboard</a>
      <button class="btn-nav" onclick="logout()"><i class="fa-solid fa-right-from-bracket me-1"></i>Logout</button>
    </div>
  </div>
</nav>

<div class="container py-4">
  <div class="admin-banner">
    <h2><i class="fa-solid fa-shield-halved me-2"></i>Admin Control Panel</h2>
    <p>Manage events, view all users, and monitor platform analytics.</p>
  </div>

  <div class="card-dark">
    <ul class="nav nav-tabs" id="adminTabs">
      <li class="nav-item"><button class="nav-link active" data-tab="events"><i class="fa-solid fa-calendar me-1"></i>Events Management</button></li>
      <li class="nav-item"><button class="nav-link" data-tab="users"><i class="fa-solid fa-users me-1"></i>User Management</button></li>
      <li class="nav-item"><button class="nav-link" data-tab="analytics"><i class="fa-solid fa-chart-bar me-1"></i>Analytics</button></li>
    </ul>

    <div class="tab-content">
      <!-- EVENTS TAB -->
      <div id="tab-events">
        <div id="eventsContent" class="spinner-wrap"><i class="fa-solid fa-spinner fa-spin fa-lg"></i><div class="mt-2">Loading events…</div></div>
      </div>

      <!-- USERS TAB -->
      <div id="tab-users" style="display:none;">
        <div id="usersContent" class="spinner-wrap"><i class="fa-solid fa-spinner fa-spin fa-lg"></i><div class="mt-2">Loading users…</div></div>
      </div>

      <!-- ANALYTICS TAB -->
      <div id="tab-analytics" style="display:none;">
        <div id="analyticsContent" class="spinner-wrap"><i class="fa-solid fa-spinner fa-spin fa-lg"></i><div class="mt-2">Loading analytics…</div></div>
      </div>
    </div>
  </div>
</div>

<!-- Delete confirmation modal -->
<div class="modal fade" id="deleteModal" tabindex="-1">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content" style="background:var(--surface);border:1px solid var(--border);border-radius:16px;">
      <div class="modal-header" style="border-bottom:1px solid var(--border);">
        <h5 class="modal-title" style="color:#f87171;"><i class="fa-solid fa-triangle-exclamation me-2"></i>Delete Event</h5>
        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body" style="color:var(--muted);">
        <p>Are you sure you want to permanently delete <strong id="deleteEventTitle" style="color:var(--text);"></strong>?</p>
        <p class="mb-0" style="font-size:.85rem;color:#f87171;"><i class="fa-solid fa-circle-exclamation me-1"></i>This will also delete all bookings for this event. This action cannot be undone.</p>
      </div>
      <div class="modal-footer" style="border-top:1px solid var(--border);">
        <button type="button" class="btn-nav" data-bs-dismiss="modal">Cancel</button>
        <button type="button" id="confirmDeleteBtn" class="btn-del" style="padding:.45rem 1.1rem;font-size:.88rem;">Delete Event</button>
      </div>
    </div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
const token = sessionStorage.getItem('token');
if (!token || sessionStorage.getItem('isAdmin') !== 'true') { window.location.href = 'login.jsp'; }

const TYPE_COLORS = {
  SPORT:'rgba(16,185,129,.2);color:#6ee7b7', CONCERT:'rgba(124,58,237,.2);color:#a78bfa',
  STUDY:'rgba(79,70,229,.2);color:#818cf8',  SOCIETY:'rgba(245,158,11,.2);color:#fbbf24',
  SIGHTSEEING:'rgba(14,165,233,.2);color:#38bdf8', GAMING:'rgba(239,68,68,.2);color:#f87171',
  OTHER:'rgba(148,163,184,.15);color:#94a3b8'
};

function typeBadge(type) {
  const c = TYPE_COLORS[type] || TYPE_COLORS.OTHER;
  const [bg, col] = c.split(';');
  return `<span class="badge-type" style="background:${bg};${col}">${type}</span>`;
}

// ---- Tab switching ----
let loaded = {events:false, users:false, analytics:false};
document.querySelectorAll('[data-tab]').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('[data-tab]').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    document.querySelectorAll('.tab-content > div').forEach(d => d.style.display = 'none');
    const tab = btn.dataset.tab;
    document.getElementById('tab-' + tab).style.display = '';
    if (!loaded[tab]) { loadTab(tab); loaded[tab] = true; }
  });
});

function loadTab(tab) {
  if (tab === 'events')    loadEvents();
  if (tab === 'users')     loadUsers();
  if (tab === 'analytics') loadAnalytics();
}
loadTab('events'); loaded.events = true;

// ---- Events ----
async function loadEvents() {
  try {
    const res = await fetch('/api/events', { headers:{'Authorization':'Bearer '+token} });
    if (res.status === 401) { logout(); return; }
    const data = await res.json();
    const events = data.events || [];
    const el = document.getElementById('eventsContent');
    if (events.length === 0) {
      el.innerHTML = '<div class="empty-state"><i class="fa-solid fa-calendar-xmark fa-2x mb-2 d-block" style="opacity:.4;"></i>No events found.</div>';
      return;
    }
    el.innerHTML = `<div style="overflow-x:auto;"><table>
      <thead><tr><th>Title</th><th>Type</th><th>Date</th><th>Venue</th><th>Attendees</th><th>Status</th><th></th></tr></thead>
      <tbody>${events.map(e => `
        <tr>
          <td style="font-weight:600;max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;" title="${e.title}">${e.title}</td>
          <td>${typeBadge(e.type)}</td>
          <td style="color:var(--muted);white-space:nowrap;">${new Date(e.date).toLocaleDateString('en-GB')}</td>
          <td style="color:var(--muted);max-width:140px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;" title="${e.venue||''}">${e.venue||'—'}</td>
          <td style="color:var(--muted);">${e.currentAttendees||0}/${e.maxParticipants||'?'}</td>
          <td><span style="font-size:.75rem;font-weight:700;color:${e.status==='ACTIVE'?'#10b981':e.status==='CANCELLED'?'#ef4444':'#f59e0b'}">${e.status}</span></td>
          <td><button class="btn-del" onclick="confirmDelete('${e.eventId}','${e.title.replace(/'/g,"\\'")}')"><i class="fa-solid fa-trash-can me-1"></i>Delete</button></td>
        </tr>`).join('')}
      </tbody></table></div>`;
  } catch(err) {
    document.getElementById('eventsContent').innerHTML = `<div class="empty-state" style="color:#f87171;">Failed to load events: ${err.message}</div>`;
  }
}

// ---- Delete ----
let pendingDeleteId = null;
const deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));
function confirmDelete(eventId, title) {
  pendingDeleteId = eventId;
  document.getElementById('deleteEventTitle').textContent = title;
  deleteModal.show();
}
document.getElementById('confirmDeleteBtn').addEventListener('click', async () => {
  if (!pendingDeleteId) return;
  const btn = document.getElementById('confirmDeleteBtn');
  btn.disabled = true; btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-1"></i>Deleting…';
  try {
    const res = await fetch('/api/admin/events/' + pendingDeleteId, {
      method:'DELETE', headers:{'Authorization':'Bearer '+token}
    });
    deleteModal.hide();
    if (res.ok) {
      loaded.events = false;
      document.getElementById('eventsContent').innerHTML = '<div class="spinner-wrap"><i class="fa-solid fa-spinner fa-spin fa-lg"></i><div class="mt-2">Refreshing…</div></div>';
      loadEvents(); loaded.events = true;
      if (loaded.analytics) { loaded.analytics = false; loadAnalytics(); loaded.analytics = true; }
    } else {
      const d = await res.json();
      alert(d.message || 'Delete failed');
    }
  } catch(err) { alert('Error: ' + err.message); }
  btn.disabled = false; btn.innerHTML = 'Delete Event';
  pendingDeleteId = null;
});

// ---- Users ----
async function loadUsers() {
  try {
    const res = await fetch('/api/admin/users', { headers:{'Authorization':'Bearer '+token} });
    if (res.status === 401) { logout(); return; }
    const data = await res.json();
    const users = data.users || [];
    const el = document.getElementById('usersContent');
    if (users.length === 0) {
      el.innerHTML = '<div class="empty-state">No users found.</div>'; return;
    }
    el.innerHTML = `<div style="overflow-x:auto;"><table>
      <thead><tr><th>Name</th><th>Email</th><th>Registered</th><th>Bookings</th><th>Role</th></tr></thead>
      <tbody>${users.map(u => `
        <tr>
          <td style="font-weight:600;">${u.name}</td>
          <td style="color:var(--muted);">${u.email}</td>
          <td style="color:var(--muted);white-space:nowrap;">${new Date(u.registeredAt).toLocaleDateString('en-GB')}</td>
          <td><span style="background:rgba(124,58,237,.15);color:#a78bfa;padding:.2rem .6rem;border-radius:6px;font-size:.8rem;font-weight:700;">${u.bookingCount}</span></td>
          <td>${u.isAdmin
            ? '<span style="background:rgba(239,68,68,.15);color:#f87171;padding:.2rem .6rem;border-radius:6px;font-size:.75rem;font-weight:700;"><i class="fa-solid fa-shield-halved me-1"></i>Admin</span>'
            : '<span style="background:rgba(148,163,184,.1);color:#94a3b8;padding:.2rem .6rem;border-radius:6px;font-size:.75rem;font-weight:700;">Student</span>'
          }</td>
        </tr>`).join('')}
      </tbody></table></div>`;
  } catch(err) {
    document.getElementById('usersContent').innerHTML = `<div class="empty-state" style="color:#f87171;">Failed to load users: ${err.message}</div>`;
  }
}

// ---- Analytics ----
async function loadAnalytics() {
  try {
    const res = await fetch('/api/admin/analytics', { headers:{'Authorization':'Bearer '+token} });
    if (res.status === 401) { logout(); return; }
    const d = await res.json();
    const el = document.getElementById('analyticsContent');

    const typeEntries = Object.entries(d.eventsByType || {});
    const maxCount = Math.max(...typeEntries.map(([,v]) => v), 1);

    const topEventsHtml = (d.topEvents || []).length === 0
      ? '<p style="color:var(--muted);font-size:.875rem;">No bookings yet.</p>'
      : (d.topEvents || []).map((e, i) => `
          <div class="top-event-row">
            <div class="top-rank rank-${i+1}">${i+1}</div>
            <div style="flex:1;min-width:0;">
              <div style="font-weight:600;font-size:.875rem;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">${e.title}</div>
              <div style="font-size:.75rem;color:var(--muted);">Event ID: ${e.eventId.substring(0,16)}…</div>
            </div>
            <span style="background:rgba(124,58,237,.15);color:#a78bfa;padding:.25rem .65rem;border-radius:8px;font-size:.8rem;font-weight:700;white-space:nowrap;">${e.bookingCount} bookings</span>
          </div>`).join('');

    el.innerHTML = `
      <div class="row g-3 mb-4">
        <div class="col-6 col-md-4"><div class="stat-card"><div class="stat-num">${d.totalEvents}</div><div class="stat-lbl"><i class="fa-solid fa-calendar me-1"></i>Total Events</div></div></div>
        <div class="col-6 col-md-4"><div class="stat-card"><div class="stat-num">${d.totalBookings}</div><div class="stat-lbl"><i class="fa-solid fa-ticket me-1"></i>Total Bookings</div></div></div>
        <div class="col-6 col-md-4"><div class="stat-card"><div class="stat-num">${d.totalStudents}</div><div class="stat-lbl"><i class="fa-solid fa-users me-1"></i>Total Students</div></div></div>
      </div>

      <div class="row g-3">
        <div class="col-lg-7">
          <div style="background:var(--surface2);border:1px solid var(--border);border-radius:12px;padding:1.2rem;">
            <div style="font-size:.75rem;font-weight:700;color:var(--muted);text-transform:uppercase;letter-spacing:.08em;margin-bottom:1rem;"><i class="fa-solid fa-chart-bar me-1"></i>Events by Type</div>
            ${typeEntries.map(([type, count]) => {
              const pct = Math.round((count / maxCount) * 100);
              const c = TYPE_COLORS[type] || TYPE_COLORS.OTHER;
              const col = c.split(';')[1].replace('color:','').trim();
              return `<div style="margin-bottom:.85rem;">
                <div style="display:flex;justify-content:space-between;margin-bottom:.3rem;">
                  <span style="font-size:.82rem;font-weight:600;">${type}</span>
                  <span style="font-size:.82rem;color:var(--muted);">${count}</span>
                </div>
                <div style="background:var(--border);border-radius:4px;height:8px;overflow:hidden;">
                  <div style="width:${pct}%;background:${col};height:100%;border-radius:4px;transition:width .4s;"></div>
                </div>
              </div>`;
            }).join('')}
          </div>
        </div>
        <div class="col-lg-5">
          <div style="background:var(--surface2);border:1px solid var(--border);border-radius:12px;padding:1.2rem;">
            <div style="font-size:.75rem;font-weight:700;color:var(--muted);text-transform:uppercase;letter-spacing:.08em;margin-bottom:1rem;"><i class="fa-solid fa-trophy me-1"></i>Top 3 Most Booked</div>
            ${topEventsHtml}
          </div>
        </div>
      </div>`;
  } catch(err) {
    document.getElementById('analyticsContent').innerHTML = `<div class="empty-state" style="color:#f87171;">Failed to load analytics: ${err.message}</div>`;
  }
}

function logout() { sessionStorage.clear(); window.location.href = 'login.jsp'; }
</script>
</body>
</html>
