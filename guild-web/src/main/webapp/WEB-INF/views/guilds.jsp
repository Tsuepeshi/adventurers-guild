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
        <span class="muted">Всего филиалов: ${guilds.size()}</span>
    </div>

    <c:choose>
        <c:when test="${empty guilds}">
            <div class="empty-state">Филиалов пока нет.</div>
        </c:when>
        <c:otherwise>
            <div class="card-grid">
                <c:forEach var="guild" items="${guilds}">
                    <article class="info-card">
                        <img class="info-card__icon"
                             src="${pageContext.request.contextPath}/static/img/icon-guild.svg" alt="">
                        <h3><c:out value="${guild.city}"/></h3>
                        <p class="muted">Репутация: ${guild.reputation}</p>
                        <p class="muted">
                            Героев: ${heroCounts[guild.id] != null ? heroCounts[guild.id] : 0}
                            · квестов: ${questCounts[guild.id] != null ? questCounts[guild.id] : 0}
                        </p>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
