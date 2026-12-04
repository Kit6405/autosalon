<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Каталог"/></jsp:include>

<div class="section-head"><h1>Каталог автомобілів</h1></div>

<form class="panel filter" method="get" action="${ctx}/cars">
  <div class="wide">
    <label for="q">Пошук</label>
    <input id="q" type="text" name="q" value="<c:out value='${filter.q}'/>" maxlength="100" placeholder="Марка, модель, комплектація або VIN">
  </div>
  <div>
    <label for="brandId">Марка</label>
    <select id="brandId" name="brandId">
      <option value="">Усі</option>
      <c:forEach var="b" items="${brands}">
        <option value="${b.id}" ${filter.brandId == b.id ? 'selected' : ''}><c:out value="${b.name}"/></option>
      </c:forEach>
    </select>
  </div>
  <div>
    <label for="bodyType">Кузов</label>
    <select id="bodyType" name="bodyType">
      <option value="">Усі</option>
      <c:forEach var="x" items="${bodyTypes}">
        <option value="${x}" ${filter.bodyType == x ? 'selected' : ''}>${x.label}</option>
      </c:forEach>
    </select>
  </div>
  <div>
    <label for="priceFrom">Ціна від, $</label>
    <input id="priceFrom" type="number" min="0" step="100" name="priceFrom" value="<c:out value='${filter.priceFrom}'/>">
  </div>
  <div>
    <label for="priceTo">Ціна до, $</label>
    <input id="priceTo" type="number" min="0" step="100" name="priceTo" value="<c:out value='${filter.priceTo}'/>">
  </div>
  <div>
    <label for="yearFrom">Рік від</label>
    <input id="yearFrom" type="number" min="1990" max="2100" name="yearFrom" value="<c:out value='${filter.yearFrom}'/>">
  </div>
  <div>
    <label for="yearTo">Рік до</label>
    <input id="yearTo" type="number" min="1990" max="2100" name="yearTo" value="<c:out value='${filter.yearTo}'/>">
  </div>
  <div>
    <label for="fuelType">Пальне</label>
    <select id="fuelType" name="fuelType">
      <option value="">Будь-яке</option>
      <c:forEach var="x" items="${fuelTypes}">
        <option value="${x}" ${filter.fuelType == x ? 'selected' : ''}>${x.label}</option>
      </c:forEach>
    </select>
  </div>
  <div>
    <label for="transmission">Коробка</label>
    <select id="transmission" name="transmission">
      <option value="">Будь-яка</option>
      <c:forEach var="x" items="${transmissions}">
        <option value="${x}" ${filter.transmission == x ? 'selected' : ''}>${x.label}</option>
      </c:forEach>
    </select>
  </div>
  <div>
    <label for="sort">Сортування</label>
    <select id="sort" name="sort">
      <option value="newest" ${filter.sort == 'newest' ? 'selected' : ''}>Спочатку нові</option>
      <option value="price_asc" ${filter.sort == 'price_asc' ? 'selected' : ''}>Ціна: від низької</option>
      <option value="price_desc" ${filter.sort == 'price_desc' ? 'selected' : ''}>Ціна: від високої</option>
      <option value="year_desc" ${filter.sort == 'year_desc' ? 'selected' : ''}>Рік: від нових</option>
      <option value="year_asc" ${filter.sort == 'year_asc' ? 'selected' : ''}>Рік: від старих</option>
    </select>
  </div>
  <div class="btn-row">
    <button class="btn btn-primary" type="submit">Застосувати</button>
    <a class="btn btn-outline" href="${ctx}/cars">Скинути</a>
  </div>
</form>

<p class="hint">Знайдено автомобілів: <strong>${carPage.totalItems}</strong></p>

<c:choose>
  <c:when test="${empty carPage.items}">
    <div class="panel empty">За вашим запитом нічого не знайдено. Спробуйте змінити параметри фільтра.</div>
  </c:when>
  <c:otherwise>
    <div class="grid">
      <c:forEach var="car" items="${carPage.items}"><t:car-card car="${car}"/></c:forEach>
    </div>
    <t:pagination result="${carPage}" baseUrl="/cars" query="${baseQuery}"/>
  </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
