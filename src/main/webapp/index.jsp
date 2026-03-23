<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>NTU Meet-Up — Student Events</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
  <style>
    :root {
      --bg: #0a0a12; --surface: #12121e; --surface2: #1c1c2e; --border: #2a2a45;
      --accent: #7c3aed; --accent2: #4f46e5; --glow: rgba(124,58,237,0.35);
      --text: #e2e8f0; --muted: #94a3b8; --success: #10b981; --warning: #f59e0b; --danger: #ef4444;
    }
    * { box-sizing: border-box; }
    body { background: var(--bg); color: var(--text); font-family: 'Segoe UI', system-ui, sans-serif; margin: 0; }
    ::-webkit-scrollbar { width: 6px; } ::-webkit-scrollbar-track { background: var(--bg); } ::-webkit-scrollbar-thumb { background: var(--accent); border-radius: 3px; }

    /* NAV */
    .navbar { background: rgba(10,10,18,0.85); backdrop-filter: blur(20px); border-bottom: 1px solid var(--border); padding: 1rem 0; position: sticky; top: 0; z-index: 100; }
    .navbar-brand { font-size: 1.4rem; font-weight: 800; background: linear-gradient(135deg, #a78bfa, #818cf8); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }
    .btn-nav-outline { background: transparent; border: 1px solid var(--border); color: var(--muted); padding: .4rem 1rem; border-radius: 8px; font-size: .85rem; text-decoration: none; transition: all .2s; }
    .btn-nav-outline:hover { border-color: var(--accent); color: var(--text); background: rgba(124,58,237,.1); }
    .btn-nav-primary { background: linear-gradient(135deg, var(--accent), var(--accent2)); color: white; padding: .4rem 1.2rem; border-radius: 8px; font-size: .85rem; font-weight: 600; text-decoration: none; border: none; transition: all .2s; }
    .btn-nav-primary:hover { box-shadow: 0 0 20px var(--glow); color: white; transform: translateY(-1px); }

    /* HERO */
    .hero { position: relative; overflow: hidden; padding: 7rem 0 5rem; text-align: center; }
    .hero::before { content: ''; position: absolute; inset: 0; background: radial-gradient(ellipse 80% 60% at 50% 0%, rgba(124,58,237,.25) 0%, transparent 70%); pointer-events: none; }
    .hero-grid { position: absolute; inset: 0; background-image: linear-gradient(rgba(124,58,237,.05) 1px, transparent 1px), linear-gradient(90deg, rgba(124,58,237,.05) 1px, transparent 1px); background-size: 60px 60px; pointer-events: none; }
    .hero h1 { font-size: clamp(2.2rem, 5vw, 3.8rem); font-weight: 900; background: linear-gradient(135deg, #fff 0%, #a78bfa 50%, #818cf8 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; line-height: 1.15; margin-bottom: 1.2rem; }
    .hero p { font-size: 1.15rem; color: var(--muted); max-width: 560px; margin: 0 auto 2.5rem; }
    .btn-hero { background: linear-gradient(135deg, var(--accent), var(--accent2)); color: white; padding: .85rem 2.5rem; border-radius: 12px; font-size: 1.05rem; font-weight: 700; text-decoration: none; border: none; display: inline-block; transition: all .25s; box-shadow: 0 8px 32px var(--glow); }
    .btn-hero:hover { transform: translateY(-3px); box-shadow: 0 16px 48px var(--glow); color: white; }
    .btn-hero-outline { background: transparent; border: 1px solid var(--border); color: var(--text); padding: .85rem 2rem; border-radius: 12px; font-size: 1.05rem; font-weight: 600; text-decoration: none; transition: all .25s; }
    .btn-hero-outline:hover { border-color: var(--accent); background: rgba(124,58,237,.1); color: white; }

    /* STATS BAR */
    .stats-bar { background: var(--surface); border-top: 1px solid var(--border); border-bottom: 1px solid var(--border); padding: 1.5rem 0; }
    .stat-item { text-align: center; }
    .stat-item .num { font-size: 2rem; font-weight: 800; background: linear-gradient(135deg, #a78bfa, #818cf8); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }
    .stat-item .lbl { font-size: .8rem; color: var(--muted); text-transform: uppercase; letter-spacing: .08em; margin-top: .1rem; }

    /* SECTION */
    .section-title { font-size: 1.5rem; font-weight: 700; color: var(--text); margin-bottom: 1.5rem; }
    .section-title span { color: var(--accent); }

    /* EVENT CARDS */
    .event-card { background: var(--surface); border: 1px solid var(--border); border-radius: 16px; overflow: hidden; transition: all .25s; height: 100%; display: flex; flex-direction: column; }
    .event-card:hover { transform: translateY(-5px); border-color: var(--accent); box-shadow: 0 12px 40px rgba(124,58,237,.2); }
    .event-card-body { padding: 1.4rem; flex: 1; }
    .event-card-footer { padding: .9rem 1.4rem; border-top: 1px solid var(--border); display: flex; justify-content: space-between; align-items: center; }
    .type-badge { font-size: .7rem; font-weight: 700; padding: .25rem .7rem; border-radius: 20px; text-transform: uppercase; letter-spacing: .06em; }
    .type-SPORT { background: rgba(16,185,129,.15); color: #10b981; border: 1px solid rgba(16,185,129,.3); }
    .type-CONCERT { background: rgba(239,68,68,.15); color: #f87171; border: 1px solid rgba(239,68,68,.3); }
    .type-STUDY { background: rgba(79,70,229,.15); color: #818cf8; border: 1px solid rgba(79,70,229,.3); }
    .type-SOCIETY { background: rgba(6,182,212,.15); color: #22d3ee; border: 1px solid rgba(6,182,212,.3); }
    .type-SIGHTSEEING { background: rgba(245,158,11,.15); color: #fbbf24; border: 1px solid rgba(245,158,11,.3); }
    .type-GAMING { background: rgba(124,58,237,.15); color: #a78bfa; border: 1px solid rgba(124,58,237,.3); }
    .type-OTHER { background: rgba(148,163,184,.15); color: #94a3b8; border: 1px solid rgba(148,163,184,.3); }
    .badge-skiddle { background: rgba(233,30,99,.15); color: #f472b6; border: 1px solid rgba(233,30,99,.3); font-size: .7rem; font-weight: 700; padding: .2rem .6rem; border-radius: 20px; }
    .status-open { background: rgba(16,185,129,.15); color: #10b981; border: 1px solid rgba(16,185,129,.3); font-size: .7rem; font-weight: 700; padding: .2rem .6rem; border-radius: 20px; }
    .status-full { background: rgba(245,158,11,.15); color: #fbbf24; border: 1px solid rgba(245,158,11,.3); font-size: .7rem; font-weight: 700; padding: .2rem .6rem; border-radius: 20px; }
    .card-title-text { font-size: 1rem; font-weight: 700; color: var(--text); margin: .6rem 0 .4rem; }
    .card-meta { color: var(--muted); font-size: .8rem; margin-bottom: .3rem; }
    .card-desc { color: var(--muted); font-size: .82rem; line-height: 1.5; }
    .cost-free { color: var(--success); font-weight: 700; font-size: .9rem; }
    .cost-paid { color: var(--text); font-weight: 600; font-size: .9rem; }
    .btn-detail { background: transparent; border: 1px solid var(--accent); color: var(--accent); padding: .3rem .9rem; border-radius: 8px; font-size: .82rem; font-weight: 600; text-decoration: none; transition: all .2s; }
    .btn-detail:hover { background: var(--accent); color: white; }

    /* FOOTER */
    footer { background: var(--surface); border-top: 1px solid var(--border); padding: 2rem 0; text-align: center; color: var(--muted); font-size: .82rem; }
    footer .brand { background: linear-gradient(135deg, #a78bfa, #818cf8); -webkit-background-clip: text; -webkit-text-fill-color: transparent; font-weight: 700; }
  </style>
</head>
<body>

<nav class="navbar">
  <div class="container d-flex justify-content-between align-items-center">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
    <div class="d-flex gap-2">
      <a href="events.jsp" class="btn-nav-outline">Browse Events</a>
      <a href="login.jsp" class="btn-nav-outline">Login</a>
      <a href="register.jsp" class="btn-nav-primary">Get Started</a>
    </div>
  </div>
</nav>

<div class="hero">
  <div class="hero-grid"></div>
  <div class="container position-relative">
    <div class="mb-3">
      <span style="background:rgba(124,58,237,.15);color:#a78bfa;border:1px solid rgba(124,58,237,.3);padding:.3rem 1rem;border-radius:20px;font-size:.8rem;font-weight:600;">
        <i class="fa-solid fa-sparkles me-1"></i> NTU Student Events Platform
      </span>
    </div>
    <h1>Connect. Explore.<br>Attend Together.</h1>
    <p>Discover student-organised meet-ups and public events at Nottingham Trent University. From sports to gaming nights.</p>
    <div class="d-flex gap-3 justify-content-center flex-wrap">
      <a href="events.jsp" class="btn-hero"><i class="fa-solid fa-compass me-2"></i>Explore Events</a>
      <a href="register.jsp" class="btn-hero-outline"><i class="fa-solid fa-user-plus me-2"></i>Join Now</a>
    </div>
  </div>
</div>

<div class="stats-bar">
  <div class="container">
    <div class="row g-4">
      <div class="col-6 col-md-3"><div class="stat-item"><div class="num" id="statEvents">—</div><div class="lbl">Active Events</div></div></div>
      <div class="col-6 col-md-3"><div class="stat-item"><div class="num">5+</div><div class="lbl">Event Types</div></div></div>
      <div class="col-6 col-md-3"><div class="stat-item"><div class="num">Free</div><div class="lbl">To Join</div></div></div>
      <div class="col-6 col-md-3"><div class="stat-item"><div class="num">24/7</div><div class="lbl">Available</div></div></div>
    </div>
  </div>
</div>

<div class="container py-5">
  <div class="d-flex justify-content-between align-items-center mb-4">
    <h2 class="section-title mb-0">Upcoming <span>Events</span></h2>
    <a href="events.jsp" class="btn-nav-outline" style="font-size:.85rem;">View All <i class="fa-solid fa-arrow-right ms-1"></i></a>
  </div>
  <div id="eventGrid" class="row row-cols-1 row-cols-md-3 g-4">
    <div class="col-12 text-center py-5">
      <div class="spinner-border" style="color:var(--accent)"></div>
    </div>
  </div>
  <div id="errorMsg" class="alert mt-3" style="background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.3);color:#f87171;border-radius:12px;display:none;"></div>
</div>

<footer>
  <div class="container">
    <span class="brand"><i class="fa-solid fa-calendar-star me-1"></i>NTU Meet-Up</span>
    <span class="mx-2">|</span> ISYS40061 Service-Oriented Cloud Technologies
    <span class="mx-2">|</span> Dr Taha Osman
  </div>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
function escHtml(str) { return (str||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }

const TYPE_CLASS = { SPORT:'SPORT', CONCERT:'CONCERT', STUDY:'STUDY', SOCIETY:'SOCIETY', SIGHTSEEING:'SIGHTSEEING', GAMING:'GAMING', OTHER:'OTHER' };

async function loadFeaturedEvents() {
  try {
    const res  = await fetch('/api/events');
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const data = await res.json();
    const events = (data.events || []).filter(e => e.status === 'OPEN').slice(0, 6);
    document.getElementById('statEvents').textContent = events.length;
    const grid = document.getElementById('eventGrid');
    grid.innerHTML = '';
    if (events.length === 0) {
      grid.innerHTML = '<p class="text-center col-12" style="color:var(--muted)">No upcoming events. <a href="login.jsp" style="color:var(--accent)">Login</a> to create one!</p>';
      return;
    }
    events.forEach(ev => {
      const tc   = TYPE_CLASS[ev.type] || 'OTHER';
      const skid = ev.source === 'ticketmaster' ? '<span class="badge-skiddle ms-1">Ticketmaster</span>' : '';
      const cost = ev.cost === 0 ? '<span class="cost-free">Free</span>' : '<span class="cost-paid">£' + ev.cost.toFixed(2) + '</span>';
      const date = ev.date ? new Date(ev.date).toLocaleDateString('en-GB',{weekday:'short',day:'numeric',month:'short',year:'numeric'}) : 'TBA';
      const status = ev.status === 'OPEN' ? '<span class="status-open">Open</span>' : '<span class="status-full">Full</span>';
      grid.innerHTML += `
        <div class="col">
          <div class="event-card">
            <div class="event-card-body">
              <div class="d-flex justify-content-between align-items-start">
                <div><span class="type-badge type-${tc}">${ev.type}</span>${skid}</div>
                ${status}
              </div>
              <div class="card-title-text">${escHtml(ev.title)}</div>
              <div class="card-meta"><i class="fa-regular fa-calendar me-1"></i>${date}</div>
              <div class="card-meta"><i class="fa-solid fa-location-dot me-1"></i>${escHtml(ev.venue)}</div>
              <div class="card-desc">${escHtml((ev.description||'').substring(0,90))}${(ev.description||'').length>90?'…':''}</div>
            </div>
            <div class="event-card-footer">
              ${cost}
              <a href="event-detail.jsp?id=${ev.eventId}" class="btn-detail">View Details</a>
            </div>
          </div>
        </div>`;
    });
  } catch (err) {
    const em = document.getElementById('errorMsg');
    em.textContent = 'Could not load events: ' + err.message;
    em.style.display = 'block';
    document.getElementById('eventGrid').innerHTML = '';
  }
}
loadFeaturedEvents();
</script>
</body>
</html>
