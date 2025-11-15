async function deleteResource(contextPath, resourceType, id) {
    if (!confirm('Вы уверены, что хотите удалить эту заявку?')) {
        return;
    }

    try {
        let requestParams = {
            method: 'DELETE',
            headers: {
                'Accept': 'application/json'
            }
        }

        const response = await fetch(contextPath + '/' + resourceType + '?id=' + id, requestParams);

        if (response.ok) {
            const result = await response.json();
            location.reload();
        } else {
            const error = await response.json();
            alert(error.message || 'Ошибка при удалении');
        }
    } catch (error) {
        console.error('Ошибка сети:', error);
        alert('Ошибка сети при удалении');
    }
}

async function updateBooking(contextPath, bookingId, status) {
    try {
        const response = await fetch(contextPath + '/booking', {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                bookingId: bookingId,
                status: status
            })
        });

        if (response.ok) {
            location.reload();
        } else {
            alert('Ошибка при обновлении заявки');
        }
    } catch (error) {
        alert('Ошибка сети');
    }
}

function openBookingModal(providerId) {
    document.getElementById('bookingModal-' + providerId).style.display = 'block';
}

function closeBookingModal(providerId) {
    document.getElementById('bookingModal-' + providerId).style.display = 'none';
}

// Закрытие модального окна при клике вне его
window.onclick = function(event) {
    document.querySelectorAll('.modal').forEach(modal => {
        if (event.target === modal) {
            modal.style.display = 'none';
        }
    });
}

// Валидация формы
document.addEventListener('DOMContentLoaded', function() {
    document.querySelectorAll('form[id^="bookingForm-"]').forEach(form => {
        form.addEventListener('submit', function(e) {
            const title = this.querySelector('input[name="title"]');
            const description = this.querySelector('textarea[name="description"]');

            if (!title.value.trim() || !description.value.trim()) {
                e.preventDefault();
                alert('Пожалуйста, заполните все обязательные поля');
                return false;
            }
        });
    });
});

// script.js - добавьте эти функции

// Функции для модального окна заявки
function openBookingDetailsModal(bookingId) {
    document.getElementById('bookingDetailsModal-' + bookingId).style.display = 'block';
}

function closeBookingDetailsModal(bookingId) {
    document.getElementById('bookingDetailsModal-' + bookingId).style.display = 'none';
}

// Функция для загрузки данных заявки через AJAX (если нужно)
async function loadBookingDetails(bookingId) {
    try {
        const response = await fetch('${pageContext.request.contextPath}/booking?id=' + bookingId);
        if (response.ok) {
            // Здесь можно обновить содержимое модального окна
            // если нужно загружать данные динамически
        }
    } catch (error) {
        console.error('Ошибка загрузки данных заявки:', error);
    }
}

// Добавьте эти функции в ваш script.js

// Функции для модального окна отзыва на заказчика
function openClientReviewModal(bookingId) {
    document.getElementById('clientReviewModal-' + bookingId).style.display = 'block';
}

function closeClientReviewModal(bookingId) {
    document.getElementById('clientReviewModal-' + bookingId).style.display = 'none';
}

// Обновленная функция для закрытия всех модальных окон при клике вне их
window.onclick = function(event) {
    document.querySelectorAll('.modal').forEach(modal => {
        if (event.target === modal) {
            modal.style.display = 'none';
        }
    });
}