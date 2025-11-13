<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:useBean id="reviews" scope="request" type="java.util.List"/>
<html>
<head>
    <title>Title</title>
</head>
<body>
<t:provider provider="${provider}"></t:provider>
<div>
    <c:if test="${empty reviews}">
        <h1>Ещё нет отзываов</h1>
    </c:if>
    <c:if test="${not empty reviews}">
        <p>Отзывы от клиентов</p>
        <c:forEach var="review" items="${reviews}">
            <t:review review="${review}"/>
        </c:forEach>
    </c:if>
</div>
</body>
</html>
