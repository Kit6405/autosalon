<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Помилка 403"/></jsp:include>
<div class="error-page">
  <p class="code">403</p>
  <p>Доступ заборонено. У вас немає прав для перегляду цієї сторінки або сплив термін дії форми.</p>
  <a class="btn btn-primary" href="${ctx}/">На головну</a>
</div>
<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
