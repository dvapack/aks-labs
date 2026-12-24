<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <title>Категории</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<nav><a href="products">Товары</a> Категории</nav>
<h1>Категории</h1>
<c:if test="${not empty validationMessage}">
    <p><c:out value="${validationMessage}"/></p>
</c:if>
<c:if test="${param.inUse}">
    <p>В категории есть товары. Перед удалением перенесите их в другую категорию.</p>
</c:if>
<table>
    <tr><th>Название</th><th>Описание</th><th></th></tr>
    <c:forEach var="item" items="${categories}">
        <tr>
            <td><c:out value="${item.name()}"/></td>
            <td><c:out value="${item.description()}"/></td>
            <td>
                <form method="post" action="categories">
                    <input type="hidden" name="id" value="${item.id()}">
                    <a href="categories?id=${item.id()}">Изменить</a>
                    <button name="action" value="delete">Удалить</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>
<h2>${empty category ? 'Новая категория' : 'Изменение категории'}</h2>
<form method="post" action="categories">
    <input type="hidden" name="id" value="${category.id()}">
    <label>Название
        <input name="name" value="<c:out value='${category.name()}'/>" maxlength="80" required>
    </label>
    <label>Описание
        <input name="description" value="<c:out value='${category.description()}'/>" maxlength="250">
    </label>
    <button>Сохранить</button>
    <c:if test="${not empty category}"><a href="categories">Отмена</a></c:if>
</form>
</body>
</html>
