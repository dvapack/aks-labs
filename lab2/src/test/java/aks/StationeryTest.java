package aks;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:lab2",
        "spring.sql.init.schema-locations=file:./init.sql"
})
@AutoConfigureMockMvc
@Transactional
class StationeryTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void updateProduct() throws Exception {
        mvc.perform(post("/products").param("id", "1").param("name", "Маркер")
                        .param("price", "45.50").param("quantity", "8").param("categoryId", "1"))
                .andExpect(redirectedUrl("/products"));
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Маркер")));
    }

    @Test
    void rejectPriceOverflow() throws Exception {
        mvc.perform(post("/products").param("name", "Маркер").param("price", "1E+2147483647")
                        .param("quantity", "8").param("categoryId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Укажите цену")));
    }

    @Test
    void keepCategoryWithProducts() throws Exception {
        mvc.perform(post("/categories/delete").param("id", "1"))
                .andExpect(redirectedUrl("/categories?inUse=true"));
    }

    @Test
    void missingProduct() throws Exception {
        mvc.perform(post("/products/delete").param("id", "99999"))
                .andExpect(status().isNotFound());
    }
}
