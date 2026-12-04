<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ attribute name="car" required="true" type="ua.ntu.autosalon.model.Car" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<article class="card">
  <a href="${ctx}/car?id=${car.id}"><t:car-image car="${car}"/></a>
  <div class="card-body">
    <h3 class="car-title"><a href="${ctx}/car?id=${car.id}"><c:out value="${car.title}"/></a></h3>
    <div class="car-meta">
      ${car.productionYear} · <c:out value="${car.trim.fuelType.label}"/> ·
      <c:out value="${car.trim.transmission.label}"/> · <c:out value="${car.trim.model.bodyType.label}"/>
    </div>
    <div class="car-meta">
      <c:choose>
        <c:when test="${car.mileage == 0}">Новий</c:when>
        <c:otherwise>Пробіг: ${car.mileage} км</c:otherwise>
      </c:choose>
      · <c:out value="${car.color}"/>
    </div>
    <div class="price"><t:price value="${car.price}"/></div>
    <a class="btn btn-outline btn-small" href="${ctx}/car?id=${car.id}">Детальніше</a>
  </div>
</article>
