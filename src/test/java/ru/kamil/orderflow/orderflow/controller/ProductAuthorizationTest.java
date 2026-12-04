
package ru.kamil.orderflow.orderflow.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.kamil.orderflow.orderflow.config.SecurityConfig;
import ru.kamil.orderflow.orderflow.config.SpringDataWebConfig;
import ru.kamil.orderflow.orderflow.dto.ProductCreateRequest;
import ru.kamil.orderflow.orderflow.dto.ProductResponse;
import ru.kamil.orderflow.orderflow.exception.GlobalExceptionHandler;
import ru.kamil.orderflow.orderflow.service.ProductService;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import({
        SecurityConfig.class,
        GlobalExceptionHandler.class,
        SpringDataWebConfig.class
})
class ProductAuthorizationTest {


    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private JwtDecoder jwtDecoder;


    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

    }


    // 1. ADMIN может создавать товары

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldAllowAdminToCreateProduct() throws Exception {

        // Arrange

        ProductResponse response = new ProductResponse(
                1L,
                "MacBook Pro",
                "Apple laptop",
                new BigDecimal("180000.00"),
                5,
                Instant.parse("2026-11-27T10:00:00Z")
        );

        when(productService.createProduct(any(ProductCreateRequest.class)))
                .thenReturn(response);

        String json = """
                {
                    "name": "MacBook Pro",
                    "description": "Apple laptop",
                    "price": 180000.00,
                    "stockQuantity": 5
                }
                """;

        // Act & Assert

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("MacBook Pro"));

        // Verify

        verify(productService).createProduct(any(ProductCreateRequest.class));
    }


    // 2. USER не может создавать товары

    @Test
    @WithMockUser(username = "kamil", roles = "USER")
    void shouldForbidUserFromCreatingProduct() throws Exception {

        // Arrange

        String json = """
                {
                    "name": "MacBook Pro",
                    "description": "Apple laptop",
                    "price": 180000.00,
                    "stockQuantity": 5
                }
                """;

        // Act & Assert

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());

        // Сервис не должен вызываться

        verifyNoInteractions(productService);
    }


    // 3. ADMIN может удалять товары

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldAllowAdminToDeleteProduct() throws Exception {

        // Arrange

        Long productId = 1L;

        // Act & Assert

        mockMvc.perform(delete("/api/v1/products/{id}", productId)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        // Verify

        verify(productService).deleteProduct(productId);
    }


    // 4. USER не может удалять товары

    @Test
    @WithMockUser(username = "kamil", roles = "USER")
    void shouldForbidUserFromDeletingProduct() throws Exception {

        // Arrange

        Long productId = 1L;

        // Act & Assert

        mockMvc.perform(delete("/api/v1/products/{id}", productId)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        // Сервис не должен вызываться

        verifyNoInteractions(productService);
    }
}
