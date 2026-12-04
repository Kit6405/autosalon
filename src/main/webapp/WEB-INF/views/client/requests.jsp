<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Мої заявки"/></jsp:include>

<div class="section-head">
  <h1>Мої заявки</h1>
  <a class="btn btn-outline" href="${ctx}/cars">Обрати автомобіль</a>
</div>

<c:choose>
  <c:when test="${empty requests}">
    <div class="panel empty">У вас ще немає заявок. Оберіть автомобіль у каталозі та запишіться на тест-драйв.</div>
  </c:when>
  <c:otherwise>
    <div class="table-wrap">
      <table>
        <thead>
          <tr><th>№</th><th>Автомобіль</th><th>Тип</th><th>Бажаний час</th><th>Статус</th><th>Коментар менеджера</th><th></th></tr>
        </thead>
        <tbody>
          <c:forEach var="r" items="${requests}">
            <tr>
              <td>${r.id}</td>
              <td><a href="${ctx}/car?id=${r.car.id}"><c:out value="${r.car.title}"/></a></td>
              <td>${r.type.label}</td>
              <td>
                <c:choose>
                  <c:when test="${not empty r.preferredAt}"><fmt:formatDate value="${r.preferredAt}" pattern="dd.MM.yyyy HH:mm"/></c:when>
                  <c:otherwise>—</c:otherwise>
                </c:choose>
              </td>
              <td><span class="badge st-${r.status}">${r.status.label}</span></td>
              <td><c:out value="${r.managerComment}"/></td>
              <td class="actions">
                <c:if test="${not r.status.closed}">
                  <form class="inline" method="post" action="${ctx}/client/request-cancel">
                    <t:csrf/>
                    <input type="hidden" name="id" value="${r.id}">
                    <button class="btn btn-danger btn-small" type="submit">Скасувати</button>
                  </form>
                </c:if>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
