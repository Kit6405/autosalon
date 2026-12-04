<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Користувач"/></jsp:include>

<p><a href="${ctx}/admin/users">&larr; До списку користувачів</a></p>
<div class="panel narrow">
  <h1>${empty userId ? 'Новий користувач' : 'Редагування користувача'}</h1>
  <form method="post" action="${ctx}/admin/user-form">
    <t:csrf/>
    <c:if test="${not empty userId}"><input type="hidden" name="id" value="${userId}"></c:if>
    <div class="form-grid">
      <div class="full">
        <label for="email">E-mail</label>
        <c:choose>
          <c:when test="${empty userId}">
            <input id="email" type="email" name="email" value="<c:out value='${form.email}'/>" maxlength="120" required>
          </c:when>
          <c:otherwise>
            <input id="email" type="email" value="<c:out value='${form.email}'/>" disabled>
          </c:otherwise>
        </c:choose>
        <c:if test="${not empty errors.email}"><span class="field-error"><c:out value="${errors.email}"/></span></c:if>
      </div>
      <div class="full">
        <label for="fullName">Ім'я та прізвище</label>
        <input id="fullName" type="text" name="fullName" value="<c:out value='${form.fullName}'/>" maxlength="100" required>
        <c:if test="${not empty errors.fullName}"><span class="field-error"><c:out value="${errors.fullName}"/></span></c:if>
      </div>
      <div>
        <label for="phone">Телефон</label>
        <input id="phone" type="tel" name="phone" value="<c:out value='${form.phone}'/>" maxlength="20" required>
        <c:if test="${not empty errors.phone}"><span class="field-error"><c:out value="${errors.phone}"/></span></c:if>
      </div>
      <div>
        <label for="role">Роль</label>
        <select id="role" name="role">
          <c:forEach var="ro" items="${roles}">
            <option value="${ro}" ${form.role eq ro.name() ? 'selected' : ''}>${ro.label}</option>
          </c:forEach>
        </select>
        <c:if test="${not empty errors.role}"><span class="field-error"><c:out value="${errors.role}"/></span></c:if>
      </div>
      <div class="full">
        <label for="password">${empty userId ? 'Пароль' : 'Новий пароль (залиште порожнім, щоб не змінювати)'}</label>
        <input id="password" type="password" name="password" maxlength="72" autocomplete="new-password" ${empty userId ? 'required' : ''}>
        <c:if test="${not empty errors.password}"><span class="field-error"><c:out value="${errors.password}"/></span></c:if>
      </div>
      <c:if test="${not empty userId}">
        <div class="full">
          <label class="check"><input type="checkbox" name="enabled" ${form.enabled == 'true' ? 'checked' : ''}> Обліковий запис активний</label>
        </div>
      </c:if>
    </div>
    <div class="btn-row form-actions">
      <button class="btn btn-primary" type="submit">Зберегти</button>
      <a class="btn btn-outline" href="${ctx}/admin/users">Скасувати</a>
    </div>
  </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
