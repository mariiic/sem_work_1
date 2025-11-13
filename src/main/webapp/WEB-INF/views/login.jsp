<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<html>
<head>
    <title>Title</title>
</head>
<body class="createPostBody">
<p>Войдите в аккаунт или зарегистрируйтесь</p>
<div class="form">
    <form method="post">
        <input type="text" name="login" placeholder="Логин" class="postContentInput">
        <input type="text" name="password" placeholder="Пароль" class="postContentInput">
        <div class="postButtons">
            <input type="submit" value="Войти" class="clickButton">
            <a href="/service-search" class="clickButton" style="display: flex; align-items: center; justify-content: center;">Отмена</a>
        </div>
    </form>
</div>
<a href="${pageContext.servletContext.contextPath}/registration">Зарегистрироваться</a>
<c:if test="${not empty error}">
    <p>Ошибка: ${error}</p>
</c:if>
</body>
</html>
