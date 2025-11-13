<%@ tag description="Display list of bookings" pageEncoding="UTF-8" %>
<%@ attribute name="bookings" required="true" type="java.util.List" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<%@ attribute name="emptyMessage" required="true" type="java.lang.String" %>
<%@ attribute name="showDeleteButton" required="true" type="java.lang.Boolean" %>
<%@ attribute name="showContactInfo" required="true" type="java.lang.Boolean" %>
<%@ attribute name="showDetailsLink" required="true" type="java.lang.Boolean" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<div>
    <p>${title}</p>
    <c:if test="${empty bookings}">
        <h1>${emptyMessage}</h1>
    </c:if>
    <c:if test="${not empty bookings}">
        <c:forEach var="booking" items="${bookings}">
            <t:bookingWithProvider booking="${booking}"/>

            <%--TODO сделать логоку удаления заявки--%>
            <c:if test="${showDeleteButton}">
                <button onclick="deleteResource('${pageContext.request.contextPath}', 'booking', ${booking.id})">
                    Удалить
                </button>
            </c:if>

            <c:if test="${showContactInfo}">
                <div>
                    <p>Контактная информация</p>
                    <p>Телефон: ${booking.providerPhoneNumber}</p>
                    <p>Телеграм: ${booking.providerTelegram}</p>
                </div>
            </c:if>

            <c:if test="${showDetailsLink}">
                <p>Дата завершения: ${booking.completedAt}</p>
                <div>
                    <a href="${pageContext.request.contextPath}/booking?id=${booking.id}">Подробно</a>
                </div>
            </c:if>
        </c:forEach>
    </c:if>
</div>