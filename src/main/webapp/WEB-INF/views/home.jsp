<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Головна"/></jsp:include>

<section class="hero">
  <h1>Знайдіть свій новий автомобіль</h1>
  <p>Актуальний каталог автомобілів у наявності, онлайн-запис на тест-драйв та заявка на купівлю без черг.</p>
  <form method="get" action="${ctx}/cars">
    <input type="text" name="q" placeholder="Марка, модель або VIN" maxlength="100" aria-label="Пошук">
    <select name="brandId" aria-label="Марка">
      <option value="">Усі марки</option>
      <c:forEach var="b" items="${brands}">
        <option value="${b.id}"><c:out value="${b.name}"/></option>
      </c:forEach>
    </select>
    <button class="btn btn-primary" type="submit">Шукати</button>
  </form>
</section>

<div class="section-head">
  <h2>Нові надходження</h2>
  <a class="btn btn-outline" href="${ctx}/cars">Увесь каталог</a>
</div>
<c:choose>
  <c:when test="${empty latest}">
    <div class="panel empty">Наразі в каталозі немає автомобілів.</div>
  </c:when>
  <c:otherwise>
    <div class="grid">
      <c:forEach var="car" items="${latest}"><t:car-card car="${car}"/></c:forEach>
    </div>
  </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
