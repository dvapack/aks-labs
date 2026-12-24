package aks.web;

import aks.dto.ProductView;
import aks.service.CategoryService;
import aks.service.InvalidDataException;
import aks.service.ProductService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {
    @EJB
    private CategoryService categories;

    @EJB
    private ProductService products;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = request.getParameter("id");
        if (id != null && !id.isEmpty()) {
            ProductView product;
            try {
                product = products.find(Integer.parseInt(id));
            } catch (NumberFormatException e) {
                response.sendError(400);
                return;
            }
            if (product == null) {
                response.sendError(404);
                return;
            }
            request.setAttribute("product", product);
        }
        request.setAttribute("categories", categories.findAll());
        request.setAttribute("products", products.findAll());
        request.getRequestDispatcher("/WEB-INF/products.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String id = request.getParameter("id");
        if (id == null) {
            response.sendError(400);
            return;
        }
        try {
            if ("delete".equals(request.getParameter("action"))) {
                products.delete(Integer.parseInt(id));
                response.sendRedirect("products");
                return;
            }

            String name = request.getParameter("name");
            String value = request.getParameter("price");
            BigDecimal price = value == null ? null : new BigDecimal(value);
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            int categoryId = Integer.parseInt(request.getParameter("categoryId"));
            Integer productId = id.isEmpty() ? null : Integer.valueOf(id);
            if (!products.save(productId, name, price, quantity, categoryId)) {
                response.sendError(404);
                return;
            }
            response.sendRedirect("products");
        } catch (InvalidDataException e) {
            response.setStatus(400);
            request.setAttribute("validationMessage", e.getMessage());
            doGet(request, response);
        } catch (NumberFormatException e) {
            response.sendError(400);
        }
    }
}
