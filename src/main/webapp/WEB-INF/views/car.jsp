<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Автомобіль"/></jsp:include>

<p><a href="${ctx}/cars">&larr; До каталогу</a></p>
<div class="detail">
  <div>
    <div class="panel"><t:car-image car="${car}"/></div>
    <c:if test="${not empty car.description}">
      <div class="panel">
        <h3>Опис</h3>
        <p><c:out value="${car.description}"/></p>
      </div>
    </c:if>
    <c:if test="${not empty car.trim.equipment}">
      <div class="panel">
        <h3>Комплектація</h3>
        <p><c:out value="${car.trim.equipment}"/></p>
      </div>
    </c:if>
  </div>

  <div>
    <div class="panel">
      <h1><c:out value="${car.title}"/></h1>
      <p><span class="badge car-${car.status}">${car.status.label}</span></p>
      <div class="price"><t:price value="${car.price}"/></div>

      <dl class="specs">
        <dt>Рік випуску</dt><dd>${car.productionYear}</dd>
        <dt>Пробіг</dt><dd>${car.mileage} км</dd>
        <dt>Колір</dt><dd><c:out value="${car.color}"/></dd>
        <dt>Кузов</dt><dd>${car.trim.model.bodyType.label}</dd>
        <dt>Двигун</dt>
        <dd>
          <c:if test="${not empty car.trim.engineVolume}">${car.trim.engineVolume} л, </c:if>${car.trim.powerHp} к.с.
        </dd>
        <dt>Пальне</dt><dd>${car.trim.fuelType.label}</dd>
        <dt>Коробка передач</dt><dd>${car.trim.transmission.label}</dd>
        <dt>Привід</dt><dd>${car.trim.driveType.label}</dd>
        <dt>VIN</dt><dd><c:out value="${car.vin}"/></dd>
      </dl>

      <c:if test="${car.status == 'AVAILABLE'}">
        <div class="btn-row form-actions">
          <c:choose>
            <c:when test="${empty sessionScope.user}">
              <a class="btn btn-primary" href="${ctx}/login?next=%2Fcar%3Fid%3D${car.id}">Увійти, щоб залишити заявку</a>
            </c:when>
            <c:when test="${sessionScope.user.role == 'CLIENT'}">
              <a class="btn btn-primary" href="${ctx}/client/request?carId=${car.id}&amp;type=TEST_DRIVE">Записатися на тест-драйв</a>
              <a class="btn btn-outline" href="${ctx}/client/request?carId=${car.id}&amp;type=PURCHASE">Заявка на купівлю</a>
            </c:when>
            <c:otherwise>
              <a class="btn btn-outline" href="${ctx}/manager/car-form?id=${car.id}">Редагувати (персонал)</a>
            </c:otherwise>
          </c:choose>
        </div>
      </c:if>
    </div>
  </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
