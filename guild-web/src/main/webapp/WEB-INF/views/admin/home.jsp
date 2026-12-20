<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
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
    <header class="topbar">
        <img class="logo" src="${pageContext.request.contextPath}/static/img/logo-crest.svg" alt="">
        <div class="brand">
            <h1>Панель работника гильдии</h1>
            <p class="subtitle">Роль: WORKER · <c:out value="${sessionScope.currentUser.login}"/></p>
        </div>
        <div class="top-actions">
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/">На главную</a>
            <form method="post" action="${pageContext.request.contextPath}/logout" class="inline-form">
                <button type="submit" class="btn btn-ghost">Выйти</button>
            </form>
        </div>
    </header>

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
    </section>

    <section class="panel">
        <h2>Админка гильдии</h2>
        <p class="muted">Здесь будут управление филиалами, регистрация героев, создание квестов,
            назначение контрактов, закрытие квестов и повышение рангов.</p>
        <p class="hint">Следующий шаг — наполнить этот раздел действиями.</p>
    </section>
</div>
</body>
</html>
