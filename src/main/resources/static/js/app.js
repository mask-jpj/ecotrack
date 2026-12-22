// Geolocation helper: fills lat/lon inputs when permission is granted; manual entry remains the fallback.
document.addEventListener('click', function (e) {
  var btn = e.target.closest('[data-geo]');
  if (!btn) return;
  var form = btn.closest('form');
  var status = form.querySelector('.geo-status');
  if (!navigator.geolocation) { if (status) status.textContent = 'Geolocation unavailable - enter coordinates manually.'; return; }
  navigator.geolocation.getCurrentPosition(function (p) {
    form.querySelector('[name=lat]').value = p.coords.latitude.toFixed(6);
    form.querySelector('[name=lon]').value = p.coords.longitude.toFixed(6);
    if (status) status.textContent = 'Location captured.';
  }, function () {
    if (status) status.textContent = 'Permission denied - enter coordinates manually.';
  });
});

// Optional map for crew stops. The ordered route list works without it (offline-safe).
window.addEventListener('load', function () {
  var el = document.getElementById('map');
  if (!el) return;
  if (!window.L) { el.style.display = 'none'; return; }
  var stops = el.closest('.card').querySelectorAll('[data-stop]');
  if (!stops.length) { el.style.display = 'none'; return; }
  var map = L.map('map');
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {maxZoom: 19, attribution: '&copy; OpenStreetMap contributors'}).addTo(map);
  var pts = [];
  stops.forEach(function (s) {
    var ll = [parseFloat(s.dataset.lat), parseFloat(s.dataset.lon)];
    pts.push(ll);
    L.marker(ll).addTo(map).bindPopup('Stop ' + s.dataset.stop + ': ' + (s.dataset.label || ''));
  });
  if (pts.length > 1) L.polyline(pts, {color: '#238a52'}).addTo(map);
  map.fitBounds(pts, {padding: [30, 30], maxZoom: 16});
});
