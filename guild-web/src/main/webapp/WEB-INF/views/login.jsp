<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Вход в гильдию</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body class="auth-page">
<div class="auth-card">
    <img class="auth-logo" src="${pageContext.request.contextPath}/static/img/logo-crest.svg" alt="">
    <h1>Вход в гильдию</h1>
    <p class="subtitle">Работник гильдии или искатель приключений</p>

    <c:if test="${not empty error}">
        <div class="alert-error"><c:out value="${error}"/></div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login" class="auth-form">
        <label class="form-field">
            Логин
            <input type="text" name="login" value="<c:out value='${login}'/>" autocomplete="username" required>
        </label>
        <label class="form-field">
            Пароль
            <input type="password" name="password" autocomplete="current-password" required>
        </label>
        <button type="submit" class="btn btn-primary">Войти</button>
    </form>

    <div class="demo-hint">
        <p>Тестовые аккаунты:</p>
        <p><code>worker / worker123</code> — работник гильдии</p>
        <p><code>adventurer / adventurer123</code> — искатель приключений</p>
    </div>

    <p class="auth-back"><a class="link" href="${pageContext.request.contextPath}/">← На главную</a></p>
</div>
</body>
</html>
