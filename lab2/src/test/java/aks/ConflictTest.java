package aks;

import aks.service.CategoryService;
import aks.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
class ConflictTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductService products;

    @MockitoBean
    private CategoryService categories;

    @Test
    void productDeletedByAnotherUser() throws Exception {
        doThrow(new OptimisticLockingFailureException("Concurrent delete")).when(products).delete(1);

        mvc.perform(post("/products/delete").param("id", "1"))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("Обновите список")));
    }

    @Test
    void productAddedWhileDeletingCategory() throws Exception {
        doThrow(new DataIntegrityViolationException("Foreign key")).when(categories).delete(1);

        mvc.perform(post("/categories/delete").param("id", "1"))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("Обновите список")));
    }
}
