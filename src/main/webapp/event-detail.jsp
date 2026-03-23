<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Event — NTU Meet-Up</title>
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
    .card-dark{background:var(--surface);border:1px solid var(--border);border-radius:16px;padding:1.75rem;margin-bottom:1.25rem;}
    .type-badge{font-size:.7rem;font-weight:700;padding:.25rem .7rem;border-radius:20px;text-transform:uppercase;letter-spacing:.06em;}
    .type-SPORT{background:rgba(16,185,129,.15);color:#10b981;border:1px solid rgba(16,185,129,.3);}
    .type-CONCERT{background:rgba(239,68,68,.15);color:#f87171;border:1px solid rgba(239,68,68,.3);}
    .type-STUDY{background:rgba(79,70,229,.15);color:#818cf8;border:1px solid rgba(79,70,229,.3);}
    .type-SOCIETY{background:rgba(6,182,212,.15);color:#22d3ee;border:1px solid rgba(6,182,212,.3);}
    .type-SIGHTSEEING{background:rgba(245,158,11,.15);color:#fbbf24;border:1px solid rgba(245,158,11,.3);}
    .type-GAMING{background:rgba(124,58,237,.15);color:#a78bfa;border:1px solid rgba(124,58,237,.3);}
    .type-OTHER{background:rgba(148,163,184,.15);color:#94a3b8;border:1px solid rgba(148,163,184,.3);}
    .badge-ticketmaster{background:rgba(233,30,99,.15);color:#f472b6;border:1px solid rgba(233,30,99,.3);font-size:.7rem;font-weight:700;padding:.2rem .6rem;border-radius:20px;}
    .status-open{background:rgba(16,185,129,.15);color:#10b981;border:1px solid rgba(16,185,129,.3);font-size:.7rem;font-weight:700;padding:.2rem .6rem;border-radius:20px;}
    .status-full{background:rgba(245,158,11,.15);color:#fbbf24;border:1px solid rgba(245,158,11,.3);font-size:.7rem;font-weight:700;padding:.2rem .6rem;border-radius:20px;}
    .status-cancelled{background:rgba(148,163,184,.15);color:#94a3b8;border:1px solid rgba(148,163,184,.3);font-size:.7rem;font-weight:700;padding:.2rem .6rem;border-radius:20px;}
    .event-title{font-size:1.8rem;font-weight:800;line-height:1.25;margin:.75rem 0 1.25rem;}
    .info-row{display:flex;align-items:flex-start;gap:.6rem;margin-bottom:.75rem;color:var(--muted);font-size:.9rem;}
    .info-row i{color:var(--accent);width:16px;margin-top:.15rem;flex-shrink:0;}
    .info-row strong{color:var(--text);}
    .event-desc{color:var(--muted);line-height:1.7;font-size:.95rem;border-top:1px solid var(--border);padding-top:1.25rem;margin-top:1.25rem;}
    /* weather */
    .weather-card{background:linear-gradient(135deg,rgba(6,182,212,.1),rgba(79,70,229,.1));border:1px solid rgba(6,182,212,.2);border-radius:14px;padding:1rem 1.25rem;display:flex;align-items:center;gap:1rem;margin-bottom:1.25rem;}
    .weather-title{font-size:.7rem;font-weight:700;color:#22d3ee;text-transform:uppercase;letter-spacing:.08em;margin-bottom:.2rem;}
    .weather-desc{color:var(--text);font-size:.9rem;font-weight:600;}
    .weather-meta{color:var(--muted);font-size:.8rem;}
    /* book card */
    .book-card{background:var(--surface);border:1px solid var(--border);border-radius:16px;padding:1.75rem;text-align:center;position:sticky;top:80px;}
    .book-card-title{font-size:.75rem;font-weight:700;color:var(--muted);text-transform:uppercase;letter-spacing:.08em;margin-bottom:1.25rem;}
    .capacity-bar-wrap{background:var(--surface2);border-radius:20px;height:6px;margin-bottom:.6rem;overflow:hidden;}
    .capacity-bar{background:linear-gradient(90deg,var(--accent),var(--accent2));height:100%;border-radius:20px;transition:width .6s ease;}
    .capacity-text{color:var(--muted);font-size:.8rem;margin-bottom:1.25rem;}
    .btn-book{background:linear-gradient(135deg,var(--accent),var(--accent2));border:none;color:white;padding:.85rem 2rem;border-radius:12px;font-size:1rem;font-weight:700;width:100%;cursor:pointer;transition:all .25s;}
    .btn-book:hover{box-shadow:0 8px 24px var(--glow);transform:translateY(-2px);}
    .btn-book:disabled{opacity:.6;cursor:not-allowed;transform:none;}
    .btn-booked{background:rgba(16,185,129,.15);border:1px solid rgba(16,185,129,.3);color:#10b981;padding:.85rem 2rem;border-radius:12px;font-size:1rem;font-weight:700;width:100%;cursor:default;}
    .btn-login-book{background:transparent;border:1px solid var(--accent);color:var(--accent);padding:.85rem 2rem;border-radius:12px;font-size:.95rem;font-weight:600;width:100%;text-decoration:none;display:block;transition:all .2s;}
    .btn-login-book:hover{background:var(--accent);color:white;}
    /* ratings */
    .stars-display{font-size:1.3rem;letter-spacing:.1em;}
    .star-gold{color:#fbbf24;}
    .star-empty{color:var(--border);}
    .avg-score{font-size:2.5rem;font-weight:800;background:linear-gradient(135deg,#fbbf24,#f59e0b);-webkit-background-clip:text;-webkit-text-fill-color:transparent;}
    .rating-item{border-bottom:1px solid var(--border);padding:.85rem 0;}
    .rating-item:last-child{border-bottom:none;}
    .rating-stars{font-size:.9rem;margin-bottom:.3rem;}
    .rating-comment{color:var(--muted);font-size:.85rem;line-height:1.5;}
    .rating-date{color:var(--muted);font-size:.75rem;margin-top:.25rem;}
    /* alert */
    .alert-success-custom{background:rgba(16,185,129,.1);border:1px solid rgba(16,185,129,.3);color:#6ee7b7;padding:.75rem 1rem;border-radius:10px;margin-bottom:1rem;font-size:.875rem;}
    .alert-danger-custom{background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.3);color:#f87171;padding:.75rem 1rem;border-radius:10px;margin-bottom:1rem;font-size:.875rem;}
  </style>
</head>
<body>
<nav class="navbar">
  <div class="container d-flex justify-content-between align-items-center gap-2">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
    <div class="d-flex gap-2" id="navActions">
      <a href="events.jsp" class="btn-nav"><i class="fa-solid fa-arrow-left me-1"></i>All Events</a>
    </div>
  </div>
</nav>

<div class="container py-4" id="pageContent">
  <div class="text-center py-5"><div class="spinner-border" style="color:var(--accent)"></div></div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
const token = sessionStorage.getItem('token');
const studentId = sessionStorage.getItem('studentId');
const params = new URLSearchParams(window.location.search);
const eventId = params.get('id');

if (token) {
  document.getElementById('navActions').innerHTML =
    '<a href="events.jsp" class="btn-nav"><i class="fa-solid fa-arrow-left me-1"></i>Events</a>' +
    '<a href="dashboard.jsp" class="btn-nav"><i class="fa-solid fa-gauge me-1"></i>Dashboard</a>';
}
if (!eventId) {
  document.getElementById('pageContent').innerHTML = '<div style="background:rgba(245,158,11,.1);border:1px solid rgba(245,158,11,.3);color:#fbbf24;padding:1rem;border-radius:10px;">No event ID specified.</div>';
} else { loadEventDetail(); }

async function loadEventDetail() {
  try {
    const [eventRes, ratingsRes] = await Promise.all([
      fetch('/api/events/' + eventId),
      fetch('/api/ratings/event/' + eventId)
    ]);
    if (!eventRes.ok) {
      const err = await eventRes.json();
      document.getElementById('pageContent').innerHTML = '<div style="background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.3);color:#f87171;padding:1rem;border-radius:10px;">' + esc(err.message||'Event not found') + '</div>';
      return;
    }
    const event = await eventRes.json();
    const ratings = ratingsRes.ok ? await ratingsRes.json() : {averageScore:0,totalRatings:0,ratings:[]};
    let userBooked = false;
    if (token) {
      const bookRes = await fetch('/api/bookings/student/' + studentId, {headers:{'Authorization':'Bearer '+token}});
      if (bookRes.ok) { const bd = await bookRes.json(); userBooked = (bd.bookings||[]).some(b => b.eventId === eventId); }
    }
    renderEventDetail(event, ratings, userBooked);
    if (event.latitude && event.longitude && event.latitude !== 0 && event.longitude !== 0) {
      loadNearbyEvents(event.latitude, event.longitude);
    }
  } catch(err) {
    document.getElementById('pageContent').innerHTML = '<div style="background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.3);color:#f87171;padding:1rem;border-radius:10px;">Failed to load event: ' + esc(err.message) + '</div>';
  }
}

function renderEventDetail(ev, ratingsData, userBooked) {
  const now = new Date();
  const evDate = ev.date ? new Date(ev.date) : null;
  const isPast = evDate && evDate < now;
  const tc = ev.type || 'OTHER';
  const cost = ev.cost === 0 ? '<span style="color:var(--success);font-weight:700;">Free</span>' : '<span style="color:var(--text);font-weight:600;">£' + ev.cost.toFixed(2) + '</span>';
  const dateStr = evDate ? evDate.toLocaleString('en-GB',{weekday:'long',day:'numeric',month:'long',year:'numeric',hour:'2-digit',minute:'2-digit'}) : 'TBA';
  const pct = ev.maxParticipants > 0 ? Math.min(100, Math.round(ev.currentAttendees / ev.maxParticipants * 100)) : 0;
  const skid = ev.source === 'ticketmaster' ? '<span class="badge-ticketmaster me-1">Ticketmaster</span>' : '';
  const statusBadge = ev.status === 'OPEN' ? '<span class="status-open">Open</span>' : ev.status === 'FULL' ? '<span class="status-full">Full</span>' : '<span class="status-cancelled">Cancelled</span>';

  let weatherHtml = '';
  if (ev.weatherAvailable && ev.weather) {
    const w = ev.weather;
    weatherHtml = `<div class="weather-card">
      <img src="https://openweathermap.org/img/wn/${esc(w.icon)}@2x.png" width="52" height="52" alt="">
      <div><div class="weather-title"><i class="fa-solid fa-cloud-sun me-1"></i>Live Weather at Venue</div>
      <div class="weather-desc">${esc(w.description)}</div>
      <div class="weather-meta">${w.tempCelsius}&deg;C &bull; Humidity ${w.humidity}%</div></div></div>`;
  }

  let bookSection = '';
  if (token && ev.source !== 'ticketmaster') {
    if (isPast) bookSection = '<div style="color:var(--muted);font-size:.9rem;"><i class="fa-solid fa-clock-rotate-left me-2"></i>This event has passed.</div>';
    else if (ev.status === 'CANCELLED') bookSection = '<div class="status-cancelled" style="padding:.7rem;font-size:.9rem;"><i class="fa-solid fa-ban me-2"></i>Event Cancelled</div>';
    else if (ev.status === 'FULL') bookSection = '<button class="btn-book" disabled><i class="fa-solid fa-user-slash me-2"></i>Event Full</button>';
    else if (userBooked) bookSection = '<div class="btn-booked"><i class="fa-solid fa-circle-check me-2"></i>You\'re Booked!</div>';
    else bookSection = '<button class="btn-book" id="bookBtn" onclick="bookEvent()"><i class="fa-solid fa-ticket me-2"></i>Book Now — ' + (ev.cost === 0 ? 'Free' : '£' + ev.cost.toFixed(2)) + '</button>';
  } else if (!token) {
    bookSection = '<a href="login.jsp" class="btn-login-book"><i class="fa-solid fa-right-to-bracket me-2"></i>Login to Book</a>';
  } else {
    bookSection = '<div style="color:var(--muted);font-size:.85rem;">External event — book via Ticketmaster.</div>';
  }

  const avg = ratingsData.averageScore || 0;
  const filledStars = Math.round(avg);
  const starsHtml = '<span class="star-gold">' + '&#9733;'.repeat(filledStars) + '</span><span class="star-empty">' + '&#9733;'.repeat(5-filledStars) + '</span>';
  const ratingsList = (ratingsData.ratings||[]).length > 0
    ? (ratingsData.ratings||[]).map(r => `
        <div class="rating-item">
          <div class="rating-stars"><span class="star-gold">${'&#9733;'.repeat(r.score)}</span><span class="star-empty">${'&#9733;'.repeat(5-r.score)}</span></div>
          <div class="rating-comment">${esc(r.comment)}</div>
          <div class="rating-date"><i class="fa-regular fa-clock me-1"></i>${new Date(r.ratedAt).toLocaleDateString('en-GB')}</div>
        </div>`).join('')
    : '<div style="color:var(--muted);font-size:.85rem;text-align:center;padding:1.5rem 0;"><i class="fa-solid fa-star fa-2x d-block mb-2" style="opacity:.2;"></i>No ratings yet. Be the first!</div>';

  const typeImgKeywords = {SPORT:'sport,stadium,athletics',CONCERT:'concert,music,stage',STUDY:'library,study,university',GAMING:'gaming,esports,controller',SIGHTSEEING:'travel,landmark,city',SOCIETY:'community,festival,social',OTHER:'event,people,gathering'};
  const imgKw = typeImgKeywords[tc] || 'event';
  const imgSeed = eventId.replace(/[^a-zA-Z0-9]/g,'').substring(0,8);
  const heroImg = 'https://loremflickr.com/900/300/' + imgKw + '?lock=' + imgSeed;
  document.getElementById('pageContent').innerHTML = `
    <div style="border-radius:16px;overflow:hidden;margin-bottom:1.5rem;position:relative;height:260px;">
      <img src="${heroImg}" alt="${esc(ev.title)}" style="width:100%;height:260px;object-fit:cover;display:block;" onerror="this.parentElement.style.display='none'">
      <div style="position:absolute;inset:0;background:linear-gradient(to bottom,transparent 30%,rgba(10,10,18,.92));"></div>
      <div style="position:absolute;bottom:1.25rem;left:1.5rem;right:1.5rem;">
        <div style="display:flex;flex-wrap:wrap;gap:.5rem;margin-bottom:.5rem;">${skid}<span class="type-badge type-${tc}">${tc}</span>${statusBadge}</div>
        <div style="font-size:1.6rem;font-weight:800;color:#fff;text-shadow:0 2px 8px rgba(0,0,0,.5);">${esc(ev.title)}</div>
      </div>
    </div>
    <div id="bookAlert" style="display:none;"></div>
    <div class="row g-4">
      <div class="col-lg-8">
        <div class="card-dark">
          <div class="d-flex flex-wrap gap-2 align-items-center mb-1">
            ${skid}<span class="type-badge type-${tc}">${tc}</span>${statusBadge}
            ${isPast ? '<span style="background:rgba(148,163,184,.1);color:var(--muted);border:1px solid var(--border);font-size:.68rem;font-weight:700;padding:.2rem .6rem;border-radius:20px;"><i class="fa-solid fa-clock-rotate-left me-1"></i>Past</span>' : ''}
          </div>
          <div class="event-title">${esc(ev.title)}</div>
          <div class="info-row"><i class="fa-regular fa-calendar"></i><div><strong>Date:</strong> ${dateStr}</div></div>
          <div class="info-row"><i class="fa-solid fa-location-dot"></i><div><strong>Venue:</strong> <a href="https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(ev.venue)}" target="_blank" style="color:var(--accent);text-decoration:none;">${esc(ev.venue)}<i class="fa-solid fa-arrow-up-right-from-square ms-1" style="font-size:.7rem;"></i></a></div></div>
          <div class="info-row"><i class="fa-solid fa-tag"></i><div><strong>Cost:</strong> ${cost}</div></div>
          <div class="info-row"><i class="fa-solid fa-users"></i><div><strong>Capacity:</strong> ${ev.maxParticipants > 0 ? ev.currentAttendees + ' / ' + ev.maxParticipants + ' attending' : 'Unlimited'}</div></div>
          ${ev.maxParticipants > 0 ? `<div class="capacity-bar-wrap mb-1"><div class="capacity-bar" style="width:${pct}%"></div></div><div style="color:var(--muted);font-size:.75rem;margin-bottom:1rem;">${pct}% full</div>` : ''}
          <div class="event-desc">${esc(ev.description)}</div>
        </div>
        ${weatherHtml}
        <div class="card-dark">
          <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:1rem;">
            <div>
              <div style="font-size:.75rem;font-weight:700;color:var(--muted);text-transform:uppercase;letter-spacing:.08em;margin-bottom:.3rem;"><i class="fa-solid fa-star me-2"></i>Ratings (${ratingsData.totalRatings})</div>
              ${avg > 0 ? '<div class="avg-score">' + avg.toFixed(1) + '</div><div class="stars-display">' + starsHtml + '</div>' : '<div style="color:var(--muted);font-size:.85rem;">No ratings yet</div>'}
            </div>
          </div>
          ${ratingsList}
        </div>
      </div>
      <div class="col-lg-4">
        <div class="book-card">
          <div class="book-card-title"><i class="fa-solid fa-ticket me-2"></i>Reserve Your Spot</div>
          ${bookSection}
        </div>
      </div>
    </div>`;
}

async function bookEvent() {
  const btn = document.getElementById('bookBtn');
  btn.disabled = true; btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-2"></i>Booking…';
  try {
    const res = await fetch('/api/bookings', {method:'POST', headers:{'Content-Type':'application/json','Authorization':'Bearer '+token}, body:JSON.stringify({eventId})});
    const data = await res.json();
    const alertEl = document.getElementById('bookAlert');
    if (res.ok) {
      alertEl.className = 'alert-success-custom'; alertEl.style.display = 'block';
      alertEl.innerHTML = '<i class="fa-solid fa-circle-check me-2"></i>Booking confirmed! ID: ' + data.bookingId;
      btn.outerHTML = '<div class="btn-booked"><i class="fa-solid fa-circle-check me-2"></i>You\'re Booked!</div>';
    } else {
      alertEl.className = 'alert-danger-custom'; alertEl.style.display = 'block';
      alertEl.innerHTML = '<i class="fa-solid fa-circle-xmark me-2"></i>' + (data.message || 'Booking failed');
      btn.disabled = false; btn.innerHTML = '<i class="fa-solid fa-ticket me-2"></i>Book Now';
    }
  } catch(err) {
    const alertEl = document.getElementById('bookAlert');
    alertEl.className = 'alert-danger-custom'; alertEl.style.display = 'block';
    alertEl.innerHTML = '<i class="fa-solid fa-circle-xmark me-2"></i>Network error: ' + err.message;
    document.getElementById('bookBtn').disabled = false;
    document.getElementById('bookBtn').innerHTML = '<i class="fa-solid fa-ticket me-2"></i>Book Now';
  }
}
async function loadNearbyEvents(lat, lon) {
  try {
    const res = await fetch('/api/events/nearby?lat=' + lat + '&lon=' + lon);
    if (!res.ok) return;
    const data = await res.json();
    const nearby = (data.events || []).filter(e => e.eventId !== eventId).slice(0, 6);
    if (nearby.length === 0) return;
    const html = `<div style="margin-top:2rem;">
      <div style="font-size:.75rem;font-weight:700;color:var(--muted);text-transform:uppercase;letter-spacing:.08em;margin-bottom:1rem;display:flex;align-items:center;gap:.5rem;">
        <i class="fa-solid fa-location-dot" style="color:var(--accent);"></i>Nearby Events via Ticketmaster
      </div>
      ${nearby.map(e => {
        const d = e.date ? new Date(e.date).toLocaleDateString('en-GB',{day:'numeric',month:'short',year:'numeric'}) : 'TBA';
        const price = e.cost > 0 ? '£' + e.cost.toFixed(2) : 'Free';
        return `<div style="background:var(--surface2);border:1px solid var(--border);border-radius:12px;padding:.9rem 1rem;margin-bottom:.6rem;display:flex;justify-content:space-between;align-items:center;gap:1rem;flex-wrap:wrap;">
          <div>
            <div style="font-weight:700;font-size:.9rem;color:var(--text);">${esc(e.title)}</div>
            <div style="color:var(--muted);font-size:.75rem;margin-top:.2rem;"><i class="fa-regular fa-calendar me-1"></i>${d} &bull; <i class="fa-solid fa-location-dot me-1"></i>${esc(e.venue)}</div>
          </div>
          <span style="background:rgba(124,58,237,.15);color:#a78bfa;border:1px solid rgba(124,58,237,.3);font-size:.72rem;font-weight:700;padding:.2rem .6rem;border-radius:20px;white-space:nowrap;">${price}</span>
        </div>`;
      }).join('')}
    </div>`;
    document.getElementById('pageContent').insertAdjacentHTML('beforeend', html);
  } catch(e) { /* silently fail */ }
}
function esc(str) { return (str||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }
</script>
</body>
</html>
