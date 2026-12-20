<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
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
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <div class="page-head">
        <div>
            <h2 class="page-title">Кабинет искателя</h2>
            <p class="subtitle">Роль: ADVENTURER · <c:out value="${sessionScope.currentUser.login}"/></p>
        </div>
    </div>

    <c:if test="${not empty flashSuccess}">
        <div class="alert-success"><c:out value="${flashSuccess}"/></div>
    </c:if>
    <c:if test="${not empty flashError}">
        <div class="alert-error"><c:out value="${flashError}"/></div>
    </c:if>

    <c:choose>
        <c:when test="${not empty hero}">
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
                        <h2><img src="${pageContext.request.contextPath}/static/img/icon-quest.svg" alt="">Доступные квесты</h2>
                        <c:choose>
                            <c:when test="${empty availableQuests}">
                                <p class="muted">Сейчас нет открытых квестов подходящего ранга.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="quest-board quest-board--single">
                                    <c:forEach var="quest" items="${availableQuests}">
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
                                                · опыт +${quest.rank.experienceReward}
                                            </div>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/cabinet/take-quest"
                                                  class="quest-take-form">
                                                <input type="hidden" name="questId" value="${quest.id}">
                                                <button type="submit" class="btn btn-primary">Взять квест</button>
                                            </form>
                                        </article>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </section>
                </div>

                <div>
                    <section class="panel">
                        <h2><img src="${pageContext.request.contextPath}/static/img/icon-contract.svg" alt="">Мои контракты</h2>
                        <c:choose>
                            <c:when test="${empty contracts}">
                                <p class="muted">Контрактов пока нет.</p>
                            </c:when>
                            <c:otherwise>
                                <ul class="item-list">
                                    <c:forEach var="contract" items="${contracts}">
                                        <li>
                                            <span><c:out value="${questTitles[contract.questId]}"/></span>
                                            <c:choose>
                                                <c:when test="${contract.completed}">
                                                    <span class="status status-completed">завершён</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="status status-in_progress">в работе</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </c:otherwise>
                        </c:choose>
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
