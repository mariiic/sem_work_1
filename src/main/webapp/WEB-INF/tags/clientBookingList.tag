<%@ tag description="Display list of bookings" pageEncoding="UTF-8" %>
<%@ attribute name="bookings" required="true" type="java.util.List" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<%@ attribute name="emptyMessage" required="true" type="java.lang.String" %>
<%@ attribute name="showDeleteButton" required="true" type="java.lang.Boolean" %>
<%@ attribute name="showContactInfo" required="true" type="java.lang.Boolean" %>
<%@ attribute name="showDetailsLink" required="true" type="java.lang.Boolean" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>

<div class="bookingListTag">
    <h2>${title}</h2>
    <c:if test="${empty bookings}">
        <p>${emptyMessage}</p>
    </c:if>
    <c:if test="${not empty bookings}">
        <c:forEach var="booking" items="${bookings}">

            <div class="bookingContainer">
                <t:bookingWithProvider booking="${booking}"/>

                <div class="bookingDateContainer">
                    <c:if test="${showDetailsLink}">
                        <p style="margin: 0">Дата завершения: ${booking.completedAt}</p>
                    </c:if>
                </div>

                <c:if test="${showDetailsLink}">
                    <div>
                        <button onclick="openBookingDetailsModal(${booking.id})" class="clickButton">
                            Подробно
                        </button>
                    </div>
                </c:if>

                    <%--TODO сделать логоку удаления заявки--%>
                <c:if test="${showDeleteButton}">
                    <button onclick="deleteResource('${pageContext.request.contextPath}', 'booking', ${booking.id})" class="clickButton">
                        Удалить
                    </button>
                </c:if>

                <c:if test="${showContactInfo}">
                    <p style="font-size: 20px">Контактная информация</p>
                    <div class="contactInfo">
                        <p>Телефон: ${booking.providerPhoneNumber}</p>
                        <p>Телеграм: ${booking.providerTelegram}</p>
                    </div>
                </c:if>

            </div>

        </c:forEach>
    </c:if>
</div>