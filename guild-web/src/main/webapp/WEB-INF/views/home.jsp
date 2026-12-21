<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Гильдия искателей приключений</title>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/img/favicon.svg">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body class="home-screen">
<div class="page">
    <%@ include file="/WEB-INF/views/fragments/header.jsp" %>

    <main class="home-menu">
        <h2 class="home-menu__title">Главное меню</h2>

        <nav class="home-menu__list" aria-label="Главное меню">
            <a class="home-menu__item" href="${pageContext.request.contextPath}/quests">Доска квестов</a>
            <a class="home-menu__item" href="${pageContext.request.contextPath}/heroes">Реестр героев</a>
            <a class="home-menu__item" href="${pageContext.request.contextPath}/guilds">Филиалы гильдии</a>
        </nav>
    </main>
</div>
</body>
</html>
