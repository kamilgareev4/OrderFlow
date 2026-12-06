package ru.kamil.orderflow.orderflow.controller;

import org.junit.jupiter.api.Test;

import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ru.kamil.orderflow.orderflow.config.SpringDataWebConfig;
import ru.kamil.orderflow.orderflow.dto.ProductCreateRequest;
import ru.kamil.orderflow.orderflow.dto.ProductResponse;
import ru.kamil.orderflow.orderflow.exception.GlobalExceptionHandler;
import ru.kamil.orderflow.orderflow.exception.ProductNotFoundException;
import ru.kamil.orderflow.orderflow.service.ProductService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import({
        GlobalExceptionHandler.class,
        SpringDataWebConfig.class
})
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;


    // 1. Получение всех товаров

    @Test
    void shouldReturnFirstPageByDefault() throws Exception {

        // Arrange

        ProductResponse product = new ProductResponse(
                1L,
                "iPhone 17",
                "Apple smartphone",
                new BigDecimal("85000.00"),
                10,
                Instant.parse("2026-11-24T10:00:00Z")
        );

        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by("id").ascending()
        );

        Page<ProductResponse> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        when(productService.getAllProducts(any(Pageable.class)))
                .thenReturn(productPage);

        // Act & Assert

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(10));

        // Verify

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(productService).getAllProducts(captor.capture());

        Pageable actualPageable = captor.getValue();

        assertEquals(0, actualPageable.getPageNumber());
        assertEquals(10, actualPageable.getPageSize());
        assertEquals(
                Sort.by("id").ascending(),
                actualPageable.getSort()
        );
    }


    // 2. Получение пустого списка товаров

    @Test
    void shouldReturnEmptyListWhenNoProductsExist() throws Exception {

        // Arrange
        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by("id").ascending()
        );

        when(productService.getAllProducts(any(Pageable.class)))
                .thenReturn(Page.empty(pageable));

        // Act & Assert
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.totalElements").value(0))
                .andExpect(jsonPath("$.page.totalPages").value(0))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(10));

        // Verify
        verify(productService).getAllProducts(any(Pageable.class));
    }


    // 3. Получение товара по ID

    @Test
    void shouldReturnProductById() throws Exception {

        // Arrange
        ProductResponse product = new ProductResponse(
                1L,
                "iPhone 17",
                "Apple smartphone",
                new BigDecimal("85000.00"),
                10,
                Instant.parse("2026-11-19T10:00:00Z")
        );

        when(productService.getProductById(1L))
                .thenReturn(product);

        // Act & Assert
        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("iPhone 17"))
                .andExpect(jsonPath("$.price").value(85000));

        verify(productService).getProductById(1L);
    }


    // 4. Обработка отсутствующего товара

    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {

        // Arrange
        when(productService.getProductById(999L))
                .thenThrow(new ProductNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/api/v1/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error")
                        .value("Product with id 999 not found"));

        verify(productService).getProductById(999L);
    }


    // 5. Успешное создание товара

    @Test
    void shouldCreateProduct() throws Exception {

        // Arrange
        ProductResponse product = new ProductResponse(
                4L,
                "MacBook Pro",
                "Apple laptop",
                new BigDecimal("180000.00"),
                5,
                Instant.parse("2026-11-19T10:00:00Z")
        );

        when(productService.createProduct(any(ProductCreateRequest.class)))
                .thenReturn(product);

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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.name").value("MacBook Pro"))
                .andExpect(jsonPath("$.price").value(180000))
                .andExpect(jsonPath("$.stockQuantity").value(5));

        verify(productService).createProduct(any(ProductCreateRequest.class));
    }


    // 6. Проверка валидации входящих данных

    @Test
    void shouldReturn400WhenProductDataIsInvalid() throws Exception {

        // Arrange
        String json = """
                {
                    "name": "",
                    "description": "Invalid product",
                    "price": -500,
                    "stockQuantity": -10
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.price").exists())
                .andExpect(jsonPath("$.fieldErrors.stockQuantity").exists());

        // Сервис не должен вызываться,
        // поскольку валидация остановила запрос.
        verifyNoInteractions(productService);
    }


    // 7. Проверка удаления продукта

    @Test
    void shouldDeleteProduct() throws Exception {

        // Arrange
        Long productId = 1L;

        // Act & Assert
        mockMvc.perform(delete("/api/v1/products/{id}", productId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        // Verify
        verify(productService).deleteProduct(productId);
    }


    // 8. Проверка удаления при отсутствии товара

    @Test
    void shouldReturnNotFoundWhenDeletingNonExistingProduct() throws Exception {

        // Arrange
        Long productId = 999L;

        doThrow(new ProductNotFoundException(productId))
                .when(productService)
                .deleteProduct(productId);

        // Act & Assert
        mockMvc.perform(delete("/api/v1/products/{id}", productId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // Verify
        verify(productService).deleteProduct(productId);
    }


    // 9. Проверка пользовательских параметров пагинации и сортировки

    @Test
    void shouldApplyCustomPaginationAndSorting() throws Exception {

        // Arrange

        Pageable expectedPageable = PageRequest.of(
                4,
                20,
                Sort.by("price").descending()
        );

        when(productService.getAllProducts(any(Pageable.class)))
                .thenReturn(Page.empty(expectedPageable));

        // Act & Assert

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "4")
                        .param("size", "20")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.number").value(4))
                .andExpect(jsonPath("$.page.size").value(20));

        // Verify

        ArgumentCaptor<Pageable> captor =
                ArgumentCaptor.forClass(Pageable.class);

        verify(productService).getAllProducts(captor.capture());

        Pageable actualPageable = captor.getValue();

        assertEquals(4, actualPageable.getPageNumber());
        assertEquals(20, actualPageable.getPageSize());

        assertEquals(
                Sort.by("price").descending(),
                actualPageable.getSort()
        );
    }
}
