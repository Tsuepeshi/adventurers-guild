<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Филиал — <c:out value="${guild.city}"/></title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <a class="back-link" href="${pageContext.request.contextPath}/guilds">← К списку филиалов</a>

    <div class="page-head">
        <div>
            <h2 class="page-title"><c:out value="${guild.city}"/></h2>
            <p class="subtitle">Герои и квесты филиала гильдии</p>
        </div>
        <span class="badge">Репутация: ${guild.reputation}</span>
    </div>

    <section class="stats">
        <div class="stat-card">
            <span class="stat-label">Репутация</span>
            <strong>${guild.reputation}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Герои филиала</span>
            <strong>${guildHeroes.size()}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Квесты филиала</span>
            <strong>${guildQuests.size()}</strong>
        </div>
    </section>

    <div class="detail-layout">
        <div>
            <section class="panel">
                <h2><img src="${pageContext.request.contextPath}/static/img/icon-user.svg" alt="">Герои филиала</h2>
                <c:choose>
                    <c:when test="${empty guildHeroes}">
                        <p class="muted">В филиале пока нет героев.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="hero-grid">
                            <c:forEach var="hero" items="${guildHeroes}">
                                <a class="hero-card" href="${pageContext.request.contextPath}/heroes/${hero.id}">
                                    <img class="hero-card__icon"
                                         src="${pageContext.request.contextPath}/static/img/class-${fn:toLowerCase(hero.heroClass)}.svg"
                                         alt="${hero.heroClass}">
                                    <div class="hero-card__body">
                                        <h3><c:out value="${hero.name}"/></h3>
                                        <p class="muted">${hero.heroClass} · уровень ${hero.level}</p>
                                    </div>
                                    <img class="hero-card__rank"
                                         src="${pageContext.request.contextPath}/static/img/rank-${fn:toLowerCase(hero.rank)}.svg"
                                         alt="Ранг ${hero.rank}">
                                </a>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>

        <div>
            <section class="panel">
                <h2><img src="${pageContext.request.contextPath}/static/img/icon-quest.svg" alt="">Квесты филиала</h2>
                <c:choose>
                    <c:when test="${empty guildQuests}">
                        <p class="muted">У филиала пока нет квестов.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="quest-board quest-board--single">
                            <c:forEach var="quest" items="${guildQuests}">
                                <article class="quest-card">
                                    <div class="quest-card__head">
                                        <img class="rank-img"
                                             src="${pageContext.request.contextPath}/static/img/rank-${fn:toLowerCase(quest.rank)}.svg"
                                             alt="Ранг ${quest.rank}">
                                        <h3><c:out value="${quest.title}"/></h3>
                                    </div>
                                    <div class="quest-card__footer">
                                        <c:choose>
                                            <c:when test="${quest.status == 'OPEN'}">
                                                <span class="status status-open">Открыт</span>
                                            </c:when>
                                            <c:when test="${quest.status == 'IN_PROGRESS'}">
                                                <span class="status status-in_progress">В работе</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status status-completed">Завершён</span>
                                            </c:otherwise>
                                        </c:choose>
                                        <span class="muted">${quest.rewardGold} золота</span>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </div>
</div>
</body>
</html>
