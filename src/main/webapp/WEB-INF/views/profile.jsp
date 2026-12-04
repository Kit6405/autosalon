<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Профіль"/></jsp:include>

<h1>Мій профіль</h1>
<p class="hint">E-mail: <strong><c:out value="${sessionScope.user.email}"/></strong> · Роль: ${sessionScope.user.role.label}</p>

<div class="panel narrow">
  <h2>Особисті дані</h2>
  <form method="post" action="${ctx}/profile">
    <t:csrf/>
    <input type="hidden" name="action" value="profile">
    <div class="form-grid">
      <div class="full">
        <label for="fullName">Ім'я та прізвище</label>
        <input id="fullName" type="text" name="fullName" value="<c:out value='${form.fullName}'/>" maxlength="100" required>
        <c:if test="${errorForm == 'profile' and not empty errors.fullName}"><span class="field-error"><c:out value="${errors.fullName}"/></span></c:if>
      </div>
      <div class="full">
        <label for="phone">Телефон</label>
        <input id="phone" type="tel" name="phone" value="<c:out value='${form.phone}'/>" maxlength="20" required>
        <c:if test="${errorForm == 'profile' and not empty errors.phone}"><span class="field-error"><c:out value="${errors.phone}"/></span></c:if>
      </div>
    </div>
    <div class="form-actions"><button class="btn btn-primary" type="submit">Зберегти</button></div>
  </form>
</div>

<div class="panel narrow">
  <h2>Зміна пароля</h2>
  <form method="post" action="${ctx}/profile">
    <t:csrf/>
    <input type="hidden" name="action" value="password">
    <div class="form-grid">
      <div class="full">
        <label for="current">Поточний пароль</label>
        <input id="current" type="password" name="current" maxlength="72" required autocomplete="current-password">
        <c:if test="${not empty errors.current}"><span class="field-error"><c:out value="${errors.current}"/></span></c:if>
      </div>
      <div>
        <label for="newPassword">Новий пароль</label>
        <input id="newPassword" type="password" name="newPassword" maxlength="72" required autocomplete="new-password">
        <c:if test="${not empty errors.newPassword}"><span class="field-error"><c:out value="${errors.newPassword}"/></span></c:if>
      </div>
      <div>
        <label for="confirm">Підтвердження</label>
        <input id="confirm" type="password" name="confirm" maxlength="72" required autocomplete="new-password">
        <c:if test="${not empty errors.confirm}"><span class="field-error"><c:out value="${errors.confirm}"/></span></c:if>
      </div>
    </div>
    <div class="form-actions"><button class="btn" type="submit">Змінити пароль</button></div>
  </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
