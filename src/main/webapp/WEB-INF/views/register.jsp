<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Реєстрація"/></jsp:include>

<div class="panel narrow">
  <h1>Реєстрація клієнта</h1>
  <form method="post" action="${ctx}/register">
    <t:csrf/>
    <div class="form-grid">
      <div class="full">
        <label for="fullName">Ім'я та прізвище</label>
        <input id="fullName" type="text" name="fullName" value="<c:out value='${form.fullName}'/>" maxlength="100" required>
        <c:if test="${not empty errors.fullName}"><span class="field-error"><c:out value="${errors.fullName}"/></span></c:if>
      </div>
      <div class="full">
        <label for="email">E-mail</label>
        <input id="email" type="email" name="email" value="<c:out value='${form.email}'/>" maxlength="120" required>
        <c:if test="${not empty errors.email}"><span class="field-error"><c:out value="${errors.email}"/></span></c:if>
      </div>
      <div class="full">
        <label for="phone">Телефон</label>
        <input id="phone" type="tel" name="phone" value="<c:out value='${form.phone}'/>" placeholder="+380501234567" maxlength="20" required>
        <c:if test="${not empty errors.phone}"><span class="field-error"><c:out value="${errors.phone}"/></span></c:if>
      </div>
      <div>
        <label for="password">Пароль</label>
        <input id="password" type="password" name="password" maxlength="72" required autocomplete="new-password">
        <span class="hint">Щонайменше 8 символів, літери та цифри.</span>
        <c:if test="${not empty errors.password}"><span class="field-error"><c:out value="${errors.password}"/></span></c:if>
      </div>
      <div>
        <label for="confirm">Підтвердження пароля</label>
        <input id="confirm" type="password" name="confirm" maxlength="72" required autocomplete="new-password">
        <c:if test="${not empty errors.confirm}"><span class="field-error"><c:out value="${errors.confirm}"/></span></c:if>
      </div>
    </div>
    <div class="btn-row form-actions">
      <button class="btn btn-primary" type="submit">Зареєструватися</button>
      <a href="${ctx}/login">Уже маєте обліковий запис?</a>
    </div>
  </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
