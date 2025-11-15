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

    <t:clientBookingList bookings="${requestBookingsAsClient}" title="Отправленные заявки" emptyMessage="Нет отпрваленных заявок" showDeleteButton="true" showContactInfo="false" showDetailsLink="false"/>

    <t:clientBookingList bookings="${rejectedBookingsAsClient}" title="Отклоненные заявки" emptyMessage="Нет отклоненных заявок" showDeleteButton="true" showContactInfo="false" showDetailsLink="false"/>

    <t:clientBookingList bookings="${workingBookingsAsClient}" title="Заявки в работе" emptyMessage="Нет заявок в работе" showDeleteButton="false" showContactInfo="true" showDetailsLink="false"/>

    <t:clientBookingList bookings="${completedBookingsAsClient}" title="Завершённые услуги" emptyMessage="Нет завершённых услуг" showDeleteButton="false" showContactInfo="false" showDetailsLink="true"/>

<c:forEach var="booking" items="${completedBookingsAsClient}">
    <div id="bookingDetailsModal-${booking.id}" class="modal booking-details-modal">
        <div class="modal-content">
            <span class="close" onclick="closeBookingDetailsModal(${booking.id})">&times;</span>

            <h2>Детали заявки</h2>

            <div class="booking-details-section">
                <h3>Информация о заявке</h3>
                <t:bookingWithProvider booking="${booking}"/>

                <div class="booking-date-info">
                    <p><strong>Дата создания:</strong> ${booking.createdAt}</p>
                    <c:if test="${not empty booking.completedAt}">
                        <p><strong>Дата завершения:</strong> ${booking.completedAt}</p>
                    </c:if>
                </div>
            </div>

            <div class="booking-details-section">
                <h3>Оценка исполнителя</h3>
                <c:choose>
                    <c:when test="${empty booking.rating}">
                        <form action="${pageContext.request.contextPath}/createRating" method="POST"
                              onsubmit="closeBookingDetailsModal(${booking.id})">
                            <input type="hidden" name="bookingId" value="${booking.id}">
                            <input type="hidden" name="providerId" value="${booking.providerId}">

                            <div class="form-group">
                                <label for="rating-${booking.id}">Выберите оценку:</label>
                                <select name="rating" id="rating-${booking.id}" required>
                                    <option value="">Выберите оценку</option>
                                    <option value="1">1 ⭐</option>
                                    <option value="2">2 ⭐⭐</option>
                                    <option value="3">3 ⭐⭐⭐</option>
                                    <option value="4">4 ⭐⭐⭐⭐</option>
                                    <option value="5">5 ⭐⭐⭐⭐⭐</option>
                                </select>
                            </div>

                            <div class="modal-buttons">
                                <button type="submit" class="clickButton">Поставить оценку</button>
                                <button type="button" class="clickButton"
                                        onclick="closeBookingDetailsModal(${booking.id})">Отмена</button>
                            </div>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <div class="rating-display">
                            <p>Ваша оценка:</p>
                            <div class="rating-stars">
                                <c:forEach begin="1" end="${booking.rating}">⭐</c:forEach>
                            </div>
                            <p>(${booking.rating}/5)</p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="booking-details-section">
                <h3>Отзыв об исполнителе</h3>
                <c:choose>
                    <c:when test="${not empty booking.reviewId}">
                        <p>✅ Вы уже оставили отзыв</p>
                    </c:when>
                    <c:otherwise>
                        <form action="${pageContext.request.contextPath}/createReview" method="POST"
                              onsubmit="closeBookingDetailsModal(${booking.id})">
                            <input type="hidden" name="bookingId" value="${booking.id}">
                            <input type="hidden" name="targetUserId" value="${booking.providerId}">
                            <input type="hidden" name="reviewAuthorType" value="CLIENT">

                            <div class="form-group">
                                <label for="reviewText-${booking.id}">Ваш отзыв:</label>
                                <textarea name="reviewText" id="reviewText-${booking.id}"
                                          rows="5" placeholder="Напишите ваш отзыв..." required></textarea>
                            </div>

                            <div class="modal-buttons">
                                <button type="submit" class="clickButton">Оставить отзыв</button>
                                <button type="button" class="clickButton"
                                        onclick="closeBookingDetailsModal(${booking.id})">Отмена</button>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>

            <c:if test="${showContactInfo}">
                <div class="booking-details-section">
                    <h3>Контактная информация</h3>
                    <div class="contact-info">
                        <p><strong>Телефон:</strong> ${booking.providerPhoneNumber}</p>
                        <p><strong>Телеграм:</strong> ${booking.providerTelegram}</p>
                    </div>
                </div>
            </c:if>

            <div class="modal-buttons">
                <button type="button" class="clickButton"
                        onclick="closeBookingDetailsModal(${booking.id})">Закрыть</button>
            </div>
        </div>
    </div>
</c:forEach>

</body>
</html>
