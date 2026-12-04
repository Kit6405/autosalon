<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Комплектації"/></jsp:include>

<div class="section-head"><h1>Довідник комплектацій</h1></div>

<div class="panel">
  <h2>${empty editId ? 'Нова комплектація' : 'Редагування комплектації'}</h2>
  <form method="post" action="${ctx}/admin/trims">
    <t:csrf/>
    <c:if test="${not empty editId}"><input type="hidden" name="id" value="${editId}"></c:if>
    <div class="form-grid">
      <div>
        <label for="modelId">Модель</label>
        <select id="modelId" name="modelId" required>
          <option value="">— оберіть —</option>
          <c:forEach var="m" items="${models}">
            <option value="${m.id}" ${form.modelId eq m.id.toString() ? 'selected' : ''}><c:out value="${m.fullName}"/></option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.modelId}"><span class="field-error"><c:out value="${errors.modelId}"/></span></c:if>
      </div>
      <div>
        <label for="name">Назва комплектації</label>
        <input id="name" type="text" name="name" value="<c:out value='${form.name}'/>" maxlength="60" required>
        <c:if test="${not empty errors.name}"><span class="field-error"><c:out value="${errors.name}"/></span></c:if>
      </div>
      <div>
        <label for="fuelType">Пальне</label>
        <select id="fuelType" name="fuelType">
          <c:forEach var="x" items="${fuelTypes}">
            <option value="${x}" ${form.fuelType eq x.name() ? 'selected' : ''}>${x.label}</option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.fuelType}"><span class="field-error"><c:out value="${errors.fuelType}"/></span></c:if>
      </div>
      <div>
        <label for="engineVolume">Об'єм двигуна, л</label>
        <input id="engineVolume" type="number" step="0.1" min="0.1" max="9.9" name="engineVolume" value="<c:out value='${form.engineVolume}'/>">
        <span class="hint">Для електромобіля залиште порожнім.</span>
        <c:if test="${not empty errors.engineVolume}"><span class="field-error"><c:out value="${errors.engineVolume}"/></span></c:if>
      </div>
      <div>
        <label for="powerHp">Потужність, к.с.</label>
        <input id="powerHp" type="number" min="1" max="1999" name="powerHp" value="<c:out value='${form.powerHp}'/>" required>
        <c:if test="${not empty errors.powerHp}"><span class="field-error"><c:out value="${errors.powerHp}"/></span></c:if>
      </div>
      <div>
        <label for="transmission">Коробка передач</label>
        <select id="transmission" name="transmission">
          <c:forEach var="x" items="${transmissions}">
            <option value="${x}" ${form.transmission eq x.name() ? 'selected' : ''}>${x.label}</option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.transmission}"><span class="field-error"><c:out value="${errors.transmission}"/></span></c:if>
      </div>
      <div>
        <label for="driveType">Привід</label>
        <select id="driveType" name="driveType">
          <c:forEach var="x" items="${driveTypes}">
            <option value="${x}" ${form.driveType eq x.name() ? 'selected' : ''}>${x.label}</option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.driveType}"><span class="field-error"><c:out value="${errors.driveType}"/></span></c:if>
      </div>
      <div class="full">
        <label for="equipment">Обладнання</label>
        <textarea id="equipment" name="equipment" maxlength="2000"><c:out value="${form.equipment}"/></textarea>
        <c:if test="${not empty errors.equipment}"><span class="field-error"><c:out value="${errors.equipment}"/></span></c:if>
      </div>
    </div>
    <div class="btn-row form-actions">
      <button class="btn btn-primary" type="submit" name="action" value="save">Зберегти</button>
      <c:if test="${not empty editId}"><a class="btn btn-outline" href="${ctx}/admin/trims">Скасувати</a></c:if>
    </div>
  </form>
</div>

<div class="table-wrap">
  <table>
    <thead><tr><th>№</th><th>Модель</th><th>Комплектація</th><th>Двигун</th><th>Коробка</th><th>Привід</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="x" items="${trims}">
        <tr>
          <td>${x.id}</td>
          <td><c:out value="${x.model.fullName}"/></td>
          <td><c:out value="${x.name}"/></td>
          <td>${x.fuelType.label}<c:if test="${not empty x.engineVolume}">, ${x.engineVolume} л</c:if>, ${x.powerHp} к.с.</td>
          <td>${x.transmission.label}</td>
          <td>${x.driveType.label}</td>
          <td class="actions">
            <a class="btn btn-outline btn-small" href="${ctx}/admin/trims?id=${x.id}">Редагувати</a>
            <form class="inline" method="post" action="${ctx}/admin/trims">
              <t:csrf/>
              <input type="hidden" name="id" value="${x.id}">
              <button class="btn btn-danger btn-small" type="submit" name="action" value="delete">Видалити</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
