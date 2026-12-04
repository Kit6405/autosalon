<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Заявки"/></jsp:include>

<div class="section-head"><h1>Заявки клієнтів</h1></div>

<form class="panel filter" method="get" action="${ctx}/manager/requests">
  <div>
    <label for="status">Статус</label>
    <select id="status" name="status">
      <option value="">Усі</option>
      <c:forEach var="s" items="${statuses}">
        <option value="${s}" ${status == s ? 'selected' : ''}>${s.label}</option>
      </c:forEach>
    </select>
  </div>
  <div>
    <label for="type">Тип</label>
    <select id="type" name="type">
      <option value="">Усі</option>
      <c:forEach var="x" items="${types}">
        <option value="${x}" ${type == x ? 'selected' : ''}>${x.label}</option>
      </c:forEach>
    </select>
  </div>
  <div class="btn-row">
    <button class="btn btn-primary" type="submit">Фільтрувати</button>
    <a class="btn btn-outline" href="${ctx}/manager/requests">Скинути</a>
  </div>
</form>

<c:choose>
  <c:when test="${empty requests}"><div class="panel empty">Заявок за цим фільтром немає.</div></c:when>
  <c:otherwise>
    <div class="table-wrap">
      <table>
        <thead>
          <tr><th>№</th><th>Клієнт</th><th>Автомобіль</th><th>Тип</th><th>Бажаний час</th><th>Статус</th><th>Менеджер</th><th></th></tr>
        </thead>
        <tbody>
          <c:forEach var="r" items="${requests}">
            <tr>
              <td>${r.id}</td>
              <td><c:out value="${r.client.fullName}"/><br><span class="hint"><c:out value="${r.client.phone}"/></span></td>
              <td><c:out value="${r.car.title}"/></td>
              <td>${r.type.label}</td>
              <td>
                <c:choose>
                  <c:when test="${not empty r.preferredAt}"><fmt:formatDate value="${r.preferredAt}" pattern="dd.MM.yyyy HH:mm"/></c:when>
                  <c:otherwise>—</c:otherwise>
                </c:choose>
              </td>
              <td><span class="badge st-${r.status}">${r.status.label}</span></td>
              <td><c:out value="${empty r.manager ? '—' : r.manager.fullName}"/></td>
              <td class="actions"><a class="btn btn-outline btn-small" href="${ctx}/manager/request?id=${r.id}">Відкрити</a></td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
