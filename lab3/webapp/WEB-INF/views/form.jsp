<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, lab3.PointResult, lab3.AreaChecker" %>
<jsp:useBean id="resultsBean" class="lab3.ResultsBean" scope="session" />
<%
    String ctx = request.getContextPath();

    // R, который нужно выбрать в списке (возвращаемся со страницы результата с прежним R)
    String preselectedR = request.getParameter("r");
    preselectedR = preselectedR == null ? "" : preselectedR.trim();
    if (!AreaChecker.R_VALUES.contains(preselectedR)) {
        preselectedR = "";
    }

    List<PointResult> results = resultsBean.getResults();
%>
<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Лабораторная №3 — Попадание точки в область</title>
<style>

  /*Базовые настройки, наследование шрифта и цвета*/
  * { box-sizing: border-box; }

  body {
    margin: 0;
    padding: 0;
    font-family: "Segoe UI", Verdana, Arial, sans-serif;  /* наследуется всеми потомками */
    color: #040e20; 
    background:#f4f3f3;
    line-height: 1.4;
  }

  /*Шапка: шрифт fantasy, цвет и размер заданы явно*/
  .page-header {
    background: #1c581a;
    padding: 18px 30px;
  }

  .page-header .header-line {
    margin: 2px 0;
    font-family: fantasy;
    font-size: 20px;
    color: #f4d9b8;
  }

  .page-header .header-line:first-child::before {
    content: "$ ";
    color: #d97a3f;
  }

  .page-header .value {
    color: #ffffff;
    font-weight: bold;
  }

  /*Блочная раскладка */
  .content {
    margin: 12px 0 0 0;
    padding: 0 12px;
    overflow: hidden;
  }

  .panel {
    background: #ffffff;
    border: 1px solid #d5dde3;
    border-radius: 4px;
    padding: 14px 16px;
    margin-bottom: 12px;
  }

  .panel > h2 {
    margin-top: 0;
    font-size: 18px;
    color: #7dcc8b;
    padding-bottom: 8px;
  
  }


  .form-panel   { float: left;  width: 40%; }
  .canvas-panel { float: right; width: 58%; text-align: center; }
  .results-panel { clear: both; }

  /*Форма*/
  .field { margin-bottom: 18px; }

  .field > .caption {
    display: block;
    font-weight: bold;
    margin-bottom: 6px;
    color: #21e21e;
  }

  .hint { display: block; font-size: 12px; color: #66727d; margin-top: 4px; }

  .error-msg { display: block; font-size: 12px; color: #c0392b; min-height: 14px; margin-top: 4px; }

  .check-group { overflow: hidden; }

  .check-group > label {
    display: inline-block;
    width: 64px;
    white-space: nowrap;
    margin: 0 6px 6px 0;
    padding: 6px 8px;
    border: 1px solid #b7c2ca;
    border-radius: 3px;
    background: #f4f6f8;
    cursor: pointer;
  }

  .check-group > label:hover { background: #e3e8ec; }

  input[type="text"], select {
    width: 100%;
    padding: 8px 10px;
    border: 1px solid #b7c2ca;
    border-radius: 3px;
    font-size: 15px;
    font-family: inherit;
  }

  input[type="text"]:focus, select:focus {
    outline: none;
    border-color: #1b3a53;
    box-shadow: 0 0 0 2px rgba(27, 58, 83, 0.15);
  }

  input[type="text"]:invalid { border-color: #c0392b; }

  button { font-family: inherit; }

  .submit-btn {
    padding: 10px 22px;
    background: #643f0b;
    color: #ffffff;
    border: none;
    border-radius: 3px;
    font-size: 15px;
    cursor: pointer;
  }

  .submit-btn:hover { background: #da8918; }

  #area-canvas {
    max-width: 100%;
    border: 1px solid #d5dde3;
    background: #ffffff;
    cursor: crosshair;
  }

  .canvas-message {
    margin-top: 10px;
    padding: 8px 10px;
    background: #f4f6f8;
    border-left: 3px solid #d97a3f;
    font-size: 13px;
    min-height: 34px;
    text-align: left;
  }

  .canvas-message.error { border-left-color: #c0392b; color: #c0392b; }

  .canvas-hint { font-size: 12px; color: #66727d; margin: 6px 0 0 0; }

  /*Таблица результатов*/
  table {
    width: 100%;
    border-collapse: collapse;
    font-family: "Consolas", "Courier New", monospace;
    font-size: 13px;
  }

  table > thead > tr > th {
    background: #643f0b;
    color: #ffffff;
    padding: 8px 6px;
    text-align: left;
  }

  table td { padding: 7px 6px; border-bottom: 1px solid #e3e8ec; }

  #results-body tr:nth-child(even) { background: #f4f6f8; }
  #results-body tr:hover { background: #eef2f5; }

  .hit-yes { color: #1c7a3e; font-weight: bold; }
  .hit-no  { color: #c0392b; font-weight: bold; }

  .empty-row td { text-align: center; color: #8a97a1; font-style: italic; }

  @media (max-width: 720px) {
    .form-panel, .canvas-panel { float: none; width: 100%; }
  }
</style>
</head>
<body>

<header class="page-header">
  <p class="header-line">ФИО: <span class="value">Назаренко Егор Сергеевич</span></p>
  <p class="header-line">Группа: <span class="value">Р3208</span></p>
  <p class="header-line">Вариант: <span class="value">668751</span></p>
</header>

<main class="content">

  <section class="panel form-panel">
    <h2>Проверка точки</h2>
    <form id="check-form" method="get" action="<%= ctx %>/controller" novalidate>

      <div class="field">
        <span class="caption">X (можно выбрать несколько)</span>
        <div class="check-group" id="x-group">
<% for (int i = -4; i <= 4; i++) { %>
          <label><input type="checkbox" name="x" value="<%= i %>"> <%= i %></label>
<% } %>
        </div>
        <span class="error-msg" id="x-error"></span>
      </div>

      <div class="field">
        <label class="caption" for="y-input">Y</label>
        <input type="text" id="y-input" name="y" placeholder="от -5 до 3" autocomplete="off" inputmode="decimal">
        <span class="hint">Допустимые значения: от -5 до 3</span>
        <span class="error-msg" id="y-error"></span>
      </div>

      <div class="field">
        <label class="caption" for="r-select">R</label>
        <select id="r-select" name="r">
          <option value="">— выберите R —</option>
<% for (String rv : AreaChecker.R_VALUES) { %>
          <option value="<%= rv %>"<%= rv.equals(preselectedR) ? " selected" : "" %>><%= rv %></option>
<% } %>
        </select>
        <span class="error-msg" id="r-error"></span>
      </div>

      <button type="submit" class="submit-btn">Проверить</button>
    </form>
  </section>

  <section class="panel canvas-panel">
    <h2>Область (вариант)</h2>
    <canvas id="area-canvas" width="420" height="420"></canvas>
    <p class="canvas-hint">Выберите R и кликните по рисунку: координаты точки определятся автоматически.</p>
    <div class="canvas-message" id="canvas-message">Сообщения появятся здесь.</div>
  </section>

</main>

<div class="content">
  <section class="panel results-panel">
    <h2>Результаты проверок</h2>
    <table id="results-table">
      <thead>
        <tr>
          <th>№</th>
          <th>X</th>
          <th>Y</th>
          <th>R</th>
          <th>Результат</th>
        </tr>
      </thead>
      <tbody id="results-body">
<% if (results.isEmpty()) { %>
        <tr class="empty-row"><td colspan="5">Пока нет ни одной проверки</td></tr>
<% } else {
       int n = 0;
       for (PointResult p : results) {
           n++; %>
        <tr>
          <td><%= n %></td>
          <td><%= p.getX() %></td>
          <td><%= p.getY() %></td>
          <td><%= p.getR() %></td>
          <td class="<%= p.isHit() ? "hit-yes" : "hit-no" %>"><%= p.isHit() ? "Попадание" : "Не попадание" %></td>
        </tr>
<%     }
   } %>
      </tbody>
    </table>
  </section>
</div>

<script>
  // Данные из Bean-компонента для рисования точек на canvas
  window.APP_DATA = {
    contextPath: "<%= ctx %>",
    points: [<% for (int i = 0; i < results.size(); i++) { PointResult p = results.get(i); %><%= i > 0 ? "," : "" %>{"x":"<%= p.getX() %>","y":"<%= p.getY() %>","r":"<%= p.getR() %>","hit":<%= p.isHit() %>}<% } %>]
  };
</script>
<script src="<%= ctx %>/resources/app.js"></script>
</body>
</html>
