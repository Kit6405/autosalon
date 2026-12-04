<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="result" required="true" type="ua.ntu.autosalon.model.Page" %>
<%@ attribute name="baseUrl" required="true" %>
<%@ attribute name="query" required="false" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="sep" value="${empty query ? '' : '&'}"/>
<c:if test="${result.totalPages > 1}">
  <nav class="pagination" aria-label="Сторінки">
    <c:forEach begin="1" end="${result.totalPages}" var="p">
      <c:choose>
        <c:when test="${p == result.page}"><span class="current">${p}</span></c:when>
        <c:otherwise>
          <a href="${ctx}${baseUrl}?<c:out value='${query}${sep}page=${p}'/>">${p}</a>
        </c:otherwise>
      </c:choose>
    </c:forEach>
  </nav>
</c:if>
