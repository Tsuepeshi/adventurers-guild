<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ошибка — Гильдия искателей приключений</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<c:set var="errorStatus" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="errorMessage" value="${requestScope['jakarta.servlet.error.message']}"/>
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <section class="empty-state error-page">
        <p class="error-code"><c:out value="${empty errorStatus ? 'Ошибка' : errorStatus}"/></p>
        <c:choose>
            <c:when test="${errorStatus == 403}">
                <h2>Доступ запрещён</h2>
                <p class="muted">У вашей роли нет прав на этот раздел. Войдите под подходящей учётной записью.</p>
            </c:when>
            <c:when test="${errorStatus == 404}">
                <h2>Страница не найдена</h2>
                <p class="muted">Возможно, адрес указан с опечаткой или запись была удалена.</p>
                <c:if test="${not empty errorMessage}">
                    <p class="muted"><c:out value="${errorMessage}"/></p>
                </c:if>
            </c:when>
            <c:when test="${errorStatus == 500}">
                <h2>Внутренняя ошибка сервера</h2>
                <p class="muted">Что-то пошло не так. Попробуйте вернуться на главную или повторить действие позже.</p>
            </c:when>
            <c:otherwise>
                <h2>Произошла ошибка</h2>
                <p class="muted">Попробуйте вернуться на главную страницу.</p>
            </c:otherwise>
        </c:choose>
        <div class="error-actions">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/">На главную</a>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/quests">Доска квестов</a>
        </div>
    </section>
</div>
</body>
</html>
