<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Досье героя — <c:out value="${hero.name}"/></title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <a class="back-link" href="${pageContext.request.contextPath}/heroes">← К реестру героев</a>

    <div class="detail-layout">
        <div>
            <section class="panel detail-card">
                <img class="class-art"
                     src="${pageContext.request.contextPath}/static/img/class-${fn:toLowerCase(hero.heroClass)}-art.jpg"
                     alt="${hero.heroClass}">
                <div class="brand">
                    <div class="detail-title">
                        <h2><c:out value="${hero.name}"/></h2>
                        <img class="rank-img rank-img--lg"
                             src="${pageContext.request.contextPath}/static/img/rank-${fn:toLowerCase(hero.rank)}.svg"
                             alt="Ранг ${hero.rank}">
                    </div>
                    <p class="muted">
                        ${hero.heroClass} · филиал
                        <c:out value="${empty guild ? '—' : guild.city}"/>
                    </p>
                    <ul class="item-list">
                        <li><span>Уровень</span><span>${hero.level}</span></li>
                        <li><span>Золото</span><span>${hero.gold}</span></li>
                        <li><span>Опыт</span><span>${hero.experience}</span></li>
                        <li><span>Репутация филиала</span><span>${empty guild ? '—' : guild.reputation}</span></li>
                    </ul>
                </div>
            </section>

            <section class="panel detail-section">
                <h2><img src="${pageContext.request.contextPath}/static/img/icon-skill.svg" alt="">Навыки</h2>
                <c:choose>
                    <c:when test="${empty heroSkills}">
                        <p class="muted">Герой ещё не обучился навыкам.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="item-list">
                            <c:forEach var="skill" items="${heroSkills}">
                                <li>
                                    <span><c:out value="${skill.name}"/></span>
                                    <span class="muted">${skill.category}</span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>

        <div>
            <section class="panel">
                <h2><img src="${pageContext.request.contextPath}/static/img/icon-contract.svg" alt="">Контракты</h2>
                <c:choose>
                    <c:when test="${empty contracts}">
                        <p class="muted">Контрактов пока нет.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="item-list">
                            <c:forEach var="contract" items="${contracts}">
                                <li>
                                    <span><c:out value="${questTitles[contract.questId]}"/></span>
                                    <span class="muted">${contract.completed ? 'завершён' : 'активен'}</span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>

            <section class="panel detail-section">
                <h2><img src="${pageContext.request.contextPath}/static/img/icon-trophy.svg" alt="">Трофеи</h2>
                <c:choose>
                    <c:when test="${empty trophies}">
                        <p class="muted">Трофеев пока нет.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="item-list">
                            <c:forEach var="trophy" items="${trophies}">
                                <li>
                                    <span><c:out value="${trophy.name}"/></span>
                                    <span class="muted">${trophy.rarity} · ${trophy.estimatedValue} золота</span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </div>
</div>
</body>
</html>
