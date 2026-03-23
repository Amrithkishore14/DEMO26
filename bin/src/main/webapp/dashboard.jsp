<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Dashboard — NTU Meet-Up</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
  <style>
    :root { --bg:#0a0a12;--surface:#12121e;--surface2:#1c1c2e;--border:#2a2a45;--accent:#7c3aed;--accent2:#4f46e5;--glow:rgba(124,58,237,.35);--text:#e2e8f0;--muted:#94a3b8;--success:#10b981;--warning:#f59e0b;--danger:#ef4444; }
    *{box-sizing:border-box;} body{background:var(--bg);color:var(--text);font-family:'Segoe UI',system-ui,sans-serif;margin:0;}
    ::-webkit-scrollbar{width:6px;} ::-webkit-scrollbar-track{background:var(--bg);} ::-webkit-scrollbar-thumb{background:var(--accent);border-radius:3px;}
    .navbar{background:rgba(10,10,18,.9);backdrop-filter:blur(20px);border-bottom:1px solid var(--border);padding:.9rem 0;position:sticky;top:0;z-index:100;}
    .navbar-brand{font-size:1.3rem;font-weight:800;background:linear-gradient(135deg,#a78bfa,#818cf8);-webkit-background-clip:text;-webkit-text-fill-color:transparent;text-decoration:none;}
    .welcome-name{color:var(--muted);font-size:.9rem;}
    .welcome-name strong{color:var(--text);}
    .btn-nav{background:transparent;border:1px solid var(--border);color:var(--muted);padding:.35rem .9rem;border-radius:8px;font-size:.82rem;text-decoration:none;transition:all .2s;}
    .btn-nav:hover{border-color:var(--accent);color:var(--text);}
    .btn-nav-accent{background:linear-gradient(135deg,var(--accent),var(--accent2));border:none;color:white;padding:.35rem .9rem;border-radius:8px;font-size:.82rem;font-weight:600;text-decoration:none;cursor:pointer;transition:all .2s;}
    .btn-nav-accent:hover{box-shadow:0 4px 16px var(--glow);color:white;}
    /* hero banner */
    .dash-banner{background:linear-gradient(135deg,rgba(124,58,237,.2),rgba(79,70,229,.15));border:1px solid rgba(124,58,237,.25);border-radius:20px;padding:2rem 2.5rem;margin-bottom:2rem;position:relative;overflow:hidden;}
    .dash-banner::after{content:'\f073';font-family:'Font Awesome 6 Free';font-weight:900;position:absolute;right:2rem;top:50%;transform:translateY(-50%);font-size:5rem;color:rgba(124,58,237,.15);}
    .dash-banner h2{font-size:1.6rem;font-weight:800;margin:0 0 .4rem;}
    .dash-banner p{color:var(--muted);margin:0;font-size:.95rem;}
    /* cards */
    .card-dark{background:var(--surface);border:1px solid var(--border);border-radius:16px;padding:1.5rem;height:100%;}
    .card-dark-title{font-size:.75rem;font-weight:700;color:var(--muted);text-transform:uppercase;letter-spacing:.08em;margin-bottom:1rem;}
    /* quick action */
    .quick-btn{display:flex;align-items:center;gap:.75rem;background:var(--surface2);border:1px solid var(--border);border-radius:12px;padding:.85rem 1.1rem;color:var(--text);text-decoration:none;transition:all .2s;margin-bottom:.6rem;font-size:.9rem;font-weight:600;}
    .quick-btn:hover{border-color:var(--accent);color:var(--text);background:rgba(124,58,237,.1);transform:translateX(3px);}
    .quick-btn .icon{width:36px;height:36px;border-radius:9px;display:flex;align-items:center;justify-content:center;flex-shrink:0;font-size:.9rem;}
    .icon-purple{background:rgba(124,58,237,.2);color:#a78bfa;}
    .icon-blue{background:rgba(79,70,229,.2);color:#818cf8;}
    .icon-green{background:rgba(16,185,129,.2);color:#6ee7b7;}
    .icon-yellow{background:rgba(245,158,11,.2);color:#fbbf24;}
    /* booking row */
    .booking-row{display:flex;justify-content:space-between;align-items:center;padding:.9rem 0;border-bottom:1px solid var(--border);gap:1rem;}
    .booking-row:last-child{border-bottom:none;}
    .booking-event-link{color:var(--text);text-decoration:none;font-weight:600;font-size:.9rem;}
    .booking-event-link:hover{color:#a78bfa;}
    .booking-date{color:var(--muted);font-size:.78rem;margin-top:.2rem;}
    .btn-view-sm{background:transparent;border:1px solid var(--border);color:var(--muted);padding:.25rem .7rem;border-radius:7px;font-size:.78rem;text-decoration:none;transition:all .2s;}
    .btn-view-sm:hover{border-color:var(--accent);color:var(--text);}
    /* stat mini */
    .stat-mini{text-align:center;padding:.75rem;}
    .stat-mini .num{font-size:1.8rem;font-weight:800;background:linear-gradient(135deg,#a78bfa,#818cf8);-webkit-background-clip:text;-webkit-text-fill-color:transparent;}
    .stat-mini .lbl{font-size:.75rem;color:var(--muted);text-transform:uppercase;letter-spacing:.06em;}
  </style>
</head>
<body>
<nav class="navbar">
  <div class="container d-flex justify-content-between align-items-center gap-2 flex-wrap">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
    <div class="d-flex align-items-center gap-2 flex-wrap">
      <span class="welcome-name d-none d-md-block">Welcome, <strong id="welcomeName"></strong></span>
      <a href="events.jsp" class="btn-nav">Browse</a>
      <a href="create-event.jsp" class="btn-nav-accent"><i class="fa-solid fa-plus me-1"></i>Create Event</a>
      <a id="adminLink" href="admin.jsp" class="btn-nav" style="display:none;border-color:#ef4444;color:#f87171;"><i class="fa-solid fa-shield-halved me-1"></i>Admin</a>
      <button class="btn-nav" onclick="logout()"><i class="fa-solid fa-right-from-bracket me-1"></i>Logout</button>
    </div>
  </div>
</nav>

<div class="container py-4">
  <div class="dash-banner">
    <h2>Good to see you, <span id="bannerName" style="color:#a78bfa;">Student</span>!</h2>
    <p>Here's what's happening with your bookings and events.</p>
  </div>

  <div class="row g-4">
    <!-- Bookings -->
    <div class="col-lg-8">
      <div class="card-dark">
        <div class="card-dark-title"><i class="fa-solid fa-ticket me-2"></i>My Recent Bookings</div>
        <div id="bookingsList"><div class="text-center py-4"><div class="spinner-border spinner-border-sm" style="color:var(--accent)"></div></div></div>
        <div class="mt-3">
          <a href="my-bookings.jsp" class="btn-nav" style="font-size:.82rem;"><i class="fa-solid fa-list me-1"></i>View All Bookings</a>
        </div>
      </div>
    </div>

    <!-- Right col -->
    <div class="col-lg-4 d-flex flex-column gap-3">
      <!-- Quick actions -->
      <div class="card-dark">
        <div class="card-dark-title"><i class="fa-solid fa-bolt me-2"></i>Quick Actions</div>
        <a href="create-event.jsp" class="quick-btn"><div class="icon icon-purple"><i class="fa-solid fa-plus"></i></div>Create New Event</a>
        <a href="events.jsp" class="quick-btn"><div class="icon icon-blue"><i class="fa-solid fa-compass"></i></div>Browse Events</a>
        <a href="my-bookings.jsp" class="quick-btn"><div class="icon icon-green"><i class="fa-solid fa-ticket"></i></div>My Bookings</a>
      </div>
      <!-- Stats -->
      <div class="card-dark">
        <div class="card-dark-title"><i class="fa-solid fa-chart-bar me-2"></i>Your Stats</div>
        <div class="row g-0">
          <div class="col-6"><div class="stat-mini"><div class="num" id="statBookings">—</div><div class="lbl">Bookings</div></div></div>
          <div class="col-6"><div class="stat-mini"><div class="num">NTU</div><div class="lbl">Campus</div></div></div>
        </div>
      </div>
    </div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
const token = sessionStorage.getItem('token');
const studentId = sessionStorage.getItem('studentId');
const name = sessionStorage.getItem('name') || 'Student';
if (!token) { window.location.href = 'login.jsp'; }
if (sessionStorage.getItem('isAdmin') === 'true') {
  document.getElementById('adminLink').style.display = '';
}
document.getElementById('welcomeName').textContent = name.split(' ')[0];
document.getElementById('bannerName').textContent = name.split(' ')[0];

async function loadDashboardBookings() {
  try {
    const res = await fetch('/api/bookings/student/' + studentId, { headers:{'Authorization':'Bearer '+token} });
    if (res.status === 401) { logout(); return; }
    const data = await res.json();
    const bookings = (data.bookings || []).slice(0, 5);
    document.getElementById('statBookings').textContent = (data.bookings||[]).length;
    const list = document.getElementById('bookingsList');
    if (bookings.length === 0) {
      list.innerHTML = '<div class="text-center py-3" style="color:var(--muted);"><i class="fa-solid fa-calendar-xmark fa-2x mb-2 d-block" style="opacity:.4;"></i>No bookings yet.<br><a href="events.jsp" style="color:var(--accent);">Browse events</a> to get started.</div>';
      return;
    }
    list.innerHTML = bookings.map(b => `
      <div class="booking-row">
        <div>
          <a href="event-detail.jsp?id=${b.eventId}" class="booking-event-link"><i class="fa-solid fa-calendar-check me-1" style="color:var(--accent);"></i>${b.eventId.substring(0,20)}…</a>
          <div class="booking-date"><i class="fa-regular fa-clock me-1"></i>Booked ${new Date(b.bookedAt).toLocaleDateString('en-GB')}</div>
        </div>
        <a href="event-detail.jsp?id=${b.eventId}" class="btn-view-sm">View</a>
      </div>`).join('');
  } catch(err) {
    document.getElementById('bookingsList').innerHTML = '<p style="color:#f87171;font-size:.85rem;">Could not load bookings.</p>';
  }
}
function logout() { sessionStorage.clear(); window.location.href='login.jsp'; }
loadDashboardBookings();
</script>
</body>
</html>
