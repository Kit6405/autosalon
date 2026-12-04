<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ attribute name="car" required="true" type="ua.ntu.autosalon.model.Car" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:choose>
  <c:when test="${empty car.imageUrl}">
    <img class="car-photo" src="${ctx}/img/car-placeholder.svg" alt="Фото відсутнє">
  </c:when>
  <c:when test="${fn:startsWith(car.imageUrl, '/')}">
    <img class="car-photo" src="<c:out value='${ctx}${car.imageUrl}'/>" alt="<c:out value='${car.title}'/>">
  </c:when>
  <c:otherwise>
    <img class="car-photo" src="<c:out value='${car.imageUrl}'/>" alt="<c:out value='${car.title}'/>" loading="lazy">
  </c:otherwise>
</c:choose>
