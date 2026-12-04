<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Звіт про продажі"/></jsp:include>

<div class="section-head"><h1>Звіт про продажі за період</h1></div>

<form class="panel filter" method="get" action="${ctx}/manager/report">
  <div>
    <label for="from">З</label>
    <input id="from" type="date" name="from" value="<c:out value='${from}'/>" required>
  </div>
  <div>
    <label for="to">По</label>
    <input id="to" type="date" name="to" value="<c:out value='${to}'/>" required>
  </div>
  <div class="btn-row">
    <button class="btn btn-primary" type="submit">Сформувати</button>
    <c:if test="${not empty report}">
      <a class="btn btn-outline" href="${ctx}/manager/report?from=${from}&amp;to=${to}&amp;format=csv">Завантажити CSV</a>
    </c:if>
  </div>
  <c:if test="${not empty errors.from}"><span class="field-error"><c:out value="${errors.from}"/></span></c:if>
  <c:if test="${not empty errors.to}"><span class="field-error"><c:out value="${errors.to}"/></span></c:if>
</form>

<c:if test="${not empty report}">
  <div class="stats">
    <div class="stat"><div class="value">${report.dealCount}</div><div class="label">Угод за період</div></div>
    <div class="stat"><div class="value"><t:price value="${report.totalAmount}"/></div><div class="label">Загальна сума</div></div>
    <div class="stat"><div class="value"><t:price value="${report.averageAmount}"/></div><div class="label">Середній чек</div></div>
  </div>

  <c:choose>
    <c:when test="${report.dealCount == 0}">
      <div class="panel empty">За вибраний період угод немає.</div>
    </c:when>
    <c:otherwise>
      <div class="grid two">
        <div>
          <h2>За марками</h2>
          <div class="table-wrap compact">
            <table>
              <thead><tr><th>Марка</th><th class="num">Угод</th><th class="num">Сума</th></tr></thead>
              <tbody>
                <c:forEach var="row" items="${report.byBrand}">
                  <tr><td><c:out value="${row.label}"/></td><td class="num">${row.count}</td><td class="num"><t:price value="${row.total}"/></td></tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </div>
        <div>
          <h2>За менеджерами</h2>
          <div class="table-wrap compact">
            <table>
              <thead><tr><th>Менеджер</th><th class="num">Угод</th><th class="num">Сума</th></tr></thead>
              <tbody>
                <c:forEach var="row" items="${report.byManager}">
                  <tr><td><c:out value="${row.label}"/></td><td class="num">${row.count}</td><td class="num"><t:price value="${row.total}"/></td></tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <h2 class="section-head">Угоди</h2>
      <div class="table-wrap">
        <table>
          <thead><tr><th>№</th><th>Дата</th><th>Автомобіль</th><th>Клієнт</th><th>Оплата</th><th class="num">Сума</th></tr></thead>
          <tbody>
            <c:forEach var="d" items="${report.deals}">
              <tr>
                <td>${d.id}</td>
                <td><fmt:formatDate value="${d.dealDate}" pattern="dd.MM.yyyy"/></td>
                <td><c:out value="${d.request.car.title}"/></td>
                <td><c:out value="${d.request.client.fullName}"/></td>
                <td>${d.paymentMethod.label}</td>
                <td class="num"><t:price value="${d.finalPrice}"/></td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:otherwise>
  </c:choose>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
