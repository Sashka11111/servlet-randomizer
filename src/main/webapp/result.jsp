<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%!
  private String esc(Object value) {
    if (value == null) return "";
    return value.toString().replace("&", "&amp;").replace("<", "&lt;")
      .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#x27;");
  }
%>
<!DOCTYPE html><html lang="uk"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Результат — Рандомайзер</title><link rel="stylesheet" href="style.css"></head>
<body><main class="container result-page">
  <span class="eyebrow">РЕЗУЛЬТАТ ОБРОБКИ</span>
  <h1><%= esc(request.getAttribute("heading") == null ? "Рандомайзер" : request.getAttribute("heading")) %></h1>
  <% if (request.getAttribute("error") != null) { %>
    <div class="error"><strong>Помилка:</strong> <%= esc(request.getAttribute("error")) %></div>
  <% } else {
       if (request.getAttribute("target") != null) { %>
         <p>Згенероване випадкове число: <strong><%= esc(request.getAttribute("target")) %></strong></p>
         <p>Мінімальна відстань: <strong><%= esc(request.getAttribute("distance")) %></strong></p>
       <% } %>
       <div class="result-list">
       <% List<?> items = (List<?>) request.getAttribute("result");
          if (items != null) for (Object item : items) { %>
            <div class="result-item"><%= esc(item) %></div>
       <% } %>
       </div>
       <% if (request.getAttribute("target") != null) { %><p class="muted">Якщо кілька чисел однаково близькі, показано всі варіанти.</p><% } %>
  <% } %>
  <a class="button-link" href="index.html">Повернутися до рандомайзера</a>
</main></body></html>
