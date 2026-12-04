<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Вхід"/></jsp:include>

<div class="panel narrow">
  <h1>Вхід у систему</h1>
  <form method="post" action="${ctx}/login">
    <t:csrf/>
    <input type="hidden" name="next" value="<c:out value='${next}'/>">
    <div class="form-grid">
      <div class="full">
        <label for="email">E-mail</label>
        <input id="email" type="email" name="email" value="<c:out value='${email}'/>" required maxlength="120" autocomplete="username">
      </div>
      <div class="full">
        <label for="password">Пароль</label>
        <input id="password" type="password" name="password" required maxlength="72" autocomplete="current-password">
      </div>
    </div>
    <div class="btn-row form-actions">
      <button class="btn btn-primary" type="submit">Увійти</button>
      <a href="${ctx}/register">Створити обліковий запис</a>
    </div>
  </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
