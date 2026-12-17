<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <title>Ошибка приложения</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
<h1>Не удалось выполнить операцию</h1>
<p><c:out value="${validationMessage}" default="Проверьте данные и повторите попытку."/></p>
<nav>
    <a href="${pageContext.request.contextPath}/products">Товары</a>
    <a href="${pageContext.request.contextPath}/categories">Категории</a>
</nav>
</body>
</html>
