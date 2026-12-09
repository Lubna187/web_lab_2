// URL of the FastCGI server (Apache forwards it to the Java process)
const SERVER_URL = '/fcgi-bin/server.jar';

const X_VALUES = [-4, -3, -2, -1, 0, 1, 2, 3, 4];
const R_VALUES = [1, 2, 3, 4, 5];

let selectedR = null;
let results = [];   // results received from the server, newest first

const canvas = document.getElementById('canvas');
const ctx = canvas.getContext('2d');
const errorBox = document.getElementById('error');

/* ---------- building the form elements ---------- */
// X: checkboxes. Only one value is sent, so checking one box unchecks the others
const xGroup = document.getElementById('xGroup');
X_VALUES.forEach(v => {
  const label = document.createElement('label');
  label.innerHTML = '<input type="checkbox" name="x" value="' + v + '">' + v;
  label.firstChild.addEventListener('change', e => {
    document.querySelectorAll('input[name="x"]').forEach(box => {
      if (box !== e.target) box.checked = false;
    });
  });
  xGroup.appendChild(label);
});

// R: radio buttons. The graph is redrawn when R changes
const rGroup = document.getElementById('rGroup');
R_VALUES.forEach(v => {
  const label = document.createElement('label');
  label.innerHTML = '<input type="radio" name="r" value="' + v + '">' + v;
  label.firstChild.addEventListener('change', () => {
    selectedR = v;
    draw();
  });
  rGroup.appendChild(label);
});

/* ---------- drawing ---------- */
function draw() {
  const W = canvas.width, H = canvas.height;
  const cx = W / 2, cy = H / 2;
  const rUnit = 120;                     // R in pixels
  const r = selectedR || 2;              // default scale if R is not selected yet
  const k = rUnit / r;                   // pixels per unit
  const half = rUnit / 2;

  ctx.clearRect(0, 0, W, H);

  // region
  ctx.fillStyle = '#4f94f7';
  ctx.beginPath();                                         // quarter circle (1st quadrant)
  ctx.moveTo(cx, cy);
  ctx.lineTo(cx, cy - rUnit);
  ctx.arc(cx, cy, rUnit, -Math.PI / 2, 0, false);
  ctx.closePath();
  ctx.fill();
  ctx.beginPath();                                         // triangle (2nd quadrant)
  ctx.moveTo(cx, cy);
  ctx.lineTo(cx - rUnit, cy);
  ctx.lineTo(cx, cy - rUnit);
  ctx.closePath();
  ctx.fill();
  ctx.fillRect(cx - rUnit, cy, rUnit, rUnit);              // square (3rd quadrant)

  // axes
  ctx.strokeStyle = '#000';
  ctx.fillStyle = '#000';
  ctx.lineWidth = 1;
  ctx.beginPath();
  ctx.moveTo(10, cy); ctx.lineTo(W - 10, cy);
  ctx.moveTo(cx, H - 10); ctx.lineTo(cx, 10);
  ctx.stroke();
  ctx.beginPath();                                         // arrows
  ctx.moveTo(W - 10, cy); ctx.lineTo(W - 16, cy - 4); ctx.lineTo(W - 16, cy + 4);
  ctx.moveTo(cx, 10); ctx.lineTo(cx - 4, 16); ctx.lineTo(cx + 4, 16);
  ctx.fill();

  // ticks and labels
  ctx.font = '12px Arial';
  const rText = selectedR ? String(selectedR) : 'R';
  const halfText = selectedR ? String(selectedR / 2) : 'R/2';
  const ticks = [
    [-rUnit, '-' + rText], [-half, '-' + halfText], [half, halfText], [rUnit, rText]
  ];
  ticks.forEach(([d, t]) => {
    ctx.beginPath();
    ctx.moveTo(cx + d, cy - 3); ctx.lineTo(cx + d, cy + 3);
    ctx.moveTo(cx - 3, cy - d); ctx.lineTo(cx + 3, cy - d);
    ctx.stroke();
    ctx.fillText(t, cx + d - 8, cy + 16);
    ctx.fillText(t, cx + 7, cy - d + 4);
  });
  ctx.fillText('x', W - 14, cy - 8);
  ctx.fillText('y', cx + 8, 14);

  // previously checked points for the current R
  if (selectedR) {
    results.filter(p => p.r === selectedR).forEach(p => {
      ctx.fillStyle = p.hit ? '#1e8449' : '#c0392b';
      ctx.beginPath();
      ctx.arc(cx + p.x * k, cy - p.y * k, 4, 0, 2 * Math.PI);
      ctx.fill();
    });
  }
}

/* ---------- results table ---------- */
function renderTable() {
  const body = document.getElementById('resultsBody');
  body.innerHTML = '';
  results.forEach(p => {
    const tr = document.createElement('tr');
    // the server sends a timestamp; the browser shows it in the client time zone, Russian locale
    const time = new Date(p.timestamp).toLocaleString('ru-RU');
    tr.innerHTML =
      '<td>' + p.x + '</td><td>' + p.y + '</td><td>' + p.r + '</td>' +
      '<td class="' + (p.hit ? 'hit' : 'miss') + '">' + (p.hit ? 'Попадание' : 'Промах') + '</td>' +
      '<td>' + time + '</td><td>' + p.executionTime + '</td>';
    body.appendChild(tr);
  });
}

/* ---------- AJAX ---------- */
// Sends a GET request without reloading the page and updates the table and the graph
async function sendRequest(url) {
  try {
    const response = await fetch(url, { method: 'GET' });
    const data = await response.json();
    if (!response.ok) {
      showError('Ошибка сервера: ' + data.error);
      return;
    }
    results = data.results;
    renderTable();
    draw();
  } catch (e) {
    showError('Сервер недоступен');
  }
}

/* ---------- validation and submission ---------- */
function showError(msg) { errorBox.textContent = msg; }

document.getElementById('form').addEventListener('submit', event => {
  event.preventDefault();   // no page reload: the request is sent with AJAX
  showError('');

  const xBox = document.querySelector('input[name="x"]:checked');
  if (!xBox) return showError('Выберите значение X.');

  const y = document.getElementById('y').value.trim().replace(',', '.');
  if (!/^-?\d+(\.\d+)?$/.test(y)) return showError('Y должен быть числом.');
  if (Number(y) <= -5 || Number(y) >= 3) return showError('Y должен быть строго между -5 и 3');

  if (selectedR === null) return showError('Выберите значение R.');

  // GET request: parameters go into the query string
  const params = new URLSearchParams({ x: xBox.value, y: y, r: selectedR });
  sendRequest(SERVER_URL + '?' + params);
});

// On page load ask the server for previous results (empty query = results only)
draw();
sendRequest(SERVER_URL);
