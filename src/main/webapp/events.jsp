<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Browse Events — NTU Meet-Up</title>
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
    .btn-nav-accent{background:linear-gradient(135deg,var(--accent),var(--accent2));border:none;color:white;padding:.35rem .9rem;border-radius:8px;font-size:.82rem;font-weight:600;text-decoration:none;cursor:pointer;transition:all .2s;}
    .btn-nav-accent:hover{box-shadow:0 4px 16px var(--glow);color:white;}
    /* filter bar */
    .filter-bar{background:var(--surface);border:1px solid var(--border);border-radius:16px;padding:1.25rem 1.5rem;margin-bottom:1.5rem;}
    .filter-label{color:var(--muted);font-size:.78rem;font-weight:700;text-transform:uppercase;letter-spacing:.06em;margin-bottom:.4rem;}
    .form-control,.form-select{background:var(--surface2);border:1px solid var(--border);color:var(--text);border-radius:9px;padding:.5rem .85rem;font-size:.88rem;transition:all .2s;width:100%;}
    .form-control:focus,.form-select:focus{background:var(--surface2);border-color:var(--accent);color:var(--text);box-shadow:0 0 0 3px rgba(124,58,237,.2);outline:none;}
    .form-control::placeholder{color:#4a4a6a;}
    .form-select option{background:var(--surface2);}
    .btn-search{background:linear-gradient(135deg,var(--accent),var(--accent2));border:none;color:white;padding:.5rem 1.4rem;border-radius:9px;font-size:.88rem;font-weight:600;cursor:pointer;transition:all .2s;}
    .btn-search:hover{box-shadow:0 4px 16px var(--glow);}
    .btn-clear{background:transparent;border:1px solid var(--border);color:var(--muted);padding:.5rem .9rem;border-radius:9px;font-size:.88rem;cursor:pointer;transition:all .2s;}
    .btn-clear:hover{border-color:var(--accent);color:var(--text);}
    .form-check-input{background-color:var(--surface2);border-color:var(--border);} .form-check-input:checked{background-color:var(--accent);border-color:var(--accent);}
    .form-check-label{color:var(--muted);font-size:.85rem;}
    /* results header */
    .results-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;}
    .results-title{font-size:1.1rem;font-weight:700;}
    .count-badge{background:rgba(124,58,237,.2);color:#a78bfa;border:1px solid rgba(124,58,237,.3);padding:.15rem .6rem;border-radius:20px;font-size:.78rem;font-weight:700;margin-left:.5rem;}
    .source-label{color:var(--muted);font-size:.8rem;}
    /* event cards */
    .event-card{background:var(--surface);border:1px solid var(--border);border-radius:16px;overflow:hidden;transition:all .25s;height:100%;display:flex;flex-direction:column;}
    .event-card:hover{transform:translateY(-5px);border-color:var(--accent);box-shadow:0 12px 40px rgba(124,58,237,.2);}
    .event-card-img{width:100%;height:160px;object-fit:cover;display:block;background:var(--surface2);}
    .event-card-img-wrap{position:relative;height:160px;overflow:hidden;}
    .event-card-img-overlay{position:absolute;inset:0;background:linear-gradient(to bottom,transparent 40%,rgba(10,10,18,.85));pointer-events:none;}
    .event-card-body{padding:1.25rem;flex:1;}
    .event-card-footer{padding:.85rem 1.25rem;border-top:1px solid var(--border);display:flex;justify-content:space-between;align-items:center;}
    .type-badge{font-size:.68rem;font-weight:700;padding:.2rem .65rem;border-radius:20px;text-transform:uppercase;letter-spacing:.06em;}
    .type-SPORT{background:rgba(16,185,129,.15);color:#10b981;border:1px solid rgba(16,185,129,.3);}
    .type-CONCERT{background:rgba(239,68,68,.15);color:#f87171;border:1px solid rgba(239,68,68,.3);}
    .type-STUDY{background:rgba(79,70,229,.15);color:#818cf8;border:1px solid rgba(79,70,229,.3);}
    .type-SOCIETY{background:rgba(6,182,212,.15);color:#22d3ee;border:1px solid rgba(6,182,212,.3);}
    .type-SIGHTSEEING{background:rgba(245,158,11,.15);color:#fbbf24;border:1px solid rgba(245,158,11,.3);}
    .type-GAMING{background:rgba(124,58,237,.15);color:#a78bfa;border:1px solid rgba(124,58,237,.3);}
    .type-OTHER{background:rgba(148,163,184,.15);color:#94a3b8;border:1px solid rgba(148,163,184,.3);}
    .badge-ticketmaster{background:rgba(233,30,99,.15);color:#f472b6;border:1px solid rgba(233,30,99,.3);font-size:.68rem;font-weight:700;padding:.15rem .55rem;border-radius:20px;}
    .status-open{background:rgba(16,185,129,.15);color:#10b981;border:1px solid rgba(16,185,129,.3);font-size:.68rem;font-weight:700;padding:.15rem .55rem;border-radius:20px;}
    .status-full{background:rgba(245,158,11,.15);color:#fbbf24;border:1px solid rgba(245,158,11,.3);font-size:.68rem;font-weight:700;padding:.15rem .55rem;border-radius:20px;}
    .status-cancelled{background:rgba(148,163,184,.15);color:#94a3b8;border:1px solid rgba(148,163,184,.3);font-size:.68rem;font-weight:700;padding:.15rem .55rem;border-radius:20px;}
    .card-title-text{font-size:.95rem;font-weight:700;color:var(--text);margin:.55rem 0 .35rem;}
    .card-meta{color:var(--muted);font-size:.78rem;margin-bottom:.25rem;}
    .card-desc{color:var(--muted);font-size:.8rem;line-height:1.5;}
    .cost-free{color:var(--success);font-weight:700;font-size:.88rem;}
    .cost-paid{color:var(--text);font-weight:600;font-size:.88rem;}
    .btn-detail{background:transparent;border:1px solid var(--accent);color:var(--accent);padding:.28rem .85rem;border-radius:8px;font-size:.8rem;font-weight:600;text-decoration:none;transition:all .2s;}
    .btn-detail:hover{background:var(--accent);color:white;}
    /* no results */
    .no-results{text-align:center;padding:5rem 0;}
    .no-results i{font-size:3rem;color:var(--border);margin-bottom:1rem;}
    .no-results p{color:var(--muted);}
  </style>
</head>
<body>
<nav class="navbar">
  <div class="container d-flex justify-content-between align-items-center gap-2 flex-wrap">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
    <div class="d-flex gap-2" id="navActions">
      <a href="login.jsp" class="btn-nav">Login</a>
      <a href="register.jsp" class="btn-nav-accent">Register</a>
    </div>
  </div>
</nav>

<div class="container py-4">
  <div class="filter-bar">
    <div class="row g-2 align-items-end">
      <div class="col-6 col-md-2">
        <div class="filter-label"><i class="fa-solid fa-tag me-1"></i>Type</div>
        <select id="filterType" class="form-select">
          <option value="">All Types</option>
          <option>SPORT</option><option>CONCERT</option><option>STUDY</option>
          <option>SOCIETY</option><option>SIGHTSEEING</option><option>GAMING</option><option>OTHER</option>
        </select>
      </div>
      <div class="col-6 col-md-2">
        <div class="filter-label"><i class="fa-solid fa-location-dot me-1"></i>Venue</div>
        <input id="filterVenue" type="text" class="form-control" placeholder="City or venue">
      </div>
      <div class="col-6 col-md-2">
        <div class="filter-label"><i class="fa-regular fa-calendar me-1"></i>Date</div>
        <input id="filterDate" type="date" class="form-control">
      </div>
      <div class="col-6 col-md-3">
        <div class="filter-label"><i class="fa-solid fa-magnifying-glass me-1"></i>Keyword</div>
        <input id="filterKeyword" type="text" class="form-control" placeholder="Search title or description">
      </div>
      <div class="col-6 col-md-1 d-flex align-items-end pb-1">
        <div class="form-check mb-0">
          <input id="filterFree" type="checkbox" class="form-check-input">
          <label class="form-check-label" for="filterFree">Free</label>
        </div>
      </div>
      <div class="col-6 col-md-2 d-flex gap-2 align-items-end">
        <button class="btn-search" onclick="searchEvents()"><i class="fa-solid fa-magnifying-glass me-1"></i>Search</button>
        <button class="btn-clear" onclick="clearFilters()"><i class="fa-solid fa-xmark"></i></button>
      </div>
    </div>
  </div>

  <div class="results-header">
    <div class="results-title"><i class="fa-solid fa-calendar-days me-2" style="color:var(--accent);"></i>Events <span id="resultCount" class="count-badge"></span></div>
    <div class="source-label" id="sourceLabel"></div>
  </div>

  <div id="alertBox" class="mb-3" style="display:none;background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.3);color:#f87171;padding:.75rem 1rem;border-radius:10px;"></div>
  <div id="eventGrid" class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4"></div>
  <div id="noResults" class="no-results" style="display:none;">
    <i class="fa-solid fa-calendar-xmark"></i>
    <p>No events match your search.<br>Try different filters or <a href="create-event.jsp" style="color:var(--accent);">create one</a>!</p>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
if (sessionStorage.getItem('token')) {
  document.getElementById('navActions').innerHTML =
    '<a href="dashboard.jsp" class="btn-nav"><i class="fa-solid fa-gauge me-1"></i>Dashboard</a>' +
    '<a href="create-event.jsp" class="btn-nav-accent"><i class="fa-solid fa-plus me-1"></i>Create Event</a>';
}

async function searchEvents() {
  const params = new URLSearchParams();
  const type = document.getElementById('filterType').value;
  const venue = document.getElementById('filterVenue').value.trim();
  const date = document.getElementById('filterDate').value;
  const keyword = document.getElementById('filterKeyword').value.trim();
  const free = document.getElementById('filterFree').checked;
  if (type) params.set('type', type);
  if (venue) params.set('venue', venue);
  if (date) params.set('date', date);
  if (keyword) params.set('keyword', keyword);
  if (free) params.set('free', 'true');
  document.getElementById('eventGrid').innerHTML = '<div class="col-12 text-center py-5"><div class="spinner-border" style="color:var(--accent)"></div></div>';
  document.getElementById('noResults').style.display = 'none';
  document.getElementById('alertBox').style.display = 'none';
  try {
    const res = await fetch('/api/events?' + params.toString());
    if (!res.ok) throw new Error('HTTP ' + res.status);
    renderEvents(await res.json());
  } catch(err) {
    document.getElementById('alertBox').textContent = 'Search failed: ' + err.message;
    document.getElementById('alertBox').style.display = 'block';
    document.getElementById('eventGrid').innerHTML = '';
  }
}

function renderEvents(data) {
  const grid = document.getElementById('eventGrid');
  const events = data.events || [];
  grid.innerHTML = '';
  document.getElementById('resultCount').textContent = events.length;
  document.getElementById('sourceLabel').textContent =
    data.ticketmaster > 0 ? data.ticketmaster + ' from Ticketmaster · ' + data.internal + ' internal' : data.internal + ' internal events';
  if (events.length === 0) { document.getElementById('noResults').style.display = 'block'; return; }
  const typeImgKeywords = {SPORT:'sport,stadium,athletics',CONCERT:'concert,music,stage',STUDY:'library,study,university',GAMING:'gaming,esports,controller',SIGHTSEEING:'travel,landmark,city',SOCIETY:'community,festival,social',OTHER:'event,people,gathering'};
  events.forEach(ev => {
    const tc = ev.type || 'OTHER';
    const isTM = ev.source === 'ticketmaster';
    const tmBadge = isTM ? '<span class="badge-ticketmaster ms-1">Ticketmaster</span>' : '';
    const cost = ev.cost === 0 ? '<span class="cost-free">Free</span>' : '<span class="cost-paid">£' + ev.cost.toFixed(2) + '</span>';
    const statusBadge = ev.status === 'OPEN' ? '<span class="status-open">Open</span>' : ev.status === 'FULL' ? '<span class="status-full">Full</span>' : '<span class="status-cancelled">Cancelled</span>';
    const date = ev.date ? new Date(ev.date).toLocaleDateString('en-GB',{day:'numeric',month:'short',year:'numeric'}) : 'TBA';
    const detailBtn = isTM
      ? '<span class="btn-detail" style="opacity:.5;cursor:default;">External</span>'
      : '<a href="event-detail.jsp?id=' + ev.eventId + '" class="btn-detail">Details</a>';
    const imgKw = typeImgKeywords[tc] || 'event,people';
    const imgSeed = ev.eventId ? ev.eventId.replace(/[^a-zA-Z0-9]/g,'').substring(0,8) : Math.random().toString(36).substring(2,10);
    const imgUrl = 'https://loremflickr.com/400/160/' + imgKw + '?lock=' + imgSeed;
    grid.innerHTML += `
      <div class="col">
        <div class="event-card">
          <div class="event-card-img-wrap">
            <img class="event-card-img" src="${imgUrl}" alt="${esc(ev.title)}" loading="lazy" onerror="this.style.display='none'">
            <div class="event-card-img-overlay"></div>
          </div>
          <div class="event-card-body">
            <div class="d-flex justify-content-between align-items-start">
              <div><span class="type-badge type-${tc}">${tc}</span>${tmBadge}</div>
              ${statusBadge}
            </div>
            <div class="card-title-text">${esc(ev.title)}</div>
            <div class="card-meta"><i class="fa-regular fa-calendar me-1"></i>${date}</div>
            <div class="card-meta"><i class="fa-solid fa-location-dot me-1"></i>${esc(ev.venue)}</div>
            <div class="card-desc">${esc((ev.description||'').substring(0,90))}${(ev.description||'').length>90?'…':''}</div>
          </div>
          <div class="event-card-footer">${cost}${detailBtn}</div>
        </div>
      </div>`;
  });
}

function clearFilters() {
  ['filterType','filterVenue','filterDate','filterKeyword'].forEach(id => {
    const el = document.getElementById(id);
    if (el.tagName === 'SELECT') el.selectedIndex = 0; else el.value = '';
  });
  document.getElementById('filterFree').checked = false;
  searchEvents();
}
function esc(str) { return (str||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;'); }
searchEvents();
</script>
</body>
</html>
