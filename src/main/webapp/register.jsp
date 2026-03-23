<%@ page contentType="text/html;charset=UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Register — NTU Meet-Up</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
  <style>
    :root { --bg:#0a0a12;--surface:#12121e;--surface2:#1c1c2e;--border:#2a2a45;--accent:#7c3aed;--accent2:#4f46e5;--glow:rgba(124,58,237,.35);--text:#e2e8f0;--muted:#94a3b8;--success:#10b981;--danger:#ef4444; }
    *{box-sizing:border-box;}
    body { background:var(--bg); color:var(--text); font-family:'Segoe UI',system-ui,sans-serif; min-height:100vh; display:flex; flex-direction:column; margin:0; }
    .navbar { background:rgba(10,10,18,.85); backdrop-filter:blur(20px); border-bottom:1px solid var(--border); padding:.9rem 0; }
    .navbar-brand { font-size:1.3rem; font-weight:800; background:linear-gradient(135deg,#a78bfa,#818cf8); -webkit-background-clip:text; -webkit-text-fill-color:transparent; text-decoration:none; }
    .auth-wrap { flex:1; display:flex; align-items:center; justify-content:center; padding:3rem 1rem; position:relative; overflow:hidden; }
    .auth-wrap::before { content:''; position:absolute; inset:0; background:radial-gradient(ellipse 60% 50% at 50% 50%, rgba(124,58,237,.12) 0%, transparent 70%); pointer-events:none; }
    .auth-card { background:var(--surface); border:1px solid var(--border); border-radius:20px; padding:2.5rem; width:100%; max-width:480px; position:relative; }
    .auth-icon { width:56px; height:56px; background:linear-gradient(135deg,var(--accent),var(--accent2)); border-radius:14px; display:flex; align-items:center; justify-content:center; margin:0 auto 1.5rem; font-size:1.4rem; color:white; box-shadow:0 8px 24px var(--glow); }
    .auth-title { font-size:1.6rem; font-weight:800; text-align:center; margin-bottom:.4rem; }
    .auth-sub { color:var(--muted); text-align:center; font-size:.9rem; margin-bottom:2rem; }
    .form-label { color:var(--muted); font-size:.85rem; font-weight:600; margin-bottom:.5rem; }
    .form-control { background:var(--surface2); border:1px solid var(--border); color:var(--text); border-radius:10px; padding:.7rem 1rem; font-size:.95rem; transition:all .2s; width:100%; }
    .form-control:focus { background:var(--surface2); border-color:var(--accent); color:var(--text); box-shadow:0 0 0 3px rgba(124,58,237,.2); outline:none; }
    .form-control::placeholder { color:#4a4a6a; }
    .form-control.is-invalid { border-color:var(--danger); }
    .invalid-msg { color:#f87171; font-size:.78rem; margin-top:.3rem; display:none; }
    .form-control.is-invalid + .invalid-msg { display:block; }
    .btn-submit { background:linear-gradient(135deg,var(--accent),var(--accent2)); border:none; color:white; padding:.8rem; border-radius:10px; font-size:1rem; font-weight:700; width:100%; transition:all .25s; margin-top:.5rem; cursor:pointer; }
    .btn-submit:hover { box-shadow:0 8px 24px var(--glow); transform:translateY(-2px); }
    .btn-submit:disabled { opacity:.6; cursor:not-allowed; transform:none; }
    .auth-link { color:var(--muted); text-align:center; font-size:.875rem; margin-top:1.5rem; }
    .auth-link a { color:var(--accent); text-decoration:none; font-weight:600; }
    .auth-link a:hover { text-decoration:underline; }
    .alert-custom { border-radius:10px; padding:.75rem 1rem; font-size:.875rem; margin-bottom:1rem; }
    .alert-danger-custom { background:rgba(239,68,68,.1); border:1px solid rgba(239,68,68,.3); color:#f87171; }
    .alert-success-custom { background:rgba(16,185,129,.1); border:1px solid rgba(16,185,129,.3); color:#6ee7b7; }
    .alert-warning-custom { background:rgba(245,158,11,.1); border:1px solid rgba(245,158,11,.3); color:#fbbf24; }
    .mb-3 { margin-bottom:1rem; }
    .mb-4 { margin-bottom:1.5rem; }
    .row { display:flex; flex-wrap:wrap; margin:0 -8px; }
    .col-half { flex:0 0 50%; max-width:50%; padding:0 8px; }
    @media(max-width:480px){ .col-half { flex:0 0 100%; max-width:100%; } }
  </style>
</head>
<body>
<nav class="navbar">
  <div class="container">
    <a class="navbar-brand" href="index.jsp"><i class="fa-solid fa-calendar-star me-2"></i>NTU Meet-Up</a>
  </div>
</nav>

<div class="auth-wrap">
  <div class="auth-card">
    <div class="auth-icon"><i class="fa-solid fa-user-plus"></i></div>
    <div class="auth-title">Create account</div>
    <div class="auth-sub">Join the NTU Meet-Up community</div>
    <div id="alertBox" class="alert-custom" style="display:none;"></div>
    <form id="registerForm" novalidate>
      <div class="mb-3">
        <label class="form-label"><i class="fa-solid fa-user me-1"></i>Full Name</label>
        <input id="name" type="text" class="form-control" placeholder="Jane Smith" required>
        <div class="invalid-msg">Name is required.</div>
      </div>
      <div class="mb-3">
        <label class="form-label"><i class="fa-solid fa-envelope me-1"></i>Email Address</label>
        <input id="email" type="email" class="form-control" placeholder="jane@ntu.ac.uk" required>
        <div class="invalid-msg">A valid email is required.</div>
      </div>
      <div class="row mb-3">
        <div class="col-half">
          <label class="form-label"><i class="fa-solid fa-lock me-1"></i>Password</label>
          <input id="password" type="password" class="form-control" placeholder="Min 8 characters" required minlength="8">
          <div class="invalid-msg">Min 8 characters.</div>
        </div>
        <div class="col-half">
          <label class="form-label"><i class="fa-solid fa-lock me-1"></i>Confirm</label>
          <input id="confirmPassword" type="password" class="form-control" placeholder="Repeat password" required>
          <div class="invalid-msg">Passwords don't match.</div>
        </div>
      </div>
      <button type="submit" class="btn-submit" id="submitBtn"><i class="fa-solid fa-user-plus me-2"></i>Create Account</button>
    </form>
    <div class="auth-link">Already have an account? <a href="login.jsp">Sign in</a></div>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
document.getElementById('registerForm').addEventListener('submit', async function(e) {
  e.preventDefault(); clearAlert();
  const name = document.getElementById('name').value.trim();
  const email = document.getElementById('email').value.trim();
  const password = document.getElementById('password').value;
  const confirm = document.getElementById('confirmPassword').value;
  let valid = true;
  if (!name)   { markInvalid('name');    valid=false; }
  if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) { markInvalid('email'); valid=false; }
  if (password.length < 8) { markInvalid('password'); valid=false; }
  if (password !== confirm) { markInvalid('confirmPassword'); valid=false; }
  if (!valid) return;
  const btn = document.getElementById('submitBtn');
  btn.disabled = true; btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin me-2"></i>Registering…';
  try {
    const res = await fetch('/api/students/register', { method:'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify({name,email,password}) });
    const data = await res.json();
    if (res.ok) {
      showAlert('Account created! Redirecting to login…', 'success');
      setTimeout(() => window.location.href = 'login.jsp', 1500);
    } else {
      showAlert(data.message || 'Registration failed.', 'danger');
      btn.disabled=false; btn.innerHTML='<i class="fa-solid fa-user-plus me-2"></i>Create Account';
    }
  } catch(err) {
    showAlert('Network error: ' + err.message, 'danger');
    btn.disabled=false; btn.innerHTML='<i class="fa-solid fa-user-plus me-2"></i>Create Account';
  }
});
function markInvalid(id) {
  const el = document.getElementById(id);
  el.classList.add('is-invalid');
  el.addEventListener('input', () => el.classList.remove('is-invalid'), {once:true});
}
function showAlert(msg, type) {
  const b = document.getElementById('alertBox');
  b.className = 'alert-custom alert-' + type + '-custom';
  b.innerHTML = '<i class="fa-solid fa-' + (type==='danger'?'circle-xmark':'circle-check') + ' me-2"></i>' + msg;
  b.style.display = 'block';
}
function clearAlert() { document.getElementById('alertBox').style.display='none'; }
</script>
</body>
</html>
