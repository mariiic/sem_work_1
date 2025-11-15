<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:useBean id="reviews" scope="request" type="java.util.List"/>
<html>
<head>
    <title>Title</title>
    <t:styles/>
</head>
<body class="authorizationBody" style="margin: 30px">
<t:provider provider="${provider}"></t:provider>
    <div class="reviewContainer">
        <h2>Отзывы от клиентов</h2>
        <c:if test="${empty reviews}">
            <p>Ещё нет отзывов</p>
        </c:if>
        <c:if test="${not empty reviews}">
            <c:forEach var="review" items="${reviews}">
                <t:review review="${review}"/>
            </c:forEach>
        </c:if>
    </div>

</body>
</html>
