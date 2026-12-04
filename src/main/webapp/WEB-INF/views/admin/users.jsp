<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Користувачі"/></jsp:include>

<div class="section-head">
  <h1>Користувачі</h1>
  <a class="btn btn-primary" href="${ctx}/admin/user-form">Додати користувача</a>
</div>

<div class="table-wrap">
  <table>
    <thead><tr><th>№</th><th>Ім'я</th><th>E-mail</th><th>Телефон</th><th>Роль</th><th>Стан</th><th>Створено</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="x" items="${users}">
        <tr>
          <td>${x.id}</td>
          <td><c:out value="${x.fullName}"/></td>
          <td><c:out value="${x.email}"/></td>
          <td><c:out value="${x.phone}"/></td>
          <td>${x.role.label}</td>
          <td><span class="badge ${x.enabled ? 'st-APPROVED' : 'st-REJECTED'}">${x.enabled ? 'Активний' : 'Заблокований'}</span></td>
          <td><fmt:formatDate value="${x.createdAt}" pattern="dd.MM.yyyy"/></td>
          <td class="actions">
            <a class="btn btn-outline btn-small" href="${ctx}/admin/user-form?id=${x.id}">Редагувати</a>
            <c:if test="${x.id != sessionScope.user.id}">
              <form class="inline" method="post" action="${ctx}/admin/user-toggle">
                <t:csrf/>
                <input type="hidden" name="id" value="${x.id}">
                <input type="hidden" name="enabled" value="${x.enabled ? 'false' : 'true'}">
                <button class="btn btn-small ${x.enabled ? 'btn-danger' : ''}" type="submit">${x.enabled ? 'Заблокувати' : 'Розблокувати'}</button>
              </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
