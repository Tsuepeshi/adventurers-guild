<%@ page pageEncoding="UTF-8" %>
<header class="topbar">
    <img class="logo" src="${pageContext.request.contextPath}/static/img/logo-crest.svg" alt="">
    <div class="brand">
        <h1><a class="brand-link" href="${pageContext.request.contextPath}/">Гильдия искателей приключений</a></h1>
        <p class="subtitle">Доска квестов, реестр авантюристов и филиалы гильдии</p>
    </div>
    <div class="top-actions">
        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <span class="muted">Вы вошли как <strong><c:out value="${sessionScope.currentUser.login}"/></strong></span>
                <c:choose>
                    <c:when test="${sessionScope.currentUser.role == 'WORKER'}">
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin">Админка</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/cabinet">Кабинет</a>
                    </c:otherwise>
                </c:choose>
                <form method="post" action="${pageContext.request.contextPath}/logout" class="inline-form">
                    <button type="submit" class="btn btn-ghost">Выйти</button>
                </form>
            </c:when>
            <c:otherwise>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Войти</a>
            </c:otherwise>
        </c:choose>
    </div>
</header>
<nav class="main-nav" aria-label="Основная навигация">
    <a class="nav-link" href="${pageContext.request.contextPath}/">Главная</a>
    <a class="nav-link" href="${pageContext.request.contextPath}/quests">Доска квестов</a>
    <a class="nav-link" href="${pageContext.request.contextPath}/heroes">Герои</a>
    <a class="nav-link" href="${pageContext.request.contextPath}/guilds">Филиалы</a>
</nav>
