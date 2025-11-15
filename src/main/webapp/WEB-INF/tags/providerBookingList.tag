<%@ tag description="Display list of bookings" pageEncoding="UTF-8" %>
<%@ attribute name="bookings" required="true" type="java.util.List" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<%@ attribute name="emptyMessage" required="true" type="java.lang.String" %>
<%@ attribute name="showStatusButtons" required="true" type="java.lang.Boolean" %>
<%@ attribute name="showContactInfo" required="true" type="java.lang.Boolean" %>
<%@ attribute name="showReviewButton" required="true" type="java.lang.Boolean" %>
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
                <t:bookingWithClient booking="${booking}"/>
                <div class="bookingDateContainer">
                    <c:if test="${showReviewButton}">
                        <p style="margin: 0">Дата завершения: ${booking.completedAt}</p>
                    </c:if>
                </div>

                <c:if test="${showReviewButton}">
                    <c:choose>
                        <c:when test="${booking.rating == null }">
                            <p>Клиент пока не поставил оценку</p>
                        </c:when>
                        <c:otherwise>
                            <p>Оценка от клиента: ${booking.rating}</p>
                        </c:otherwise>
                    </c:choose>
                    <%--TODO сделать редирект на создание отзыва - модальное окно--%>
                    <button type="button" class="clickButton" onclick="openClientReviewModal(${booking.id})">
                        Подробно
                    </button>
                </c:if>

                <c:if test="${showStatusButtons}">
                    <div class="clickButtonsContainer">
                        <button class="clickButton" onclick="updateBooking('${pageContext.request.contextPath}', ${booking.id}, 'WORKING')">
                            Принять
                        </button>
                        <button class="clickButton"  onclick="updateBooking('${pageContext.request.contextPath}', ${booking.id}, 'REJECTED')">
                            Отклонить
                        </button>
                    </div>
                </c:if>

                <c:if test="${showContactInfo}">
                    <p style="font-size: 20px">Контактная информация</p>
                    <div class="contactInfo">
                        <p>Телефон: ${booking.clientPhoneNumber}</p>
                        <p>Телеграм: ${booking.clientTelegram}</p>
                    </div>
                    <button class="clickButton" onclick="updateBooking('${pageContext.request.contextPath}', ${booking.id}, 'COMPLETED')">
                        Завершить
                    </button>
                </c:if>

            </div>

        </c:forEach>
    </c:if>
</div>