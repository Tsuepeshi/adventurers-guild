<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Кабинет искателя</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<div class="page">
    <header class="topbar">
        <img class="logo" src="${pageContext.request.contextPath}/static/img/logo-crest.svg" alt="">
        <div class="brand">
            <h1>Кабинет искателя</h1>
            <p class="subtitle">Роль: ADVENTURER · <c:out value="${sessionScope.currentUser.login}"/></p>
        </div>
        <div class="top-actions">
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/">На главную</a>
            <form method="post" action="${pageContext.request.contextPath}/logout" class="inline-form">
                <button type="submit" class="btn btn-ghost">Выйти</button>
            </form>
        </div>
    </header>

    <c:choose>
        <c:when test="${not empty hero}">
            <section class="panel">
                <h2><img src="${pageContext.request.contextPath}/static/img/icon-user.svg" alt="">Мой герой</h2>
                <ul class="item-list">
                    <li><span>Имя</span><span><c:out value="${hero.name}"/></span></li>
                    <li><span>Класс</span><span>${hero.heroClass}</span></li>
                    <li><span>Ранг</span><span class="badge">${hero.rank}</span></li>
                    <li><span>Уровень</span><span>${hero.level}</span></li>
                    <li><span>Золото</span><span>${hero.gold}</span></li>
                    <li><span>Опыт</span><span>${hero.experience}</span></li>
                </ul>
                <p class="hint">Доска квестов и контракты появятся в следующих блоках.</p>
            </section>
        </c:when>
        <c:otherwise>
            <section class="panel">
                <h2>Мой герой</h2>
                <p class="muted">К аккаунту пока не привязан герой.</p>
            </section>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
