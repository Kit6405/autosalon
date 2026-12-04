<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
  <jsp:param name="title" value="Автомобіль"/>
</jsp:include>

<p><a href="${ctx}/manager/cars">&larr; До списку автомобілів</a></p>
<div class="panel">
  <h1>${empty carId ? 'Новий автомобіль' : 'Редагування автомобіля'}</h1>
  <form method="post" action="${ctx}/manager/car-form">
    <t:csrf/>
    <c:if test="${not empty carId}"><input type="hidden" name="id" value="${carId}"></c:if>
    <div class="form-grid">
      <div class="full">
        <label for="trimId">Комплектація (марка · модель · комплектація)</label>
        <select id="trimId" name="trimId" required>
          <option value="">— оберіть —</option>
          <c:forEach var="tr" items="${trims}">
            <option value="${tr.id}" ${form.trimId eq tr.id.toString() ? 'selected' : ''}><c:out value="${tr.fullName}"/> (<c:out value="${tr.fuelType.label}"/>, <c:out value="${tr.transmission.label}"/>)</option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.trimId}"><span class="field-error"><c:out value="${errors.trimId}"/></span></c:if>
      </div>
      <div>
        <label for="vin">VIN (17 символів)</label>
        <input id="vin" type="text" name="vin" value="<c:out value='${form.vin}'/>" maxlength="17" required>
        <c:if test="${not empty errors.vin}"><span class="field-error"><c:out value="${errors.vin}"/></span></c:if>
      </div>
      <div>
        <label for="year">Рік випуску</label>
        <input id="year" type="number" name="year" value="<c:out value='${form.year}'/>" min="1990" max="2100" required>
        <c:if test="${not empty errors.year}"><span class="field-error"><c:out value="${errors.year}"/></span></c:if>
      </div>
      <div>
        <label for="color">Колір</label>
        <input id="color" type="text" name="color" value="<c:out value='${form.color}'/>" maxlength="30" required>
        <c:if test="${not empty errors.color}"><span class="field-error"><c:out value="${errors.color}"/></span></c:if>
      </div>
      <div>
        <label for="mileage">Пробіг, км</label>
        <input id="mileage" type="number" name="mileage" value="<c:out value='${form.mileage}'/>" min="0" max="1000000" required>
        <c:if test="${not empty errors.mileage}"><span class="field-error"><c:out value="${errors.mileage}"/></span></c:if>
      </div>
      <div>
        <label for="price">Ціна, $</label>
        <input id="price" type="number" name="price" value="<c:out value='${form.price}'/>" min="0.01" step="0.01" required>
        <c:if test="${not empty errors.price}"><span class="field-error"><c:out value="${errors.price}"/></span></c:if>
      </div>
      <div>
        <label for="status">Статус</label>
        <select id="status" name="status">
          <c:forEach var="s" items="${statuses}">
            <option value="${s}" ${form.status eq s.name() ? 'selected' : ''}>${s.label}</option>
          </c:forEach>
        </select>
        <span class="hint">«Продано» встановлюється автоматично при оформленні угоди.</span>
        <c:if test="${not empty errors.status}"><span class="field-error"><c:out value="${errors.status}"/></span></c:if>
      </div>
      <div class="full">
        <label for="imageUrl">Посилання на фото (необов'язково)</label>
        <input id="imageUrl" type="text" name="imageUrl" value="<c:out value='${form.imageUrl}'/>" maxlength="255" placeholder="https://...">
        <c:if test="${not empty errors.imageUrl}"><span class="field-error"><c:out value="${errors.imageUrl}"/></span></c:if>
      </div>
      <div class="full">
        <label for="description">Опис</label>
        <textarea id="description" name="description" maxlength="2000"><c:out value="${form.description}"/></textarea>
        <c:if test="${not empty errors.description}"><span class="field-error"><c:out value="${errors.description}"/></span></c:if>
      </div>
    </div>
    <div class="btn-row form-actions">
      <button class="btn btn-primary" type="submit">Зберегти</button>
      <a class="btn btn-outline" href="${ctx}/manager/cars">Скасувати</a>
    </div>
  </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
