<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ attribute name="value" required="true" type="java.lang.Object" %>
<fmt:formatNumber value="${value}" type="number" maxFractionDigits="0" groupingUsed="true"/>&nbsp;$
