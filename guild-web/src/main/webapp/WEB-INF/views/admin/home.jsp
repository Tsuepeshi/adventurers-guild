<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Панель работника гильдии</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <div class="page-head">
        <div>
            <h2 class="page-title">Панель работника гильдии</h2>
            <p class="subtitle">Роль: WORKER · <c:out value="${sessionScope.currentUser.login}"/></p>
        </div>
    </div>

    <c:if test="${not empty flashSuccess}">
        <div class="alert-success"><c:out value="${flashSuccess}"/></div>
    </c:if>
    <c:if test="${not empty flashError}">
        <div class="alert-error"><c:out value="${flashError}"/></div>
    </c:if>

    <section class="stats">
        <div class="stat-card">
            <span class="stat-label">Филиалы</span>
            <strong>${guildCount}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Герои</span>
            <strong>${heroCount}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Квесты</span>
            <strong>${questCount}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Открытые квесты</span>
            <strong>${openQuestCount}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Контракты</span>
            <strong>${contractCount}</strong>
        </div>
        <div class="stat-card">
            <span class="stat-label">Активные контракты</span>
            <strong>${activeContractCount}</strong>
        </div>
    </section>

    <div class="admin-grid">
        <section class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-guild.svg" alt="">Филиалы</h2>
            <c:choose>
                <c:when test="${empty guilds}">
                    <p class="muted">Филиалов пока нет.</p>
                </c:when>
                <c:otherwise>
                    <ul class="item-list admin-list">
                        <c:forEach var="guild" items="${guilds}">
                            <li>
                                <span><strong>#${guild.id}</strong> <c:out value="${guild.city}"/></span>
                                <span class="muted">репутация ${guild.reputation}</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>

            <details class="admin-details">
                <summary>Добавить филиал</summary>
                <form method="post" action="${pageContext.request.contextPath}/admin/action" class="admin-form">
                    <input type="hidden" name="action" value="createGuild">
                    <label class="form-field">Город
                        <input type="text" name="city" required maxlength="100">
                    </label>
                    <label class="form-field">Начальная репутация
                        <input type="number" name="reputation" value="50" min="0" required>
                    </label>
                    <button type="submit" class="btn btn-primary">Добавить филиал</button>
                </form>
            </details>
        </section>

        <section class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-user.svg" alt="">Герои</h2>
            <c:choose>
                <c:when test="${empty heroes}">
                    <p class="muted">Героев пока нет.</p>
                </c:when>
                <c:otherwise>
                    <ul class="item-list admin-list">
                        <c:forEach var="hero" items="${heroes}">
                            <li>
                                <span>
                                    <strong>#${hero.id}</strong> <c:out value="${hero.name}"/>
                                    <span class="muted">${hero.heroClass} · ${hero.rank} · ур. ${hero.level}
                                        · <c:out value="${guildCities[hero.guildId]}"/></span>
                                </span>
                                <span class="muted">${hero.gold} зол. · ${hero.experience} опыта</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>

            <details class="admin-details">
                <summary>Зарегистрировать героя</summary>
                <c:choose>
                    <c:when test="${empty guilds}">
                        <p class="muted">Сначала создайте хотя бы один филиал.</p>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/admin/action" class="admin-form">
                            <input type="hidden" name="action" value="registerHero">
                            <label class="form-field">Имя
                                <input type="text" name="name" required maxlength="100">
                            </label>
                            <label class="form-field">Класс
                                <select name="heroClass" required>
                                    <c:forEach var="hc" items="${heroClasses}">
                                        <option value="${hc}">${hc}</option>
                                    </c:forEach>
                                </select>
                            </label>
                            <label class="form-field">Уровень
                                <input type="number" name="level" value="1" min="1" required>
                            </label>
                            <label class="form-field">Филиал
                                <select name="guildId" required>
                                    <c:forEach var="guild" items="${guilds}">
                                        <option value="${guild.id}"><c:out value="${guild.city}"/></option>
                                    </c:forEach>
                                </select>
                            </label>
                            <button type="submit" class="btn btn-primary">Зарегистрировать героя</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </details>
        </section>

        <section class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-quest.svg" alt="">Квесты</h2>
            <c:choose>
                <c:when test="${empty quests}">
                    <p class="muted">Квестов пока нет.</p>
                </c:when>
                <c:otherwise>
                    <ul class="item-list admin-list">
                        <c:forEach var="quest" items="${quests}">
                            <li>
                                <span>
                                    <strong>#${quest.id}</strong> <c:out value="${quest.title}"/>
                                    <span class="muted">ранг ${quest.rank} ·
                                        <c:out value="${guildCities[quest.guildId]}"/></span>
                                </span>
                                <span class="contract-actions">
                                    <span class="muted">${quest.rewardGold} зол.</span>
                                    <span class="status status-${fn:toLowerCase(quest.status)}">${quest.status}</span>
                                    <c:choose>
                                        <c:when test="${empty questContractCounts[quest.id]}">
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/action"
                                                  class="inline-form">
                                                <input type="hidden" name="action" value="deleteQuest">
                                                <input type="hidden" name="questId" value="${quest.id}">
                                                <button type="submit" class="btn btn-danger btn-small">Удалить</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="muted">есть контракты</span>
                                        </c:otherwise>
                                    </c:choose>
                                </span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>

            <details class="admin-details">
                <summary>Создать квест</summary>
                <c:choose>
                    <c:when test="${empty guilds}">
                        <p class="muted">Сначала создайте хотя бы один филиал.</p>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/admin/action" class="admin-form">
                            <input type="hidden" name="action" value="createQuest">
                            <label class="form-field">Название
                                <input type="text" name="title" required maxlength="200">
                            </label>
                            <label class="form-field">Ранг
                                <select name="rank" required>
                                    <c:forEach var="qr" items="${questRanks}">
                                        <option value="${qr}">${qr}</option>
                                    </c:forEach>
                                </select>
                            </label>
                            <label class="form-field">Награда, золото
                                <input type="number" name="rewardGold" value="50" min="1" required>
                            </label>
                            <label class="form-field">Филиал
                                <select name="guildId" required>
                                    <c:forEach var="guild" items="${guilds}">
                                        <option value="${guild.id}"><c:out value="${guild.city}"/></option>
                                    </c:forEach>
                                </select>
                            </label>
                            <button type="submit" class="btn btn-primary">Создать квест</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </details>
        </section>

        <section class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-contract.svg" alt="">Контракты</h2>
            <c:choose>
                <c:when test="${empty contracts}">
                    <p class="muted">Контрактов пока нет.</p>
                </c:when>
                <c:otherwise>
                    <ul class="item-list admin-list">
                        <c:forEach var="contract" items="${contracts}">
                            <li>
                                <span>
                                    <strong>#${contract.id}</strong>
                                    <c:out value="${heroNames[contract.heroId]}"/> —
                                    <c:out value="${questTitles[contract.questId]}"/>
                                </span>
                                <span class="contract-actions">
                                    <c:choose>
                                        <c:when test="${contract.completed}">
                                            <span class="status status-completed">завершён</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="status status-in_progress">в работе</span>
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/action"
                                                  class="inline-form">
                                                <input type="hidden" name="action" value="completeContract">
                                                <input type="hidden" name="contractId" value="${contract.id}">
                                                <button type="submit" class="btn btn-secondary btn-small">Завершить</button>
                                            </form>
                                        </c:otherwise>
                                    </c:choose>
                                </span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>

            <details class="admin-details">
                <summary>Заключить контракт</summary>
                <c:choose>
                    <c:when test="${empty heroes or empty openQuests}">
                        <p class="muted">Нужны хотя бы один герой и один открытый квест.</p>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/admin/action" class="admin-form">
                            <input type="hidden" name="action" value="assignQuest">
                            <label class="form-field">Герой
                                <select name="heroId" required>
                                    <c:forEach var="hero" items="${heroes}">
                                        <option value="${hero.id}">
                                            <c:out value="${hero.name}"/> (ранг ${hero.rank}, ${hero.heroClass})
                                        </option>
                                    </c:forEach>
                                </select>
                            </label>
                            <label class="form-field">Открытый квест
                                <select name="questId" required>
                                    <c:forEach var="quest" items="${openQuests}">
                                        <option value="${quest.id}">
                                            <c:out value="${quest.title}"/> (ранг ${quest.rank}, ${quest.rewardGold} зол.)
                                        </option>
                                    </c:forEach>
                                </select>
                            </label>
                            <button type="submit" class="btn btn-primary">Заключить контракт</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </details>
        </section>

        <section class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/rank-s.svg" alt="">Повышение рангов</h2>
            <c:choose>
                <c:when test="${empty promoteCandidates}">
                    <p class="muted">Нет героев, готовых к повышению ранга.</p>
                </c:when>
                <c:otherwise>
                    <ul class="item-list admin-list">
                        <c:forEach var="hero" items="${promoteCandidates}">
                            <li>
                                <span>
                                    <strong>#${hero.id}</strong> <c:out value="${hero.name}"/>
                                    <span class="muted">ранг ${hero.rank} · опыт ${hero.experience}
                                        / ${hero.rank.requiredExperienceForNext}</span>
                                </span>
                                <form method="post"
                                      action="${pageContext.request.contextPath}/admin/action"
                                      class="inline-form">
                                    <input type="hidden" name="action" value="promoteHero">
                                    <input type="hidden" name="heroId" value="${hero.id}">
                                    <button type="submit" class="btn btn-secondary btn-small">Повысить ранг</button>
                                </form>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-skill.svg" alt="">Навыки</h2>
            <c:choose>
                <c:when test="${empty skills}">
                    <p class="muted">Навыков пока нет.</p>
                </c:when>
                <c:otherwise>
                    <ul class="item-list admin-list">
                        <c:forEach var="skill" items="${skills}">
                            <li>
                                <span><strong>#${skill.id}</strong> <c:out value="${skill.name}"/></span>
                                <span class="muted">${skill.category}</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>

            <details class="admin-details">
                <summary>Зарегистрировать навык</summary>
                <form method="post" action="${pageContext.request.contextPath}/admin/action" class="admin-form">
                    <input type="hidden" name="action" value="createSkill">
                    <label class="form-field">Название
                        <input type="text" name="name" required maxlength="100">
                    </label>
                    <label class="form-field">Категория
                        <input type="text" name="category" required maxlength="60">
                    </label>
                    <button type="submit" class="btn btn-primary">Зарегистрировать навык</button>
                </form>
            </details>

            <details class="admin-details">
                <summary>Обучить героя</summary>
                <c:choose>
                    <c:when test="${empty heroes or empty skills}">
                        <p class="muted">Нужны хотя бы один герой и один навык.</p>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/admin/action" class="admin-form">
                            <input type="hidden" name="action" value="learnSkill">
                            <label class="form-field">Герой
                                <select name="heroId" required>
                                    <c:forEach var="hero" items="${heroes}">
                                        <option value="${hero.id}"><c:out value="${hero.name}"/></option>
                                    </c:forEach>
                                </select>
                            </label>
                            <label class="form-field">Навык
                                <select name="skillId" required>
                                    <c:forEach var="skill" items="${skills}">
                                        <option value="${skill.id}">
                                            <c:out value="${skill.name}"/> (${skill.category})
                                        </option>
                                    </c:forEach>
                                </select>
                            </label>
                            <button type="submit" class="btn btn-primary">Обучить навыку</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </details>
        </section>

        <section class="panel">
            <h2><img src="${pageContext.request.contextPath}/static/img/icon-trophy.svg" alt="">Трофеи</h2>
            <c:choose>
                <c:when test="${empty trophies}">
                    <p class="muted">Трофеев пока нет.</p>
                </c:when>
                <c:otherwise>
                    <ul class="item-list admin-list">
                        <c:forEach var="trophy" items="${trophies}">
                            <li>
                                <span>
                                    <strong>#${trophy.id}</strong> <c:out value="${trophy.name}"/>
                                    <span class="muted">${trophy.rarity} ·
                                        <c:out value="${heroNames[trophy.ownerHeroId]}"/></span>
                                </span>
                                <span class="muted">${trophy.estimatedValue} зол.</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>

            <details class="admin-details">
                <summary>Зарегистрировать трофей</summary>
                <c:choose>
                    <c:when test="${empty heroes}">
                        <p class="muted">Сначала зарегистрируйте героя.</p>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/admin/action" class="admin-form">
                            <input type="hidden" name="action" value="registerTrophy">
                            <label class="form-field">Название
                                <input type="text" name="name" required maxlength="100">
                            </label>
                            <label class="form-field">Редкость
                                <select name="rarity" required>
                                    <c:forEach var="rarity" items="${trophyRarities}">
                                        <option value="${rarity}">${rarity}</option>
                                    </c:forEach>
                                </select>
                            </label>
                            <label class="form-field">Стоимость, золото
                                <input type="number" name="value" value="100" min="0" required>
                            </label>
                            <label class="form-field">Владелец
                                <select name="heroId" required>
                                    <c:forEach var="hero" items="${heroes}">
                                        <option value="${hero.id}"><c:out value="${hero.name}"/></option>
                                    </c:forEach>
                                </select>
                            </label>
                            <button type="submit" class="btn btn-primary">Зарегистрировать трофей</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </details>
        </section>
    </div>
</div>
</body>
</html>
