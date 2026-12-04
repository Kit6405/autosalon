<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Заявка"/></jsp:include>

<p><a href="${ctx}/manager/requests">&larr; До списку заявок</a></p>
<div class="detail">
  <div class="panel">
    <h1>Заявка №${r.id}</h1>
    <p><span class="badge st-${r.status}">${r.status.label}</span> · ${r.type.label}</p>
    <dl class="specs">
      <dt>Клієнт</dt><dd><c:out value="${r.client.fullName}"/></dd>
      <dt>Телефон</dt><dd><c:out value="${r.client.phone}"/></dd>
      <dt>E-mail</dt><dd><c:out value="${r.client.email}"/></dd>
      <dt>Автомобіль</dt><dd><a href="${ctx}/car?id=${r.car.id}"><c:out value="${r.car.title}"/></a></dd>
      <dt>Ціна за каталогом</dt><dd><t:price value="${r.car.price}"/></dd>
      <dt>Статус авто</dt><dd><span class="badge car-${r.car.status}">${r.car.status.label}</span></dd>
      <c:if test="${not empty r.preferredAt}">
        <dt>Бажаний час</dt><dd><fmt:formatDate value="${r.preferredAt}" pattern="dd.MM.yyyy HH:mm"/></dd>
      </c:if>
      <dt>Створено</dt><dd><fmt:formatDate value="${r.createdAt}" pattern="dd.MM.yyyy HH:mm"/></dd>
      <dt>Менеджер</dt><dd><c:out value="${empty r.manager ? '—' : r.manager.fullName}"/></dd>
    </dl>
    <c:if test="${not empty r.comment}">
      <h3>Коментар клієнта</h3>
      <p><c:out value="${r.comment}"/></p>
    </c:if>
    <c:if test="${not empty r.managerComment}">
      <h3>Коментар менеджера</h3>
      <p><c:out value="${r.managerComment}"/></p>
    </c:if>
  </div>

  <div>
    <div class="panel">
      <h2>Обробка</h2>
      <c:choose>
        <c:when test="${empty actions}">
          <p class="hint">Заявку закрито — подальші дії недоступні.</p>
        </c:when>
        <c:otherwise>
          <form method="post" action="${ctx}/manager/request">
            <t:csrf/>
            <input type="hidden" name="id" value="${r.id}">
            <label for="comment">Коментар (обов'язковий при відхиленні)</label>
            <textarea id="comment" name="comment" maxlength="500"></textarea>
            <c:if test="${not empty errors.comment}"><span class="field-error"><c:out value="${errors.comment}"/></span></c:if>
            <div class="btn-row form-actions">
              <c:forEach var="a" items="${actions}">
                <button class="btn ${a == 'REJECT' or a == 'CANCEL' ? 'btn-danger' : 'btn-primary'}"
                        type="submit" name="action" value="${a}">${a.label}</button>
              </c:forEach>
            </div>
          </form>
        </c:otherwise>
      </c:choose>
    </div>

    <c:if test="${r.type == 'PURCHASE' and r.status == 'APPROVED'}">
      <div class="panel">
        <h2>Угода</h2>
        <p>Заявку підтверджено, автомобіль зарезервовано. Оформіть угоду після узгодження ціни й оплати.</p>
        <a class="btn btn-primary" href="${ctx}/manager/deal?requestId=${r.id}">Оформити угоду</a>
      </div>
    </c:if>
    <c:if test="${not empty deal}">
      <div class="panel">
        <h2>Угода №${deal.id}</h2>
        <p>Сума: <strong><t:price value="${deal.finalPrice}"/></strong> · ${deal.paymentMethod.label} ·
          <fmt:formatDate value="${deal.dealDate}" pattern="dd.MM.yyyy"/></p>
      </div>
    </c:if>
  </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
