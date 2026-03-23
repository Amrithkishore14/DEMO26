<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>My Bookings — NTU Meet-Up</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
  <style>
    :root{--bg:#0a0a12;--surface:#12121e;--surface2:#1c1c2e;--border:#2a2a45;--accent:#7c3aed;--accent2:#4f46e5;--glow:rgba(124,58,237,.35);--text:#e2e8f0;--muted:#94a3b8;--success:#10b981;--warning:#f59e0b;--danger:#ef4444;}
    *{box-sizing:border-box;} body{background:var(--bg);color:var(--text);font-family:'Segoe UI',system-ui,sans-serif;margin:0;}
    ::-webkit-scrollbar{width:6px;} ::-webkit-scrollbar-track{background:var(--bg);} ::-webkit-scrollbar-thumb{background:var(--accent);border-radius:3px;}
    .navbar{background:rgba(10,10,18,.9);backdrop-filter:blur(20px);border-bottom:1px solid var(--border);padding:.9rem 0;position:sticky;top:0;z-index:100;}
    .navbar-brand{font-size:1.3rem;font-weight:800;background:linear-gradient(135deg,#a78bfa,#818cf8);-webkit-background-clip:text;-webkit-text-fill-color:transparent;text-decoration:none;}
    .btn-nav{background:transparent;border:1px solid var(--border);color:var(--muted);padding:.35rem .9rem;border-radius:8px;font-size:.82rem;text-decoration:none;transition:all .2s;cursor:pointer;}
    .btn-nav:hover{border-color:var(--accent);color:var(--text);}
    .page-header{margin-bottom:2rem;}
    .page-header h2{font-size:1.7rem;font-weight:800;margin:0 0 .3rem;}
    .page-header p{color:var(--muted);margin:0;font-size:.92rem;}
    .booking-card{background:var(--surface);border:1px solid var(--border);border-radius:16px;padding:1.25rem 1.5rem;margin-bottom:.85rem;display:flex;justify-content:space-between;align-items:center;gap:1.25rem;flex-wrap:wrap;transition:border-color .2s;}
    .booking-card:hover{border-color:rgba(124,58,237,.4);}
    .booking-title{color:var(--text);text-decoration:none;font-size:.95rem;font-weight:700;}
    .booking-title:hover{color:#a78bfa;}
    .booking-meta{color:var(--muted);font-size:.78rem;margin-top:.3rem;display:flex;flex-wrap:wrap;gap:.75rem;}
    .booking-meta span{display:flex;align-items:center;gap:.3rem;}
    .status-open{background:rgba(16,185,129,.15);color:#10b981;border:1px solid rgba(16,185,129,.3);font-size:.68rem;font-weight:700;padding:.15rem .55rem;border-radius:20px;}
    .status-full{background:rgba(245,158,11,.15);color:#fbbf24;border:1px solid rgba(245,158,11,.3);font-size:.68rem;font-weight:700;padding:.15rem .55rem;border-radius:20px;}
    .status-cancelled{background:rgba(148,163,184,.15);color:#94a3b8;border:1px solid rgba(148,163,184,.3);font-size:.68rem;font-weight:700;padding:.15rem .55rem;border-radius:20px;}
    .past-badge{background:rgba(124,58,237,.1);color:#a78bfa;border:1px solid rgba(124,58,237,.25);font-size:.68rem;font-weight:700;padding:.15rem .55rem;border-radius:20px;}
    .btn-cancel{background:transparent;border:1px solid rgba(239,68,68,.35);color:#f87171;padding:.3rem .85rem;border-radius:8px;font-size:.8rem;font-weight:600;cursor:pointer;transition:all .2s;}
    .btn-cancel:hover{background:rgba(239,68,68,.15);border-color:#f87171;}
    .btn-cancel:disabled{opacity:.5;cursor:not-allowed;}
    .btn-rate{background:linear-gradient(135deg,rgba(245,158,11,.2),rgba(245,158,11,.1));border:1px solid rgba(245,158,11,.35);color:#fbbf24;padding:.3rem .85rem;border-radius:8px;font-size:.8rem;font-weight:600;text-decoration:none;transition:all .2s;}
    .btn-rate:hover{background:rgba(245,158,11,.25);color:#fbbf24;}
    .empty-state{text-align:center;padding:4rem 0;}
    .empty-state i{font-size:3rem;color:var(--border);margin-bottom:1rem;}
    .empty-state p{color:var(--muted);margin-bottom:1.5rem;}
    .btn-browse{background:linear-gradient(135deg,var(--accent),var(--accent2));border:none;color:white;padding:.7rem 1.75rem;border-radius:10px;font-size:.9rem;font-weight:700;text-decoration:none;transition:all .25s;}
    .btn-browse:hover{box-shadow:0 8px 24px var(--glow);color:white;transform:translateY(-2px);}
    .alert-custom{border-radius:10px;padding:.75rem 1rem;font-size:.875rem;margin-bottom:1rem;}
    .alert-danger-custom{background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.3);color:#f87171;}
    .alert-success-custom{background:rgba(16,185,129,.1);border:1px solid rgba(16,185,129,.3);color:#6ee7b7;}
  </style>
</head>
<body>
<nav class="navbar">
  <div class="container d-flex justify-content-between align-items-center gap-2 flex-wrap">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
    <div class="d-flex gap-2">
      <a href="dashboard.jsp" class="btn-nav"><i class="fa-solid fa-gauge me-1"></i>Dashboard</a>
      <a href="events.jsp" class="btn-nav"><i class="fa-solid fa-compass me-1"></i>Browse</a>
      <button class="btn-nav" onclick="logout()"><i class="fa-solid fa-right-from-bracket me-1"></i>Logout</button>
    </div>
  </div>
</nav>

<div class="container py-4">
  <div class="page-header">
    <h2><i class="fa-solid fa-ticket me-2" style="color:var(--accent);"></i>My Bookings</h2>
    <p>Manage all your event bookings and rate past events.</p>
  </div>
  <div id="alertBox" class="alert-custom" style="display:none;"></div>
  <div id="bookingsList">
    <div class="text-center py-5"><div class="spinner-border" style="color:var(--accent)"></div></div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
const token = sessionStorage.getItem('token');
const studentId = sessionStorage.getItem('studentId');
if (!token) { window.location.href = 'login.jsp'; }

async function loadBookings() {
  try {
    const res = await fetch('/api/bookings/student/' + studentId, {headers:{'Authorization':'Bearer '+token}});
    if (res.status === 401) { logout(); return; }
    const data = await res.json();
    renderBookings(data.bookings || []);
  } catch(err) {
    showAlert('Failed to load bookings: ' + err.message, 'danger');
    document.getElementById('bookingsList').innerHTML = '';
  }
}

function renderBookings(bookings) {
  const container = document.getElementById('bookingsList');
  if (bookings.length === 0) {
    container.innerHTML = `<div class="empty-state"><i class="fa-solid fa-ticket"></i><p>You have no bookings yet.</p><a href="events.jsp" class="btn-browse"><i class="fa-solid fa-compass me-2"></i>Browse Events</a></div>`;
    return;
  }
  Promise.all(bookings.map(b => fetch('/api/events/' + b.eventId).then(r => r.ok ? r.json() : null))).then(events => {
    const now = new Date();
    container.innerHTML = bookings.map((b, i) => {
      const ev = events[i];
      const evTitle = ev ? ev.title : 'Unknown Event';
      const evDate = ev && ev.date ? new Date(ev.date) : null;
      const isPast = evDate && evDate < now;
      const status = ev ? ev.status : 'UNKNOWN';
      const dateStr = evDate ? evDate.toLocaleDateString('en-GB',{day:'numeric',month:'short',year:'numeric',hour:'2-digit',minute:'2-digit'}) : 'TBA';
      const statusBadge = status === 'OPEN' ? '<span class="status-open">Open</span>' : status === 'FULL' ? '<span class="status-full">Full</span>' : '<span class="status-cancelled">Cancelled</span>';
      const cancelBtn = (!isPast && status !== 'CANCELLED')
        ? `<button class="btn-cancel" onclick="cancelBooking('${b.bookingId}', this)"><i class="fa-solid fa-xmark me-1"></i>Cancel</button>` : '';
      const rateBtn = (isPast && status !== 'CANCELLED')
        ? `<a href="rate-event.jsp?eventId=${b.eventId}" class="btn-rate"><i class="fa-solid fa-star me-1"></i>Rate</a>` : '';
      return `
        <div class="booking-card">
          <div>
            <a href="event-detail.jsp?id=${b.eventId}" class="booking-title"><i class="fa-solid fa-calendar-check me-1" style="color:var(--accent);"></i>${esc(evTitle)}</a>
            <div class="booking-meta">
              <span><i class="fa-regular fa-calendar"></i>${dateStr}</span>
              <span><i class="fa-solid fa-clock-rotate-left"></i>Booked ${new Date(b.bookedAt).toLocaleDateString('en-GB')}</span>
              ${statusBadge}
              ${isPast ? '<span class="past-badge"><i class="fa-solid fa-flag-checkered me-1"></i>Past</span>' : ''}
            </div>
          </div>
          <div style="display:flex;gap:.5rem;flex-wrap:wrap;">${cancelBtn}${rateBtn}</div>
        </div>`;
    }).join('');
  });
}

async function cancelBooking(bookingId, btn) {
  if (!confirm('Cancel this booking?')) return;
  btn.disabled = true; btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-1"></i>Cancelling…';
  try {
    const res = await fetch('/api/bookings/' + bookingId, {method:'DELETE', headers:{'Authorization':'Bearer '+token}});
    const data = await res.json();
    if (res.ok) { showAlert('Booking cancelled successfully.', 'success'); loadBookings(); }
    else { showAlert(data.message || 'Could not cancel booking.', 'danger'); btn.disabled=false; btn.innerHTML='<i class="fa-solid fa-xmark me-1"></i>Cancel'; }
  } catch(err) {
    showAlert('Network error: ' + err.message, 'danger');
    btn.disabled=false; btn.innerHTML='<i class="fa-solid fa-xmark me-1"></i>Cancel';
  }
}
function showAlert(msg, type) {
  const b = document.getElementById('alertBox');
  b.className = 'alert-custom alert-' + type + '-custom';
  b.innerHTML = '<i class="fa-solid fa-' + (type==='danger'?'circle-xmark':'circle-check') + ' me-2"></i>' + msg;
  b.style.display = 'block';
}
function esc(str) { return (str||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;'); }
function logout() { sessionStorage.clear(); window.location.href='login.jsp'; }
loadBookings();
</script>
</body>
</html>
