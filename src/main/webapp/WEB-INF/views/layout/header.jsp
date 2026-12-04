<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<fmt:setLocale value="uk_UA"/>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>
<c:set var="u" value="${sessionScope.user}"/>
<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${param.title}"/> — АвтоСалон</title>
  <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<header class="site-header">
  <div class="bar">
    <a class="logo" href="${ctx}/">Авто<span>Салон</span></a>
    <nav class="main-nav" aria-label="Головне меню">
      <a href="${ctx}/cars">Каталог</a>
      <c:if test="${not empty u and u.role == 'CLIENT'}">
        <a href="${ctx}/client/requests">Мої заявки</a>
      </c:if>
      <c:if test="${not empty u and (u.role == 'MANAGER' or u.role == 'ADMIN')}">
        <a href="${ctx}/manager/requests">Заявки</a>
        <a href="${ctx}/manager/cars">Автомобілі</a>
        <a href="${ctx}/manager/deals">Угоди</a>
        <a href="${ctx}/manager/report">Звіт</a>
      </c:if>
      <c:if test="${not empty u and u.role == 'ADMIN'}">
        <a href="${ctx}/admin/users">Користувачі</a>
        <a href="${ctx}/admin/brands">Марки</a>
        <a href="${ctx}/admin/models">Моделі</a>
        <a href="${ctx}/admin/trims">Комплектації</a>
      </c:if>
    </nav>
    <div class="user-box">
      <c:choose>
        <c:when test="${not empty u}">
          <a href="${ctx}/profile"><c:out value="${u.fullName}"/></a>
          <span class="role-tag"><c:out value="${u.role.label}"/></span>
          <form class="inline" method="post" action="${ctx}/logout">
            <t:csrf/>
            <button class="btn-link" type="submit">Вийти</button>
          </form>
        </c:when>
        <c:otherwise>
          <a href="${ctx}/login">Вхід</a>
          <a href="${ctx}/register">Реєстрація</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</header>
<main class="container">
  <c:if test="${not empty flashSuccess}">
    <div class="alert alert-success" role="status"><c:out value="${flashSuccess}"/></div>
  </c:if>
  <c:if test="${not empty flashError}">
    <div class="alert alert-error" role="alert"><c:out value="${flashError}"/></div>
  </c:if>
  <c:if test="${not empty error}">
    <div class="alert alert-error" role="alert"><c:out value="${error}"/></div>
  </c:if>
