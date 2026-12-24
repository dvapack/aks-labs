<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8"/>

    <xsl:template match="/">
        <html lang="ru">
            <head>
                <title>Учёт канцтоваров</title>
                <link rel="stylesheet" href="/style.css"/>
            </head>
            <body>
                <nav>
                    <a href="/api/products">Товары</a>
                    <a href="/api/categories">Категории</a>
                    <a href="/">Редактирование</a>
                </nav>
                <xsl:choose>
                    <xsl:when test="/products/product or /product">
                        <h1>Товары</h1>
                        <table>
                            <tr><th>Код</th><th>Название</th><th>Категория</th><th>Цена, руб.</th><th>Остаток, шт.</th></tr>
                            <xsl:for-each select="/products/product | /product">
                                <tr>
                                    <td><xsl:value-of select="id"/></td>
                                    <td><a href="/api/products/{id}"><xsl:value-of select="name"/></a></td>
                                    <td><a href="/api/categories/{categoryId}"><xsl:value-of select="categoryName"/></a></td>
                                    <td><xsl:value-of select="price"/></td>
                                    <td><xsl:value-of select="quantity"/></td>
                                </tr>
                            </xsl:for-each>
                        </table>
                    </xsl:when>
                    <xsl:when test="/categories/category or /category">
                        <h1>Категории</h1>
                        <table>
                            <tr><th>Код</th><th>Название</th><th>Описание</th><th>Товары</th></tr>
                            <xsl:for-each select="/categories/category | /category">
                                <tr>
                                    <td><xsl:value-of select="id"/></td>
                                    <td><a href="/api/categories/{id}"><xsl:value-of select="name"/></a></td>
                                    <td><xsl:value-of select="description"/></td>
                                    <td><a href="/api/categories/{id}/products">Товары категории</a></td>
                                </tr>
                            </xsl:for-each>
                        </table>
                    </xsl:when>
                    <xsl:when test="/*/message"><p><xsl:value-of select="/*/message"/></p></xsl:when>
                    <xsl:when test="/*/error"><p><xsl:value-of select="/*/error"/></p></xsl:when>
                    <xsl:otherwise><p>Список пуст.</p></xsl:otherwise>
                </xsl:choose>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
