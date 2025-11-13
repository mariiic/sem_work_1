<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:useBean id="reviewsOnClient" scope="request" type="java.util.List"/>
<jsp:useBean id="requestBookingsAsClient" scope="request" type="java.util.List"/>
<jsp:useBean id="rejectedBookingsAsClient" scope="request" type="java.util.List"/>
<jsp:useBean id="workingBookingsAsClient" scope="request" type="java.util.List"/>
<jsp:useBean id="completedBookingsAsClient" scope="request" type="java.util.List"/>
<html>
<head>
    <title>Title</title>
</head>
<body>
<div>
    <p>${user.login}</p>
    <p>Номер телефона:</p>
    <p>${user.phoneNumber}</p>
    <p>Телеграм:</p>
    <p>${user.telegram}</p>
</div>
<div>
    <div>
        <p>Отзывы от исполнителей</p>
        <c:if test="${empty reviewsOnClient}">
            <h1>Ещё нет отзывов</h1>
        </c:if>
        <c:if test="${not empty reviewsOnClient}">
            <c:forEach var="review" items="${reviewsOnClient}">
                <t:review review="${review}"/>
            </c:forEach>
        </c:if>
    </div>

   <%-- <div>
        <p>Отправленные заявки</p>
        <c:if test="${empty requestBookingsAsClient}">
            <h1>Нет отпраленных заявок</h1>
        </c:if>
        <c:if test="${not empty requestBookingsAsClient}">
            <c:forEach var="booking" items="${requestBookingsAsClient}">
                <t:bookingWithProvider booking="${booking}"/>
                <button onclick="deleteBooking('${pageContext.request.contextPath}', ${booking.id})" >
                    Удалить
                </button>
            </c:forEach>
        </c:if>
    </div>--%>

    <t:bookingList bookings="${requestBookingsAsClient}" title="Отправленные заявки" emptyMessage="Нет отпраленных заявок" showDeleteButton="true" showContactInfo="false" showDetailsLink="false"/>

    <%--<div>
        <p>Отклоненные заявки</p>
        <c:if test="${empty rejectedBookingsAsClient}">
            <h1>Нет отклоненных заявок</h1>
        </c:if>
        <c:if test="${not empty rejectedBookingsAsClient}">
            <c:forEach var="booking" items="${rejectedBookingsAsClient}">
                <t:bookingWithProvider booking="${booking}"/>
                <button onclick="deleteBooking('${pageContext.request.contextPath}', ${booking.id})" >
                    Удалить
                </button>
            </c:forEach>
        </c:if>
    </div>--%>

    <t:bookingList bookings="${rejectedBookingsAsClient}" title="Отклоненные заявки" emptyMessage="Нет отклоненных заявок" showDeleteButton="true" showContactInfo="false" showDetailsLink="false"/>

    <%--<div>
        <p>Заявки в работе</p>
        <c:if test="${empty workingBookingsAsClient}">
            <h1>Нет заявок в работе</h1>
        </c:if>
        <c:if test="${not empty workingBookingsAsClient}">
            <c:forEach var="booking" items="${workingBookingsAsClient}">
                <t:bookingWithProvider booking="${booking}"/>
                <div>
                    <p>Контактная информация</p>
                    <p>Телефон: ${booking.providerPhoneNumber}</p>
                    <p>Телеграм: ${booking.providerTelegram}</p>
                </div>
            </c:forEach>
        </c:if>
    </div>--%>

    <t:bookingList bookings="${workingBookingsAsClient}" title="Заявки в работе" emptyMessage="Нет заявок в работе" showDeleteButton="false" showContactInfo="true" showDetailsLink="false"/>

    <%--<div>
        <p>Завершёенные услуги</p>
        <c:if test="${empty completedBookingsAsClient}">
            <h1>Нет завершённых услуг</h1>
        </c:if>
        <c:if test="${not empty completedBookingsAsClient}">
            <c:forEach var="booking" items="${completedBookingsAsClient}">
                <t:bookingWithProvider booking="${booking}"/>
                <p>Дата завершения: ${booking.completedAt}</p>
                <div>
                    <a href="${pageContext.request.contextPath}/booking?id=${booking.id}">Подробно</a>
                </div>
            </c:forEach>
        </c:if>
    </div>--%>

    <t:bookingList bookings="${completedBookingsAsClient}" title="Завершёенные услуги" emptyMessage="Нет завершённых услуг" showDeleteButton="false" showContactInfo="false" showDetailsLink="true"/>

</div>
</body>
</html>
