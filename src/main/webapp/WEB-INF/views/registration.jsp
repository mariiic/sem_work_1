<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<html>
<head>
    <title>Title</title>
    <t:styles/>
</head>
<body style="display: flex; align-items: center; justify-content: center">
    <div class="registration">
        <p style="margin-bottom: 80px; font-size: 40px">Выберите профиль</p>
        <div class="clickButtonsContainer">
            <a href="/registration/user" class="registrationChoice">Я заказчик</a>
            <a href="/registration/provider" class="registrationChoice">Я исполнитель</a>
        </div>
        <p class="shadowText">Исполнитель может как предоставлять услуги, так и заказывать услуги у других исполнителей</p>
    </div>
</body>
</html>
