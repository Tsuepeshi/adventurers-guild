<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Реестр героев</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <div class="page-head">
        <div>
            <h2 class="page-title">Реестр авантюристов</h2>
            <p class="subtitle">Герои, состоящие в филиалах гильдии</p>
        </div>
        <span class="muted">Найдено героев: ${heroes.size()}</span>
    </div>

    <form method="get" action="${pageContext.request.contextPath}/heroes" class="filter-form">
        <label class="form-field">Имя
            <input type="text" name="q" value="<c:out value='${selectedQ}'/>" placeholder="Поиск по имени">
        </label>
        <label class="form-field">Класс
            <select name="heroClass">
                <option value="">Все классы</option>
                <c:forEach var="hc" items="${heroClasses}">
                    <option value="${hc}" ${selectedClass == hc ? 'selected' : ''}>${hc}</option>
                </c:forEach>
            </select>
        </label>
        <label class="form-field">Ранг
            <select name="rank">
                <option value="">Все ранги</option>
                <c:forEach var="hr" items="${heroRanks}">
                    <option value="${hr}" ${selectedRank == hr ? 'selected' : ''}>${hr}</option>
                </c:forEach>
            </select>
        </label>
        <label class="form-field">Филиал
            <select name="guildId">
                <option value="">Все филиалы</option>
                <c:forEach var="guild" items="${guilds}">
                    <option value="${guild.id}" ${selectedGuildId == guild.id ? 'selected' : ''}>
                        <c:out value="${guild.city}"/>
                    </option>
                </c:forEach>
            </select>
        </label>
        <div class="filter-form__actions">
            <button type="submit" class="btn btn-primary">Применить</button>
            <a class="btn btn-ghost" href="${pageContext.request.contextPath}/heroes">Сбросить</a>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty heroes}">
            <div class="empty-state">Герои по заданным условиям не найдены.</div>
        </c:when>
        <c:otherwise>
            <div class="hero-grid">
                <c:forEach var="hero" items="${heroes}">
                    <a class="hero-card" href="${pageContext.request.contextPath}/heroes/${hero.id}">
                        <img class="hero-card__icon"
                             src="${pageContext.request.contextPath}/static/img/class-${fn:toLowerCase(hero.heroClass)}.svg"
                             alt="${hero.heroClass}">
                        <div class="hero-card__body">
                            <h3><c:out value="${hero.name}"/></h3>
                            <p class="muted">${hero.heroClass} · уровень ${hero.level}</p>
                            <p class="muted">Филиал: <c:out value="${guildCities[hero.guildId]}"/></p>
                        </div>
                        <img class="hero-card__rank"
                             src="${pageContext.request.contextPath}/static/img/rank-${fn:toLowerCase(hero.rank)}.svg"
                             alt="Ранг ${hero.rank}">
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
