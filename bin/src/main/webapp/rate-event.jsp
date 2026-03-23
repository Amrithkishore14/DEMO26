<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Rate Event — NTU Meet-Up</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
  <style>
    :root{--bg:#0a0a12;--surface:#12121e;--surface2:#1c1c2e;--border:#2a2a45;--accent:#7c3aed;--accent2:#4f46e5;--glow:rgba(124,58,237,.35);--text:#e2e8f0;--muted:#94a3b8;--success:#10b981;--warning:#f59e0b;--danger:#ef4444;}
    *{box-sizing:border-box;} body{background:var(--bg);color:var(--text);font-family:'Segoe UI',system-ui,sans-serif;min-height:100vh;display:flex;flex-direction:column;margin:0;}
    ::-webkit-scrollbar{width:6px;} ::-webkit-scrollbar-track{background:var(--bg);} ::-webkit-scrollbar-thumb{background:var(--accent);border-radius:3px;}
    .navbar{background:rgba(10,10,18,.9);backdrop-filter:blur(20px);border-bottom:1px solid var(--border);padding:.9rem 0;}
    .navbar-brand{font-size:1.3rem;font-weight:800;background:linear-gradient(135deg,#a78bfa,#818cf8);-webkit-background-clip:text;-webkit-text-fill-color:transparent;text-decoration:none;}
    .btn-nav{background:transparent;border:1px solid var(--border);color:var(--muted);padding:.35rem .9rem;border-radius:8px;font-size:.82rem;text-decoration:none;transition:all .2s;cursor:pointer;}
    .btn-nav:hover{border-color:var(--accent);color:var(--text);}
    .main-wrap{flex:1;display:flex;align-items:center;justify-content:center;padding:3rem 1rem;position:relative;overflow:hidden;}
    .main-wrap::before{content:'';position:absolute;inset:0;background:radial-gradient(ellipse 60% 50% at 50% 50%, rgba(245,158,11,.08) 0%, transparent 70%);pointer-events:none;}
    .rate-card{background:var(--surface);border:1px solid var(--border);border-radius:20px;padding:2.5rem;width:100%;max-width:500px;position:relative;}
    .rate-icon{width:56px;height:56px;background:linear-gradient(135deg,#f59e0b,#fbbf24);border-radius:14px;display:flex;align-items:center;justify-content:center;margin:0 auto 1.5rem;font-size:1.4rem;color:white;box-shadow:0 8px 24px rgba(245,158,11,.4);}
    .rate-title{font-size:1.5rem;font-weight:800;text-align:center;margin-bottom:.3rem;}
    .event-name-label{color:var(--accent);text-align:center;font-size:.95rem;font-weight:600;margin-bottom:2rem;min-height:1.4rem;}
    .form-label{color:var(--muted);font-size:.83rem;font-weight:600;margin-bottom:.5rem;display:block;}
    .star-row{display:flex;justify-content:center;gap:.5rem;margin:1rem 0;}
    .star-btn{background:none;border:none;font-size:2.5rem;color:var(--border);cursor:pointer;transition:all .15s;line-height:1;padding:.1rem;}
    .star-btn:hover,.star-btn.active{color:#fbbf24;transform:scale(1.15);}
    .score-label{text-align:center;color:var(--muted);font-size:.85rem;margin-bottom:1.25rem;min-height:1.2rem;}
    .form-control{background:var(--surface2);border:1px solid var(--border);color:var(--text);border-radius:10px;padding:.7rem 1rem;font-size:.92rem;transition:all .2s;width:100%;resize:vertical;}
    .form-control:focus{background:var(--surface2);border-color:var(--accent);color:var(--text);box-shadow:0 0 0 3px rgba(124,58,237,.2);outline:none;}
    .form-control::placeholder{color:#4a4a6a;}
    .btn-submit{background:linear-gradient(135deg,#f59e0b,#fbbf24);border:none;color:white;padding:.85rem;border-radius:12px;font-size:1rem;font-weight:700;width:100%;cursor:pointer;transition:all .25s;margin-top:.75rem;box-shadow:0 4px 16px rgba(245,158,11,.3);}
    .btn-submit:hover{box-shadow:0 8px 24px rgba(245,158,11,.45);transform:translateY(-2px);}
    .btn-submit:disabled{opacity:.6;cursor:not-allowed;transform:none;}
    .alert-custom{border-radius:10px;padding:.75rem 1rem;font-size:.875rem;margin-bottom:1rem;}
    .alert-danger-custom{background:rgba(239,68,68,.1);border:1px solid rgba(239,68,68,.3);color:#f87171;}
    .alert-success-custom{background:rgba(16,185,129,.1);border:1px solid rgba(16,185,129,.3);color:#6ee7b7;}
    .alert-warning-custom{background:rgba(245,158,11,.1);border:1px solid rgba(245,158,11,.3);color:#fbbf24;}
    .back-link{color:var(--muted);text-align:center;font-size:.875rem;margin-top:1.25rem;}
    .back-link a{color:var(--accent);text-decoration:none;font-weight:600;}
    .mb-3{margin-bottom:1rem;} .mb-4{margin-bottom:1.5rem;}
  </style>
</head>
<body>
<nav class="navbar">
  <div class="container d-flex justify-content-between align-items-center gap-2">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
    <div class="d-flex gap-2">
      <a href="my-bookings.jsp" class="btn-nav"><i class="fa-solid fa-ticket me-1"></i>My Bookings</a>
      <button class="btn-nav" onclick="logout()"><i class="fa-solid fa-right-from-bracket me-1"></i>Logout</button>
    </div>
  </div>
</nav>

<div class="main-wrap">
  <div class="rate-card">
    <div class="rate-icon"><i class="fa-solid fa-star"></i></div>
    <div class="rate-title">Rate This Event</div>
    <div class="event-name-label" id="eventTitle"><i class="fa-solid fa-spinner fa-spin"></i></div>
    <div id="alertBox" class="alert-custom" style="display:none;"></div>
    <form id="rateForm" novalidate>
      <div class="mb-3">
        <label class="form-label" style="text-align:center;display:block;"><i class="fa-solid fa-star me-1"></i>Your Rating <span style="color:var(--danger);">*</span></label>
        <div class="star-row" id="starRow">
          <button type="button" class="star-btn" data-val="1">&#9733;</button>
          <button type="button" class="star-btn" data-val="2">&#9733;</button>
          <button type="button" class="star-btn" data-val="3">&#9733;</button>
          <button type="button" class="star-btn" data-val="4">&#9733;</button>
          <button type="button" class="star-btn" data-val="5">&#9733;</button>
        </div>
        <input type="hidden" id="score" value="0">
        <div class="score-label" id="scoreLabel">Click a star to rate</div>
      </div>
      <div class="mb-4">
        <label class="form-label"><i class="fa-solid fa-comment me-1"></i>Comment <span style="color:var(--muted);font-weight:400;">(optional)</span></label>
        <textarea id="comment" class="form-control" rows="3" placeholder="Share your experience with others…"></textarea>
      </div>
      <button type="submit" class="btn-submit" id="submitBtn"><i class="fa-solid fa-paper-plane me-2"></i>Submit Rating</button>
    </form>
    <div class="back-link"><a href="my-bookings.jsp"><i class="fa-solid fa-arrow-left me-1"></i>Back to My Bookings</a></div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
const token = sessionStorage.getItem('token');
const urlParams = new URLSearchParams(window.location.search);
const eventId = urlParams.get('eventId');
if (!token) { window.location.href = 'login.jsp'; }
if (!eventId) { window.location.href = 'my-bookings.jsp'; }

let selectedScore = 0;
const labels = ['','Terrible','Poor','Okay','Good','Excellent'];

document.querySelectorAll('.star-btn').forEach(btn => {
  btn.addEventListener('mouseover', () => highlightStars(parseInt(btn.dataset.val)));
  btn.addEventListener('mouseout',  () => highlightStars(selectedScore));
  btn.addEventListener('click', () => {
    selectedScore = parseInt(btn.dataset.val);
    document.getElementById('score').value = selectedScore;
    document.getElementById('scoreLabel').innerHTML = '<span style="color:#fbbf24;font-weight:700;">' + selectedScore + ' star' + (selectedScore===1?'':'s') + ' — ' + labels[selectedScore] + '</span>';
    highlightStars(selectedScore);
  });
});
function highlightStars(val) {
  document.querySelectorAll('.star-btn').forEach(b => b.classList.toggle('active', parseInt(b.dataset.val) <= val));
}

fetch('/api/events/' + eventId).then(r => r.ok ? r.json() : null).then(ev => {
  document.getElementById('eventTitle').textContent = ev ? ev.title : 'Unknown Event';
});

document.getElementById('rateForm').addEventListener('submit', async function(e) {
  e.preventDefault(); clearAlert();
  const score = parseInt(document.getElementById('score').value);
  const comment = document.getElementById('comment').value.trim();
  if (score < 1 || score > 5) { showAlert('Please select a star rating.', 'warning'); return; }
  const btn = document.getElementById('submitBtn');
  btn.disabled = true; btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-2"></i>Submitting…';
  try {
    const res = await fetch('/api/ratings', {method:'POST', headers:{'Content-Type':'application/json','Authorization':'Bearer '+token}, body:JSON.stringify({eventId,score,comment})});
    const data = await res.json();
    if (res.ok) {
      showAlert('Thank you! Your rating has been submitted.', 'success');
      setTimeout(() => window.location.href = 'my-bookings.jsp', 1500);
    } else {
      showAlert(data.message || 'Could not submit rating.', 'danger');
      btn.disabled=false; btn.innerHTML='<i class="fa-solid fa-paper-plane me-2"></i>Submit Rating';
    }
  } catch(err) {
    showAlert('Network error: ' + err.message, 'danger');
    btn.disabled=false; btn.innerHTML='<i class="fa-solid fa-paper-plane me-2"></i>Submit Rating';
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
