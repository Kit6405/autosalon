<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Марки"/></jsp:include>

<div class="section-head"><h1>Довідник марок</h1></div>

<div class="panel">
  <h2>${empty editId ? 'Нова марка' : 'Редагування марки'}</h2>
  <form method="post" action="${ctx}/admin/brands">
    <t:csrf/>
    <c:if test="${not empty editId}"><input type="hidden" name="id" value="${editId}"></c:if>
    <div class="filter">
      <div>
        <label for="name">Назва</label>
        <input id="name" type="text" name="name" value="<c:out value='${form.name}'/>" maxlength="50" required>
        <c:if test="${not empty errors.name}"><span class="field-error"><c:out value="${errors.name}"/></span></c:if>
      </div>
      <div>
        <label for="country">Країна</label>
        <input id="country" type="text" name="country" value="<c:out value='${form.country}'/>" maxlength="50" required>
        <c:if test="${not empty errors.country}"><span class="field-error"><c:out value="${errors.country}"/></span></c:if>
      </div>
      <div class="btn-row">
        <button class="btn btn-primary" type="submit" name="action" value="save">Зберегти</button>
        <c:if test="${not empty editId}"><a class="btn btn-outline" href="${ctx}/admin/brands">Скасувати</a></c:if>
      </div>
    </div>
  </form>
</div>

<div class="table-wrap">
  <table>
    <thead><tr><th>№</th><th>Назва</th><th>Країна</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="b" items="${brands}">
        <tr>
          <td>${b.id}</td>
          <td><c:out value="${b.name}"/></td>
          <td><c:out value="${b.country}"/></td>
          <td class="actions">
            <a class="btn btn-outline btn-small" href="${ctx}/admin/brands?id=${b.id}">Редагувати</a>
            <form class="inline" method="post" action="${ctx}/admin/brands">
              <t:csrf/>
              <input type="hidden" name="id" value="${b.id}">
              <button class="btn btn-danger btn-small" type="submit" name="action" value="delete">Видалити</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
