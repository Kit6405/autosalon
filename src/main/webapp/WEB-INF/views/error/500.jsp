<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="title" value="Помилка сервера"/></jsp:include>
<div class="error-page">
  <p class="code">500</p>
  <p>Сталася внутрішня помилка сервера. Технічні подробиці записано в журнал; спробуйте повторити дію пізніше.</p>
  <a class="btn btn-primary" href="${ctx}/">На головну</a>
</div>
<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
