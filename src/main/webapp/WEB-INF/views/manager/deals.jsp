<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Угоди"/></jsp:include>

<div class="section-head"><h1>Облік угод</h1></div>

<form class="panel filter" method="get" action="${ctx}/manager/deals">
  <div>
    <label for="from">З</label>
    <input id="from" type="date" name="from" value="<c:out value='${from}'/>">
  </div>
  <div>
    <label for="to">По</label>
    <input id="to" type="date" name="to" value="<c:out value='${to}'/>">
  </div>
  <div class="btn-row">
    <button class="btn btn-primary" type="submit">Показати</button>
    <a class="btn btn-outline" href="${ctx}/manager/report?from=${from}&amp;to=${to}">Звіт за період</a>
  </div>
</form>

<c:choose>
  <c:when test="${empty deals}"><div class="panel empty">За вибраний період угод немає.</div></c:when>
  <c:otherwise>
    <div class="table-wrap">
      <table>
        <thead>
          <tr><th>№</th><th>Дата</th><th>Автомобіль</th><th>Клієнт</th><th>Менеджер</th><th>Оплата</th><th class="num">Сума</th></tr>
        </thead>
        <tbody>
          <c:forEach var="d" items="${deals}">
            <tr>
              <td>${d.id}</td>
              <td><fmt:formatDate value="${d.dealDate}" pattern="dd.MM.yyyy"/></td>
              <td><c:out value="${d.request.car.title}"/><br><span class="hint"><c:out value="${d.request.car.vin}"/></span></td>
              <td><c:out value="${d.request.client.fullName}"/></td>
              <td><c:out value="${d.request.manager.fullName}"/></td>
              <td>${d.paymentMethod.label}</td>
              <td class="num"><t:price value="${d.finalPrice}"/></td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
