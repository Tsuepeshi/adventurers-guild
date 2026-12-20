<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Доска квестов</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <div class="page-head">
        <div>
            <h2 class="page-title">Доска квестов</h2>
            <p class="subtitle">Задания гильдии и их статусы</p>
        </div>
        <div class="filter-tabs">
            <a class="filter-tab ${selectedStatus == 'ALL' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/quests">Все</a>
            <a class="filter-tab ${selectedStatus == 'OPEN' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/quests?status=OPEN">Открытые</a>
            <a class="filter-tab ${selectedStatus == 'IN_PROGRESS' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/quests?status=IN_PROGRESS">В работе</a>
            <a class="filter-tab ${selectedStatus == 'COMPLETED' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/quests?status=COMPLETED">Завершённые</a>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty quests}">
            <div class="empty-state">Квестов с таким статусом пока нет.</div>
        </c:when>
        <c:otherwise>
            <div class="quest-board">
                <c:forEach var="quest" items="${quests}">
                    <article class="quest-card">
                        <div class="quest-card__head">
                            <img class="rank-img"
                                 src="${pageContext.request.contextPath}/static/img/rank-${fn:toLowerCase(quest.rank)}.svg"
                                 alt="Ранг ${quest.rank}">
                            <h3><c:out value="${quest.title}"/></h3>
                        </div>
                        <p class="quest-card__meta">
                            Филиал: <c:out value="${guildCities[quest.guildId]}"/>
                        </p>
                        <div class="quest-card__reward">
                            Награда: <strong>${quest.rewardGold}</strong> золота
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
                            <span class="muted">опыт +${quest.rank.experienceReward}</span>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
