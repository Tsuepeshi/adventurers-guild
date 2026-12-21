<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Филиалы гильдии</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <div class="page-head">
        <div>
            <h2 class="page-title">Филиалы гильдии</h2>
            <p class="subtitle">Города, где находятся представительства</p>
        </div>
        <span class="muted">Найдено филиалов: ${guilds.size()}</span>
    </div>

    <form method="get" action="${pageContext.request.contextPath}/guilds" class="filter-form filter-form--compact">
        <label class="form-field">Город
            <input type="text" name="q" value="<c:out value='${selectedQ}'/>" placeholder="Поиск по городу">
        </label>
        <div class="filter-form__actions">
            <button type="submit" class="btn btn-primary">Применить</button>
            <a class="btn btn-ghost" href="${pageContext.request.contextPath}/guilds">Сбросить</a>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty guilds}">
            <div class="empty-state">Филиалы по заданным условиям не найдены.</div>
        </c:when>
        <c:otherwise>
            <div class="card-grid">
                <c:forEach var="guild" items="${guilds}">
                    <a class="info-card info-card--link" href="${pageContext.request.contextPath}/guilds/${guild.id}">
                        <img class="info-card__icon"
                             src="${pageContext.request.contextPath}/static/img/icon-guild.svg" alt="">
                        <h3><c:out value="${guild.city}"/></h3>
                        <p class="muted">Репутация: ${guild.reputation}</p>
                        <p class="muted">
                            Героев: ${heroCounts[guild.id] != null ? heroCounts[guild.id] : 0}
                            · квестов: ${questCounts[guild.id] != null ? questCounts[guild.id] : 0}
                        </p>
                        <span class="link">Открыть филиал →</span>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
