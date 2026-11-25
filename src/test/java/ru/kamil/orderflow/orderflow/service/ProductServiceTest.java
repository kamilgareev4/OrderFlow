package ru.kamil.orderflow.orderflow.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.*;
import ru.kamil.orderflow.orderflow.dto.ProductCreateRequest;
import ru.kamil.orderflow.orderflow.dto.ProductResponse;
import ru.kamil.orderflow.orderflow.entity.Product;
import ru.kamil.orderflow.orderflow.repository.ProductRepository;
import ru.kamil.orderflow.orderflow.exception.ProductNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldReturnPaginatedProducts() {

        // Arrange

        Pageable pageable = PageRequest.of(
                0,
                2,
                Sort.by("id").ascending()
        );

        Product product1 = new Product(
                "iPhone 17",
                "Apple smartphone",
                new BigDecimal("85000.00"),
                10
        );

        Product product2 = new Product(
                "Samsung Galaxy",
                "Samsung smartphone",
                new BigDecimal("65000.00"),
                15
        );

        Page<Product> productPage = new PageImpl<>(
                List.of(product1, product2),
                pageable,
                5
        );

        when(productRepository.findAll(pageable))
                .thenReturn(productPage);

        // Act

        Page<ProductResponse> result =
                productService.getAllProducts(pageable);

        // Assert

        assertEquals(2, result.getContent().size());

        assertEquals("iPhone 17", result.getContent().get(0).name());

        assertEquals(5, result.getTotalElements());

        assertEquals(3, result.getTotalPages());

        assertEquals(0, result.getNumber());

        assertEquals(2, result.getSize());

        // Verify

        verify(productRepository).findAll(pageable);
    }

    @Test
    void shouldReturnProductById() {

        // Arrange
        Product product = new Product(
                "iPhone 17",
                "Apple smartphone",
                new BigDecimal("85000.00"),
                10
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        // Act
        ProductResponse result = productService.getProductById(1L);

        // Assert
        assertEquals("iPhone 17", result.name());

        assertEquals(
                new BigDecimal("85000.00"),
                result.price()
        );

        assertEquals(10, result.stockQuantity());

        verify(productRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        // Arrange
        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ProductNotFoundException exception = assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById(999L)
        );

        assertEquals(
                "Product with id 999 not found",
                exception.getMessage()
        );

        verify(productRepository).findById(999L);
    }

    @Test
    void shouldReturnEmptyListWhenNoProductsExist() {
        // Подготавливаем поведение mock-репозитория
        when(productRepository.findAll()).thenReturn(List.of());

        // Вызываем тестируемый метод
        var result = productService.getAllProducts();

        // Проверяем результат
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void shouldSaveProductWhenCreatingProduct() {

        // Arrange
        ProductCreateRequest request = new ProductCreateRequest(
                "MacBook Pro",
                "Apple laptop",
                new BigDecimal("180000.00"),
                5
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProductResponse result = productService.createProduct(request);

        // Assert
        assertEquals("MacBook Pro", result.name());

        assertEquals(
                new BigDecimal("180000.00"),
                result.price()
        );

        assertEquals(5, result.stockQuantity());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldReturnAllProducts() {

        // Arrange
        Product firstProduct = new Product(
                "iPhone 17",
                "Apple smartphone",
                new BigDecimal("85000.00"),
                10
        );

        Product secondProduct = new Product(
                "Samsung Galaxy",
                "Samsung smartphone",
                new BigDecimal("70000.00"),
                15
        );

        when(productRepository.findAll())
                .thenReturn(List.of(firstProduct, secondProduct));

        // Act
        List<ProductResponse> result = productService.getAllProducts();

        // Assert
        assertEquals(2, result.size());

        assertEquals("iPhone 17", result.get(0).name());
        assertEquals("Samsung Galaxy", result.get(1).name());

        assertEquals(
                new BigDecimal("85000.00"),
                result.get(0).price()
        );

        verify(productRepository).findAll();
    }

    @Test
    void shouldDeleteProduct() {

        // Arrange
        Long productId = 1L;

        Product product = new Product(
                "iPhone 17",
                "Apple smartphone",
                new BigDecimal("85000.00"),
                10
        );

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        // Act
        productService.deleteProduct(productId);

        // Assert
        verify(productRepository).delete(product);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingProduct() {

        // Arrange
        Long productId = 999L;

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct(productId)
        );

        verify(productRepository, never()).delete(any(Product.class));
    }
}