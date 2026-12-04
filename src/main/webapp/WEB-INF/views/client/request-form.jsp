<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Нова заявка"/></jsp:include>

<p><a href="${ctx}/car?id=${car.id}">&larr; До автомобіля</a></p>
<div class="panel narrow">
  <h1>Нова заявка</h1>
  <p><strong><c:out value="${car.title}"/></strong>, ${car.productionYear} р. — <t:price value="${car.price}"/></p>

  <form method="post" action="${ctx}/client/request">
    <t:csrf/>
    <input type="hidden" name="carId" value="${car.id}">
    <div class="form-grid">
      <div class="full">
        <label for="type">Тип заявки</label>
        <select id="type" name="type">
          <c:forEach var="x" items="${types}">
            <option value="${x}" ${form.type eq x.name() ? 'selected' : ''}>${x.label}</option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.type}"><span class="field-error"><c:out value="${errors.type}"/></span></c:if>
      </div>
      <div class="full">
        <label for="preferredAt">Бажані дата й час тест-драйву</label>
        <input id="preferredAt" type="datetime-local" name="preferredAt" value="<c:out value='${form.preferredAt}'/>">
        <span class="hint">Лише для тест-драйву: щодня з 09:00 до 18:00 (останній старт о 17:00), не раніше ніж за 2 години.</span>
        <c:if test="${not empty errors.preferredAt}"><span class="field-error"><c:out value="${errors.preferredAt}"/></span></c:if>
      </div>
      <div class="full">
        <label for="comment">Коментар (необов'язково)</label>
        <textarea id="comment" name="comment" maxlength="500"><c:out value="${form.comment}"/></textarea>
        <c:if test="${not empty errors.comment}"><span class="field-error"><c:out value="${errors.comment}"/></span></c:if>
      </div>
    </div>
    <div class="btn-row form-actions">
      <button class="btn btn-primary" type="submit">Надіслати заявку</button>
      <a class="btn btn-outline" href="${ctx}/car?id=${car.id}">Скасувати</a>
    </div>
  </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
