<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Автомобілі"/></jsp:include>

<div class="section-head">
  <h1>Автомобілі в базі</h1>
  <a class="btn btn-primary" href="${ctx}/manager/car-form">Додати автомобіль</a>
</div>

<form class="panel filter" method="get" action="${ctx}/manager/cars">
  <div class="wide">
    <label for="q">Пошук</label>
    <input id="q" type="text" name="q" value="<c:out value='${filter.q}'/>" maxlength="100" placeholder="Марка, модель, комплектація або VIN">
  </div>
  <div>
    <label for="status">Статус</label>
    <select id="status" name="status">
      <option value="">Усі</option>
      <c:forEach var="s" items="${statuses}">
        <option value="${s}" ${filter.status == s ? 'selected' : ''}>${s.label}</option>
      </c:forEach>
    </select>
  </div>
  <div>
    <label for="sort">Сортування</label>
    <select id="sort" name="sort">
      <option value="newest" ${filter.sort == 'newest' ? 'selected' : ''}>Спочатку нові</option>
      <option value="price_asc" ${filter.sort == 'price_asc' ? 'selected' : ''}>Ціна ↑</option>
      <option value="price_desc" ${filter.sort == 'price_desc' ? 'selected' : ''}>Ціна ↓</option>
      <option value="year_desc" ${filter.sort == 'year_desc' ? 'selected' : ''}>Рік ↓</option>
      <option value="year_asc" ${filter.sort == 'year_asc' ? 'selected' : ''}>Рік ↑</option>
    </select>
  </div>
  <div class="btn-row">
    <button class="btn btn-primary" type="submit">Знайти</button>
    <a class="btn btn-outline" href="${ctx}/manager/cars">Скинути</a>
  </div>
</form>

<c:choose>
  <c:when test="${empty carPage.items}"><div class="panel empty">Нічого не знайдено.</div></c:when>
  <c:otherwise>
    <div class="table-wrap">
      <table>
        <thead>
          <tr><th>№</th><th>Автомобіль</th><th>VIN</th><th>Рік</th><th>Статус</th><th class="num">Ціна</th><th></th></tr>
        </thead>
        <tbody>
          <c:forEach var="car" items="${carPage.items}">
            <tr>
              <td>${car.id}</td>
              <td><a href="${ctx}/car?id=${car.id}"><c:out value="${car.title}"/></a></td>
              <td><c:out value="${car.vin}"/></td>
              <td>${car.productionYear}</td>
              <td><span class="badge car-${car.status}">${car.status.label}</span></td>
              <td class="num"><t:price value="${car.price}"/></td>
              <td class="actions">
                <a class="btn btn-outline btn-small" href="${ctx}/manager/car-form?id=${car.id}">Редагувати</a>
                <form class="inline" method="post" action="${ctx}/manager/car-delete">
                  <t:csrf/>
                  <input type="hidden" name="id" value="${car.id}">
                  <button class="btn btn-danger btn-small" type="submit">Видалити</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
    <t:pagination result="${carPage}" baseUrl="/manager/cars" query="${baseQuery}"/>
  </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
