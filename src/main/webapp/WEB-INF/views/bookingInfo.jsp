<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<html>
<head>
    <title>Title</title>
</head>
<body>
    <t:bookingWithProvider booking="${booking}"/>
    <div>
        <h3>Оценка исполнителя</h3>
        <c:choose>
            <c:when test="${empty booking.rating}">
                <!-- Нет оценки - форма для создания -->
                <form action="${pageContext.request.contextPath}/createRating" method="POST">
                    <input type="hidden" name="bookingId" value="${booking.id}">
                    <input type="hidden" name="providerId" value="${booking.providerId}">

                    <p>Выберите оценку:</p>
                    <select name="rating">
                        <option value="1">1 ⭐</option>
                        <option value="2">2 ⭐⭐</option>
                        <option value="3">3 ⭐⭐⭐</option>
                        <option value="4">4 ⭐⭐⭐⭐</option>
                        <option value="5">5 ⭐⭐⭐⭐⭐</option>
                    </select>
                    <br><br>
                    <button type="submit">Поставить оценку</button>
                </form>
            </c:when>
            <c:otherwise>
                <!-- Есть оценка - показываем её -->
                <p>Ваша оценка:
                    <c:forEach begin="1" end="${booking.rating}">⭐</c:forEach>
                    (${booking.rating}/5)
                </p>
            </c:otherwise>
        </c:choose>
    </div>

    <div>
        <h3>Отзыв об исполнителе</h3>
        <c:choose>
            <c:when test="${not empty booking.reviewId}">
                <p>✅ Вы уже оставили отзыв</p>
            </c:when>
            <c:otherwise>
                <form action="${pageContext.request.contextPath}/createReview" method="POST">
                    <input type="hidden" name="bookingId" value="${booking.id}">
                    <input type="hidden" name="targetUserId" value="${booking.providerId}">
                    <input type="hidden" name="reviewAuthorType" value="CLIENT">

                    <textarea name="reviewText" rows="5" cols="50" placeholder="Напишите ваш отзыв..."></textarea>
                    <br>
                    <button type="submit">Оставить отзыв</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</body>
</html>
