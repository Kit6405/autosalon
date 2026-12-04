<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Помилка 404"/></jsp:include>
<div class="error-page">
  <p class="code">404</p>
  <p>Сторінку не знайдено. Можливо, адресу введено з помилкою або запис було видалено.</p>
  <a class="btn btn-primary" href="${ctx}/">На головну</a>
</div>
<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
