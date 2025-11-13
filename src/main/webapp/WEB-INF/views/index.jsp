<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:useBean id="providers" scope="request" type="java.util.List"/>
<jsp:useBean id="serviceTypes" scope="request" type="java.util.List"/>
<html>
<head>
    <title>Title</title>
    <%--<t:styles/>--%>
</head>
<body>

    <a href="/profile">
        <img src="images/profile_icon.jpeg" alt="Профиль">
    </a>
    <a href="/profile">
        <p>Перейти в профиль</p>
    </a>

    <div id="autorization">
        <a href="/registration" style="font-size: 25px">Зарегистрироваться</a>
        <a href="/login" style="font-size: 25px">Войти</a>
    </div>

    <h2>Ищите исполнителей услуг!</h2>

    <form method="get" action="/service-search" id="serviceFilter">
        <select name="serviceTypeId" onchange="this.form.submit()">
            <option value="">Выберите тип услуги</option>
            <c:forEach items="${serviceTypes}" var="serviceType">
                <option value="${serviceType.id}"
                    ${param.serviceTypeId == serviceType.id ? 'selected' : ''}>
                        ${serviceType.type}
                </option>
            </c:forEach>
        </select>
    </form>

<div class="providerList">
    <c:if test="${empty providers}">
        <h1>Нет подходящих провайдеров!</h1>
    </c:if>

    <c:if test="${not empty providers}">
        <div class="order">
            <span style="font-size: 20px;">Сортировать по: </span>
            <div class="orderButtons">
                <a href="/service-search?order=DESC"
                   class="sort-btn">
                    Цена выше
                </a>
                <a href="/service-search?order=ASC"
                   class="sort-btn">
                    Цена ниже
                </a>
            </div>

            <c:forEach var="provider" items="${providers}">
                <t:providerWithButtons provider="${provider}"></t:providerWithButtons>
            </c:forEach>
            
            <div class="pagination">
                <c:if test="${page > 1}">
                    <a href="/service-search?page=${page - 1}&order=${order}" class="sort-btn">
                        Назад
                    </a>
                </c:if>
                <p></p>
                <c:if test="${not isLastPage}">
                    <a href="/service-search?page=${page + 1}&order=${order}"
                       class="sort-btn">
                        Вперед
                    </a>
                </c:if>
            </div>
        </div>
    </c:if>
</div>



</body>
</html>
