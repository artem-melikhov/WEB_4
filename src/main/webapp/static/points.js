const canvas = document.getElementById("plot");
const ctx = canvas.getContext("2d");
const form = document.getElementById("point-form");
const xInput = document.getElementById("x");
const yInput = document.getElementById("y");
const rInput = document.getElementById("r");
const radiusButtons = document.querySelectorAll(".radius-button");
const errorBox = document.getElementById("form-error");
const submitButton = document.getElementById("submit-point");

const SIZE = canvas.width;
const ORIGIN = SIZE / 2;
const SCALE = 32;
let requestPending = false;

rInput.disabled = false;

function currentR() {
  return ["1", "2", "3", "4", "5"].includes(rInput.value) ? Number(rInput.value) : null;
}

function toCanvas(x, y) {
  return {
    px: ORIGIN + x * SCALE,
    py: ORIGIN - y * SCALE,
  };
}

function draw() {
  ctx.clearRect(0, 0, SIZE, SIZE);
  if (currentR() !== null) {
    drawRegion();
  }
  drawAxes();
  for (const row of document.querySelectorAll("#results tbody tr[data-r]")) {
    if (Number(row.dataset.r) === currentR()) {
      drawPoint(Number(row.dataset.x), Number(row.dataset.y), row.dataset.hit === "true");
    }
  }
}

function drawRegion() {
  const r = currentR();
  const radius = r * SCALE;
  const half = radius / 2;

  ctx.save();
  ctx.translate(ORIGIN, ORIGIN);
  ctx.scale(1, -1);
  ctx.fillStyle = "rgba(70, 130, 180, 0.55)";
  ctx.strokeStyle = "rgba(40, 80, 120, 0.9)";
  ctx.lineWidth = 1;

  ctx.beginPath();
  ctx.rect(-radius, 0, radius, radius);
  ctx.fill();
  ctx.stroke();

  ctx.beginPath();
  ctx.moveTo(0, 0);
  ctx.arc(0, 0, half, Math.PI, Math.PI * 1.5);
  ctx.closePath();
  ctx.fill();
  ctx.stroke();

  ctx.beginPath();
  ctx.moveTo(0, 0);
  ctx.lineTo(radius, 0);
  ctx.lineTo(0, -half);
  ctx.closePath();
  ctx.fill();
  ctx.stroke();
  ctx.restore();
}

function drawAxes() {
  const r = currentR();
  ctx.strokeStyle = "#2c2c2c";
  ctx.fillStyle = "#2c2c2c";
  ctx.lineWidth = 1.5;
  ctx.font = "12px Arial, sans-serif";

  ctx.beginPath();
  ctx.moveTo(16, ORIGIN);
  ctx.lineTo(SIZE - 16, ORIGIN);
  ctx.moveTo(ORIGIN, SIZE - 16);
  ctx.lineTo(ORIGIN, 16);
  ctx.stroke();

  drawArrow(SIZE - 16, ORIGIN, 0);
  drawArrow(ORIGIN, 16, -Math.PI / 2);
  ctx.textAlign = "center";
  ctx.textBaseline = "top";
  ctx.fillText("x", SIZE - 14, ORIGIN + 8);
  ctx.textAlign = "left";
  ctx.textBaseline = "bottom";
  ctx.fillText("y", ORIGIN + 8, 16);

  if (r === null) {
    return;
  }

  const ticks = [-r, -r / 2, r / 2, r];
  ctx.lineWidth = 1;
  ticks.forEach(function (value) {
    const xTick = toCanvas(value, 0);
    const yTick = toCanvas(0, value);
    ctx.beginPath();
    ctx.moveTo(xTick.px, ORIGIN - 5);
    ctx.lineTo(xTick.px, ORIGIN + 5);
    ctx.stroke();
    ctx.textAlign = "center";
    ctx.textBaseline = "top";
    ctx.fillText(value.toString(), xTick.px, ORIGIN + 8);

    ctx.beginPath();
    ctx.moveTo(ORIGIN - 5, yTick.py);
    ctx.lineTo(ORIGIN + 5, yTick.py);
    ctx.stroke();
    ctx.textAlign = "left";
    ctx.textBaseline = "middle";
    ctx.fillText(value.toString(), ORIGIN + 8, yTick.py);
  });
}

function drawArrow(x, y, angle) {
  const length = 10;
  ctx.beginPath();
  ctx.moveTo(x, y);
  ctx.lineTo(
    x - length * Math.cos(angle - 0.4),
    y - length * Math.sin(angle - 0.4)
  );
  ctx.moveTo(x, y);
  ctx.lineTo(
    x - length * Math.cos(angle + 0.4),
    y - length * Math.sin(angle + 0.4)
  );
  ctx.stroke();
}

function drawPoint(x, y, hit) {
  const point = toCanvas(x, y);
  ctx.beginPath();
  ctx.fillStyle = hit ? "#1b7a3d" : "#a31d1d";
  ctx.arc(point.px, point.py, 4, 0, Math.PI * 2);
  ctx.fill();
  ctx.strokeStyle = "#2c2c2c";
  ctx.lineWidth = 1;
  ctx.stroke();
}

function validateForm() {
  if (!["-4", "-3", "-2", "-1", "0", "1", "2", "3", "4"].includes(xInput.value)) {
    return "Выберите X из списка";
  }
  const yText = yInput.value.trim().replace(",", ".");
  if (yText.length > 15 || !/^[-+]?(?:\d+(?:\.\d+)?|\.\d+)$/.test(yText)) {
    return "Y должен быть десятичным числом длиной до 15 символов";
  }
  const y = Number(yText);
  if (y <= -5 || y >= 3) {
    return "Y должен быть между -5 и 3, не включая границы";
  }
  if (currentR() === null) {
    return "Выберите R от 1 до 5";
  }
  return "";
}

form.addEventListener("submit", function (event) {
  const error = validateForm();
  errorBox.textContent = error;
  if (error || requestPending) {
    event.preventDefault();
    return;
  }
  requestPending = true;
  submitButton.disabled = true;
});

for (const button of radiusButtons) {
  button.addEventListener("click", function () {
    rInput.value = button.dataset.r;
    for (const radiusButton of radiusButtons) {
      radiusButton.setAttribute("aria-pressed", String(radiusButton === button));
    }
    errorBox.textContent = "";
    draw();
  });
}

canvas.addEventListener("click", async function (event) {
  const r = currentR();
  if (r === null) {
    errorBox.textContent = "Невозможно определить координаты: сначала выберите R";
    return;
  }
  if (requestPending) {
    return;
  }

  const bounds = canvas.getBoundingClientRect();
  const left = bounds.left + canvas.clientLeft;
  const top = bounds.top + canvas.clientTop;
  const px = (event.clientX - left) * canvas.width / canvas.clientWidth;
  const py = (event.clientY - top) * canvas.height / canvas.clientHeight;
  if (px < 0 || py < 0 || px > canvas.width || py > canvas.height) {
    return;
  }

  const x = ((px - ORIGIN) / SCALE).toFixed(6);
  const y = ((ORIGIN - py) / SCALE).toFixed(6);
  const body = new URLSearchParams({ x, y, r, _csrf: form.elements.namedItem("_csrf").value });
  requestPending = true;
  submitButton.disabled = true;
  errorBox.textContent = "";

  try {
    const response = await fetch(form.dataset.graphUrl, { method: "POST", body });
    const text = await response.text();
    const page = new DOMParser().parseFromString(text, "text/html");
    if (!response.ok) {
      const message = page.querySelector("#result-error")?.textContent;
      throw new Error(message || "Сервер вернул ошибку " + response.status);
    }

    const section = page.getElementById("results-section");
    if (!section) {
      throw new Error("Ответ сервера не содержит результатов проверки");
    }
    document.getElementById("results-section").replaceWith(document.importNode(section, true));
    draw();
  } catch (error) {
    errorBox.textContent = error.message || "Не удалось связаться с сервером";
  } finally {
    requestPending = false;
    submitButton.disabled = false;
  }
});

window.addEventListener("pageshow", function () {
  requestPending = false;
  submitButton.disabled = false;
  draw();
});

draw();
