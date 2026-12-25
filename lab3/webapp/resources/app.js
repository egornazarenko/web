"use strict";

(function () {
  /*Данные от сервера (Bean-компонент) и настройки*/
  const DATA = window.APP_DATA || { contextPath: "", points: [] };
  const CONTROLLER = DATA.contextPath + "/controller";

  const X_MIN = "-4";
  const X_MAX = "4";
  const Y_MIN = "-5";
  const Y_MAX = "3";

  const points = DATA.points.slice();       // проверенные точки: { x, y, r, hit } (строки + bool)

  const form = document.getElementById("check-form");
  const yInput = document.getElementById("y-input");
  const rSelect = document.getElementById("r-select");
  const canvas = document.getElementById("area-canvas");
  const messageBox = document.getElementById("canvas-message");
  const tbody = document.getElementById("results-body");

  /*Точное сравнение десятичных чисел (BigInt), чтобы границы проверялись без округления double*/
  function toFraction(decimalStr) {
    let s = decimalStr;
    let sign = 1n;
    if (s.startsWith("-")) {
      sign = -1n;
      s = s.slice(1);
    }
    const parts = s.split(".");
    const fracPart = parts[1] || "";
    return { num: sign * BigInt(parts[0] + fracPart), den: 10n ** BigInt(fracPart.length) };
  }

  function compareDecimal(a, b) {
    const fa = toFraction(a);
    const fb = toFraction(b);
    const left = fa.num * fb.den;
    const right = fb.num * fa.den;
    return left < right ? -1 : left > right ? 1 : 0;
  }

  /*Валидация формы*/
  function validateX() {
    const checked = document.querySelectorAll('input[name="x"]:checked');
    const error = document.getElementById("x-error");
    if (checked.length === 0) {
      error.textContent = "Выберите хотя бы одно значение X";
      return false;
    }
    error.textContent = "";
    return true;
  }

  function validateY() {
    const error = document.getElementById("y-error");
    const raw = yInput.value.trim().replace(",", ".");
    let message = "";

    if (raw === "") {
      message = "Введите значение Y";
    } else if (!/^-?\d+(\.\d+)?$/.test(raw)) {
      message = "Y должен быть числом";
    } else if (compareDecimal(raw, Y_MIN) < 0 || compareDecimal(raw, Y_MAX) > 0) {
      message = "Y должен быть в диапазоне от " + Y_MIN + " до " + Y_MAX;
    }

    yInput.setCustomValidity(message);
    error.textContent = message;
    return message === "";
  }

  function validateR() {
    const error = document.getElementById("r-error");
    if (rSelect.value === "") {
      error.textContent = "Выберите значение R";
      return false;
    }
    error.textContent = "";
    return true;
  }

  /*Canvas: область по варианту*/
  const MARGIN = 30;
  const NOMINAL_R = 2;                       // для рисунка, пока R не выбран

  function selectedR() {
    return rSelect.value === "" ? null : parseFloat(rSelect.value);
  }

  // Сколько пикселей приходится на единицу координат. Видимая область: ±1.35 R
  function scaleFor(r) {
    return (canvas.width / 2 - MARGIN) / (r * 1.35);
  }

  function draw() {
    const rValue = selectedR();
    const r = rValue === null ? NOMINAL_R : rValue;
    const ctx = canvas.getContext("2d");
    const w = canvas.width;
    const h = canvas.height;
    const cx = w / 2;
    const cy = h / 2;
    const scale = scaleFor(r);
    const toX = (x) => cx + x * scale;
    const toY = (y) => cy - y * scale;

    ctx.clearRect(0, 0, w, h);
    ctx.fillStyle = "rgba(64, 143, 222, 0.75)";

    // II четверть: четверть круга радиуса R
    ctx.beginPath();
    ctx.moveTo(toX(0), toY(0));
    ctx.arc(toX(0), toY(0), r * scale, Math.PI, Math.PI * 1.5, false);
    ctx.closePath();
    ctx.fill();

    // III четверть: квадрат [-R, 0] x [-R, 0]
    ctx.fillRect(toX(-r), toY(0), r * scale, r * scale);

    // I четверть: треугольник (0,0) (R/2,0) (0,R/2)
    ctx.beginPath();
    ctx.moveTo(toX(0), toY(0));
    ctx.lineTo(toX(r / 2), toY(0));
    ctx.lineTo(toX(0), toY(r / 2));
    ctx.closePath();
    ctx.fill();

    // Оси
    ctx.strokeStyle = "#1b2733";
    ctx.fillStyle = "#1b2733";
    ctx.lineWidth = 1.5;
    ctx.font = "12px Verdana, sans-serif";

    ctx.beginPath();
    ctx.moveTo(MARGIN - 10, cy);
    ctx.lineTo(w - MARGIN + 10, cy);
    ctx.moveTo(cx, h - MARGIN + 10);
    ctx.lineTo(cx, MARGIN - 10);
    ctx.stroke();

    drawArrow(ctx, w - MARGIN + 10, cy, "right");
    drawArrow(ctx, cx, MARGIN - 10, "up");
    ctx.fillText("X", w - MARGIN + 14, cy - 6);
    ctx.fillText("Y", cx + 8, MARGIN - 14);

    // Деления -R, -R/2, R/2, R
    [
      { v: -r, label: "-R" },
      { v: -r / 2, label: "-R/2" },
      { v: r / 2, label: "R/2" },
      { v: r, label: "R" },
    ].forEach((t) => {
      ctx.beginPath();
      ctx.moveTo(toX(t.v), cy - 4);
      ctx.lineTo(toX(t.v), cy + 4);
      ctx.stroke();
      ctx.fillText(t.label, toX(t.v) - 10, cy + 18);

      ctx.beginPath();
      ctx.moveTo(cx - 4, toY(t.v));
      ctx.lineTo(cx + 4, toY(t.v));
      ctx.stroke();
      ctx.fillText(t.label, cx + 8, toY(t.v) + 4);
    });

    // Точки: только проверенные при выбранном R (у других R другой масштаб области)
    if (rValue !== null) {
      points.filter((p) => parseFloat(p.r) === rValue).forEach((p) => {
        ctx.beginPath();
        ctx.arc(toX(parseFloat(p.x)), toY(parseFloat(p.y)), 5, 0, Math.PI * 2);
        ctx.fillStyle = p.hit ? "#1c7a3e" : "#c0392b";
        ctx.fill();
        ctx.strokeStyle = "#1b2733";
        ctx.lineWidth = 1;
        ctx.stroke();
      });
    }
  }

  function drawArrow(ctx, x, y, direction) {
    ctx.beginPath();
    if (direction === "right") {
      ctx.moveTo(x, y);
      ctx.lineTo(x - 8, y - 4);
      ctx.lineTo(x - 8, y + 4);
    } else {
      ctx.moveTo(x, y);
      ctx.lineTo(x - 4, y + 8);
      ctx.lineTo(x + 4, y + 8);
    }
    ctx.closePath();
    ctx.fillStyle = "#1b2733";
    ctx.fill();
  }

  function showMessage(text, isError) {
    messageBox.textContent = text;
    messageBox.classList.toggle("error", Boolean(isError));
  }

  /*Клик по рисунку: определить координаты и отправить на сервер (GET)*/
  function formatCoordinate(value) {
    // 4 знака после запятой, без лишних нулей
    return String(parseFloat(value.toFixed(4)));
  }

  function onCanvasClick(event) {
    const rValue = selectedR();
    if (rValue === null) {
      showMessage("Невозможно определить координаты точки: не выбран радиус R.", true);
      return;
    }

    // Переводим клик в пиксели canvas 
    const rect = canvas.getBoundingClientRect();
    const px = (event.clientX - rect.left) * (canvas.width / rect.width);
    const py = (event.clientY - rect.top) * (canvas.height / rect.height);
    const scale = scaleFor(rValue);

    const x = formatCoordinate((px - canvas.width / 2) / scale);
    const y = formatCoordinate((canvas.height / 2 - py) / scale);

    if (compareDecimal(x, X_MIN) < 0 || compareDecimal(x, X_MAX) > 0 ||
        compareDecimal(y, Y_MIN) < 0 || compareDecimal(y, Y_MAX) > 0) {
      showMessage("Точка (" + x + "; " + y + ") вне допустимых значений: X от " + X_MIN + " до " + X_MAX +
        ", Y от " + Y_MIN + " до " + Y_MAX + ".", true);
      return;
    }

    sendPoint(x, y, rSelect.value);
  }

  // GET-запрос к ControllerServlet; ответ AreaCheckServlet разбираем и обновляем рисунок и таблицу
  async function sendPoint(x, y, r) {
    const url = CONTROLLER + "?x=" + encodeURIComponent(x) + "&y=" + encodeURIComponent(y) + "&r=" + encodeURIComponent(r);
    showMessage("Отправка точки (" + x + "; " + y + ")...", false);

    try {
      const response = await fetch(url, { method: "GET", credentials: "same-origin" });
      const html = await response.text();
      const doc = new DOMParser().parseFromString(html, "text/html");
      const rows = doc.querySelectorAll("tr.result-row");

      if (!response.ok || rows.length === 0) {
        const error = doc.getElementById("error-message");
        showMessage(error ? error.textContent : "Ошибка сервера (HTTP " + response.status + ")", true);
        return;
      }

      rows.forEach((row) => {
        const point = {
          x: row.dataset.x,
          y: row.dataset.y,
          r: row.dataset.r,
          hit: row.dataset.hit === "true",
        };
        points.push(point);
        appendRow(point);
      });

      draw();
      const last = points[points.length - 1];
      showMessage("Точка (" + last.x + "; " + last.y + "), R = " + last.r + ": " + (last.hit ? "попадание" : "не попадание") + ".", false);
    } catch (e) {
      showMessage("Не удалось связаться с сервером.", true);
    }
  }

  function appendRow(point) {
    const empty = tbody.querySelector("tr.empty-row");
    if (empty) {
      empty.remove();
    }
    const row = document.createElement("tr");
    const cells = [
      String(tbody.querySelectorAll("tr").length + 1),
      point.x,
      point.y,
      point.r,
      point.hit ? "Попадание" : "Не попадание",
    ];
    cells.forEach((text, i) => {
      const td = document.createElement("td");
      td.textContent = text;
      if (i === 4) {
        td.className = point.hit ? "hit-yes" : "hit-no";
      }
      row.appendChild(td);
    });
    tbody.appendChild(row);
  }

  /* Подключение обработчиков */
  form.addEventListener("submit", function (event) {
    // Все три проверки выполняем всегда, чтобы показать все ошибки сразу
    const okX = validateX();
    const okY = validateY();
    const okR = validateR();
    if (!(okX && okY && okR)) {
      event.preventDefault();
    }
    // иначе форма уйдёт обычным GET-запросом на /controller
  });

  document.querySelectorAll('input[name="x"]').forEach((box) => box.addEventListener("change", validateX));
  yInput.addEventListener("input", validateY);
  rSelect.addEventListener("change", function () {
    validateR();
    draw();
  });
  canvas.addEventListener("click", onCanvasClick);

  draw();
})();
