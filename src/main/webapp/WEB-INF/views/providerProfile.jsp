<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<jsp:useBean id="reviewsOnClient" scope="request" type="java.util.List"/>
<jsp:useBean id="requestBookingsAsClient" scope="request" type="java.util.List"/>
<jsp:useBean id="rejectedBookingsAsClient" scope="request" type="java.util.List"/>
<jsp:useBean id="workingBookingsAsClient" scope="request" type="java.util.List"/>
<jsp:useBean id="completedBookingsAsClient" scope="request" type="java.util.List"/>

<jsp:useBean id="reviewsOnProvider" scope="request" type="java.util.List"/>
<jsp:useBean id="requestBookingsAsProvider" scope="request" type="java.util.List"/>
<jsp:useBean id="workingBookingsAsProvider" scope="request" type="java.util.List"/>
<jsp:useBean id="completedBookingsAsProvider" scope="request" type="java.util.List"/>

<jsp:useBean id="provider" scope="request" type="org.example.models.users.Provider"/>
<html>
<head>
    <title>Title</title>
    <t:styles/>
    <t:scripts/>
</head>
<body class="authorizationBody">
<div class="profileInfo">
    <p>${user.login}</p>
    <div class="phoneTelegram">
        <p>Номер телефона: ${user.phoneNumber}</p>
        <p>Телеграм: ${user.telegram}</p>
    </div>

</div>
<div class="sectionTitle">Профиль Заказчика</div>
<div class="reviewContainer">
    <h2>Отзывы от исполнителей</h2>
    <c:if test="${empty reviewsOnClient}">
        <p>Ещё нет отзывов</p>
    </c:if>
    <c:if test="${not empty reviewsOnClient}">
        <c:forEach var="review" items="${reviewsOnClient}">
            <t:review review="${review}"/>
        </c:forEach>
    </c:if>
</div>

<div class="text">Профиль Заказчика</div>

<t:clientBookingList bookings="${requestBookingsAsClient}" title="Отправленные заявки" emptyMessage="Нет отпрваленных заявок" showDeleteButton="true" showContactInfo="false" showDetailsLink="false"/>

<t:clientBookingList bookings="${rejectedBookingsAsClient}" title="Отклоненные заявки" emptyMessage="Нет отклоненных заявок" showDeleteButton="true" showContactInfo="false" showDetailsLink="false"/>

<t:clientBookingList bookings="${workingBookingsAsClient}" title="Заявки в работе" emptyMessage="Нет заявок в работе" showDeleteButton="false" showContactInfo="true" showDetailsLink="false"/>

<t:clientBookingList bookings="${completedBookingsAsClient}" title="Завершённые услуги" emptyMessage="Нет завершённых услуг" showDeleteButton="false" showContactInfo="false" showDetailsLink="true"/>

<div class="sectionTitle">Профиль Исполнителя</div>
<div class="reviewContainer">
    <h2>Отзывы от заказчиков</h2>
    <c:if test="${empty reviewsOnProvider}">
        <p>Ещё нет отзывов</p>
    </c:if>
    <c:if test="${not empty reviewsOnProvider}">
        <c:forEach var="review" items="${reviewsOnProvider}">
            <t:review review="${review}"/>
        </c:forEach>
    </c:if>
</div>
<t:providerBookingList bookings="${requestBookingsAsProvider}" title="Новые заявки на услуги" emptyMessage="Нет отпрваленных заявок" showStatusButtons="true" showContactInfo="false" showReviewButton="false"></t:providerBookingList>
<t:providerBookingList bookings="${workingBookingsAsProvider}" title="Заявки в работе" emptyMessage="Нет заявок в работе" showStatusButtons="false" showContactInfo="true" showReviewButton="false"></t:providerBookingList>
<t:providerBookingList bookings="${completedBookingsAsProvider}" title="завершенные заявки" emptyMessage="Нет завершённых услуг" showStatusButtons="false" showContactInfo="false" showReviewButton="true"></t:providerBookingList>

<!-- Модальные окна для отзывов на заказчиков -->
<c:forEach var="booking" items="${completedBookingsAsProvider}">
    <div id="clientReviewModal-${booking.id}" class="modal booking-details-modal">
        <div class="modal-content">
            <span class="close" onclick="closeClientReviewModal(${booking.id})">&times;</span>

            <h2>Отзыв на заказчика #${booking.id}</h2>

            <div class="booking-details-section">
                <h3>Информация о заявке</h3>
                <t:bookingWithClient booking="${booking}"/>

                <div class="booking-date-info">
                    <p><strong>Дата создания:</strong> ${booking.createdAt}</p>
                    <c:if test="${not empty booking.completedAt}">
                        <p><strong>Дата завершения:</strong> ${booking.completedAt}</p>
                    </c:if>
                </div>
            </div>

            <div class="booking-details-section">
                <h3>Отзыв на заказчика</h3>
                <c:choose>
                    <c:when test="${not empty booking.reviewId}">
                        <p>✅ Вы уже оставили отзыв на этого заказчика</p>
                    </c:when>
                    <c:otherwise>
                        <form action="${pageContext.request.contextPath}/createReview" method="POST"
                              onsubmit="closeClientReviewModal(${booking.id})">
                            <input type="hidden" name="bookingId" value="${booking.id}">
                            <input type="hidden" name="targetUserId" value="${booking.clientId}">
                            <input type="hidden" name="reviewAuthorType" value="PROVIDER">

                            <div class="form-group">
                                <label for="reviewText-client-${booking.id}">Ваш отзыв о заказчике:</label>
                                <textarea name="reviewText" id="reviewText-client-${booking.id}"
                                          rows="5" placeholder="Напишите ваш отзыв о заказчике..." required></textarea>
                            </div>

                            <div class="modal-buttons">
                                <button type="submit" class="clickButton">Оставить отзыв</button>
                                <button type="button" class="clickButton"
                                        onclick="closeClientReviewModal(${booking.id})">Отмена</button>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>

            <c:if test="${showContactInfo}">
                <div class="booking-details-section">
                    <h3>Контактная информация заказчика</h3>
                    <div class="contact-info">
                        <p><strong>Логин:</strong> ${booking.clientLogin}</p>
                        <p><strong>Телефон:</strong> ${booking.clientPhoneNumber}</p>
                        <p><strong>Телеграм:</strong> ${booking.clientTelegram}</p>
                    </div>
                </div>
            </c:if>

            <div class="modal-buttons">
                <button type="button" class="clickButton"
                        onclick="closeClientReviewModal(${booking.id})">Закрыть</button>
            </div>
        </div>
    </div>
</c:forEach>
</body>
</html>
