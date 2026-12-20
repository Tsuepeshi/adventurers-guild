<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Гильдия искателей приключений</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<div class="page">
    <header class="topbar">
        <img class="logo" src="${pageContext.request.contextPath}/static/img/logo-crest.svg" alt="">
        <div>
            <h1>Гильдия искателей приключений</h1>
            <p class="subtitle">Веб-модуль этапа 3 запущен · данные из PostgreSQL</p>
        </div>
    </header>

    <section class="stats">
        <div class="stat-card">
            <span class="stat-label">Филиалы</span>
            <strong>${guilds.size()}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Герои</span>
            <strong>${heroes.size()}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Квесты</span>
            <strong>${quests.size()}</strong>
        </div>
    </section>

    <section class="columns">
        <div class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-guild.svg" alt="">Филиалы</h2>
            <ul class="item-list">
                <c:forEach var="guild" items="${guilds}">
                    <li>
                        <span><c:out value="${guild.city}"/></span>
                        <span class="muted">репутация ${guild.reputation}</span>
                    </li>
                </c:forEach>
            </ul>
        </div>

        <div class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-user.svg" alt="">Герои</h2>
            <ul class="item-list">
                <c:forEach var="hero" items="${heroes}">
                    <li>
                        <span><c:out value="${hero.name}"/></span>
                        <span class="muted">${hero.heroClass} · ранг ${hero.rank}</span>
                    </li>
                </c:forEach>
            </ul>
        </div>

        <div class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-quest.svg" alt="">Квесты</h2>
            <ul class="item-list">
                <c:forEach var="quest" items="${quests}">
                    <li>
                        <span><c:out value="${quest.title}"/></span>
                        <span class="badge">${quest.rank}</span>
                    </li>
                </c:forEach>
            </ul>
        </div>
    </section>

    <p class="hint">Страница отрисована JSP, данные получены сервлетом из GuildService.</p>
</div>
</body>
</html>
