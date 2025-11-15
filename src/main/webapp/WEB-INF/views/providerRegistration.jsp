<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:useBean id="serviceTypes" scope="request" type="java.util.List"/>
<html>
<head>
    <title>Title</title>
    <t:styles/>
</head>
<body class="authorizationBody">
<p>Зарегистроваться</p>
<div class="form">
    <form method="post">
        <input type="text" name="login" placeholder="Логин" class="contentInput">
        <input type="text" name="password" placeholder="Пароль" class="contentInput">
        <input type="text" name="passwordRepeat" placeholder="Повторите пароль" class="contentInput">
        <p class="hint">Введите username Telegram (например, @username)</p>
        <input type="text" name="telegram" placeholder="Телеграм" class="contentInput">
        <p class="hint">Ведите номер телефона в формате 8********** или +7**********</p>
        <input type="text" name="phoneNumber" placeholder="Номер телефона" class="contentInput">
        <select name="serviceTypeId">
            <option value="">Выберите тип услуги</option>
            <c:forEach items="${serviceTypes}" var="serviceType">
                <option value="${serviceType.id}">${serviceType.type}</option>
            </c:forEach>
        </select>
        <input type="text" name="description" placeholder="Описание" class="contentInput">
        <input type="text" name="minPrice" placeholder="Минимальная цена за услугу" class="contentInput">
        <input type="text" name="maxPrice" placeholder="Максимальная цена за услугу" class="contentInput">
        <div class="clickButtonsContainer">
            <input type="submit" value="Зарегистрироваться" class="clickButton">
            <a href="/service-search" class="clickButton" style="display: flex; align-items: center; justify-content: center;">Отмена</a>
        </div>
    </form>
</div>
<a href="${pageContext.servletContext.contextPath}/login">У меня уже есть аккаунт</a>
<c:if test="${not empty error}">
    <p>Ошибка: ${error}</p>
</c:if>
</body>
</html>
