package aks.web;

import aks.dto.CategoryView;
import aks.service.InvalidDataException;
import aks.service.CategoryService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/categories")
public class CategoryServlet extends HttpServlet {
    @EJB
    private CategoryService categories;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = request.getParameter("id");
        if (id != null) {
            CategoryView category;
            try {
                category = categories.find(Integer.parseInt(id));
            } catch (NumberFormatException e) {
                response.sendError(400);
                return;
            }
            if (category == null) {
                response.sendError(404);
                return;
            }
            request.setAttribute("category", category);
        }
        request.setAttribute("categories", categories.findAll());
        request.getRequestDispatcher("/WEB-INF/categories.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        String id = request.getParameter("id");
        if (id == null) {
            response.sendError(400);
            return;
        }
        try {
            if ("delete".equals(request.getParameter("action"))) {
                if (!categories.delete(Integer.parseInt(id))) {
                    response.sendRedirect("categories?inUse=true");
                    return;
                }
                response.sendRedirect("categories");
                return;
            }

            String name = request.getParameter("name");
            String description = request.getParameter("description");
            Integer categoryId = id.isEmpty() ? null : Integer.valueOf(id);
            if (!categories.save(categoryId, name, description)) {
                response.sendError(404);
                return;
            }
            response.sendRedirect("categories");
        } catch (InvalidDataException e) {
            request.setAttribute("validationMessage", e.getMessage());
            response.sendError(400);
        } catch (NumberFormatException e) {
            response.sendError(400);
        }
    }
}
