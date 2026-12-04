<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Оформлення угоди"/></jsp:include>

<p><a href="${ctx}/manager/request?id=${r.id}">&larr; До заявки №${r.id}</a></p>
<div class="panel narrow">
  <h1>Оформлення угоди</h1>
  <p>Клієнт: <strong><c:out value="${r.client.fullName}"/></strong><br>
     Автомобіль: <strong><c:out value="${r.car.title}"/></strong> (<c:out value="${r.car.vin}"/>)<br>
     Ціна за каталогом: <t:price value="${r.car.price}"/></p>

  <form method="post" action="${ctx}/manager/deal">
    <t:csrf/>
    <input type="hidden" name="requestId" value="${r.id}">
    <div class="form-grid">
      <div>
        <label for="finalPrice">Остаточна ціна, $</label>
        <input id="finalPrice" type="number" step="0.01" min="0.01" name="finalPrice" value="<c:out value='${form.finalPrice}'/>" required>
        <c:if test="${not empty errors.finalPrice}"><span class="field-error"><c:out value="${errors.finalPrice}"/></span></c:if>
      </div>
      <div>
        <label for="paymentMethod">Спосіб оплати</label>
        <select id="paymentMethod" name="paymentMethod">
          <c:forEach var="p" items="${payments}">
            <option value="${p}" ${form.paymentMethod eq p.name() ? 'selected' : ''}>${p.label}</option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.paymentMethod}"><span class="field-error"><c:out value="${errors.paymentMethod}"/></span></c:if>
      </div>
      <div>
        <label for="dealDate">Дата угоди</label>
        <input id="dealDate" type="date" name="dealDate" value="<c:out value='${form.dealDate}'/>" required>
        <c:if test="${not empty errors.dealDate}"><span class="field-error"><c:out value="${errors.dealDate}"/></span></c:if>
      </div>
      <div class="full">
        <label for="note">Примітка</label>
        <textarea id="note" name="note" maxlength="500"><c:out value="${form.note}"/></textarea>
        <c:if test="${not empty errors.note}"><span class="field-error"><c:out value="${errors.note}"/></span></c:if>
      </div>
    </div>
    <div class="btn-row form-actions">
      <button class="btn btn-primary" type="submit">Оформити угоду</button>
      <a class="btn btn-outline" href="${ctx}/manager/request?id=${r.id}">Назад</a>
    </div>
  </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
