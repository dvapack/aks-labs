<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <title>Товары</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<nav>Товары <a href="categories">Категории</a></nav>
<h1>Товары</h1>
<c:if test="${not empty validationMessage}">
    <p><c:out value="${validationMessage}"/></p>
</c:if>
<table>
    <tr><th>Название</th><th>Категория</th><th>Цена, руб.</th><th>Остаток, шт.</th><th></th></tr>
    <c:forEach var="item" items="${products}">
        <tr>
            <td><c:out value="${item.name()}"/></td>
            <td><c:out value="${item.categoryName()}"/></td>
            <td>${item.price()}</td>
            <td>${item.quantity()}</td>
            <td>
                <form method="post" action="products">
                    <input type="hidden" name="id" value="${item.id()}">
                    <a href="products?id=${item.id()}">Изменить</a>
                    <button name="action" value="delete">Удалить</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>
<c:if test="${empty categories}">
    <p>Сначала <a href="categories">добавьте категорию</a>.</p>
</c:if>
<c:if test="${not empty categories}">
    <h2>${empty product ? 'Новый товар' : 'Изменение товара'}</h2>
    <form method="post" action="products">
        <input type="hidden" name="id" value="${product.id()}">
        <label>Название
            <input name="name" value="<c:out value='${product.name()}'/>" maxlength="100" required>
        </label>
        <label>Категория
            <select name="categoryId" required>
                <c:forEach var="category" items="${categories}">
                    <option value="${category.id()}" ${not empty product and category.id() == product.categoryId() ? 'selected' : ''}>
                        <c:out value="${category.name()}"/>
                    </option>
                </c:forEach>
            </select>
        </label>
        <label>Цена, руб.
            <input type="number" name="price" value="${product.price()}" min="0" max="99999999.99" step="0.01" required>
        </label>
        <label>Остаток, шт.
            <input type="number" name="quantity" value="${product.quantity()}" min="0" max="2147483647" required>
        </label>
        <button>Сохранить</button>
        <c:if test="${not empty product}"><a href="products">Отмена</a></c:if>
    </form>
</c:if>
</body>
</html>
