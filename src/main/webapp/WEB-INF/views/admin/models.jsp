<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Моделі"/></jsp:include>

<div class="section-head"><h1>Довідник моделей</h1></div>

<div class="panel">
  <h2>${empty editId ? 'Нова модель' : 'Редагування моделі'}</h2>
  <form method="post" action="${ctx}/admin/models">
    <t:csrf/>
    <c:if test="${not empty editId}"><input type="hidden" name="id" value="${editId}"></c:if>
    <div class="filter">
      <div>
        <label for="brandId">Марка</label>
        <select id="brandId" name="brandId" required>
          <option value="">— оберіть —</option>
          <c:forEach var="b" items="${brands}">
            <option value="${b.id}" ${form.brandId eq b.id.toString() ? 'selected' : ''}><c:out value="${b.name}"/></option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.brandId}"><span class="field-error"><c:out value="${errors.brandId}"/></span></c:if>
      </div>
      <div>
        <label for="name">Назва моделі</label>
        <input id="name" type="text" name="name" value="<c:out value='${form.name}'/>" maxlength="50" required>
        <c:if test="${not empty errors.name}"><span class="field-error"><c:out value="${errors.name}"/></span></c:if>
      </div>
      <div>
        <label for="bodyType">Тип кузова</label>
        <select id="bodyType" name="bodyType">
          <c:forEach var="x" items="${bodyTypes}">
            <option value="${x}" ${form.bodyType eq x.name() ? 'selected' : ''}>${x.label}</option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.bodyType}"><span class="field-error"><c:out value="${errors.bodyType}"/></span></c:if>
      </div>
      <div class="btn-row">
        <button class="btn btn-primary" type="submit" name="action" value="save">Зберегти</button>
        <c:if test="${not empty editId}"><a class="btn btn-outline" href="${ctx}/admin/models">Скасувати</a></c:if>
      </div>
    </div>
  </form>
</div>

<div class="table-wrap">
  <table>
    <thead><tr><th>№</th><th>Марка</th><th>Модель</th><th>Кузов</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="m" items="${models}">
        <tr>
          <td>${m.id}</td>
          <td><c:out value="${m.brand.name}"/></td>
          <td><c:out value="${m.name}"/></td>
          <td>${m.bodyType.label}</td>
          <td class="actions">
            <a class="btn btn-outline btn-small" href="${ctx}/admin/models?id=${m.id}">Редагувати</a>
            <form class="inline" method="post" action="${ctx}/admin/models">
              <t:csrf/>
              <input type="hidden" name="id" value="${m.id}">
              <button class="btn btn-danger btn-small" type="submit" name="action" value="delete">Видалити</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
