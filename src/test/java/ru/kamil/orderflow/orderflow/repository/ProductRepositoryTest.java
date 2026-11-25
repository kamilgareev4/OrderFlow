
package ru.kamil.orderflow.orderflow.repository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import ru.kamil.orderflow.orderflow.entity.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest

@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Testcontainers
class ProductRepositoryTest {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer(
                    DockerImageName.parse("postgres:17-alpine")
            )
                    .withDatabaseName("orderflow_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private EntityManager entityManager;


    // 1. Сохранение и получение товара по ID

    @Test
    void shouldSaveAndFindProductById() {

        // Arrange
        Product product = new Product(
                "iPhone 17",
                "Apple smartphone",
                new BigDecimal("85000.00"),
                10
        );

        // Act
        Product savedProduct = productRepository.saveAndFlush(product);

        entityManager.clear();

        Optional<Product> result =
                productRepository.findById(savedProduct.getId());

        // Assert
        assertTrue(result.isPresent());

        Product foundProduct = result.get();

        assertNotNull(foundProduct.getId());
        assertEquals("iPhone 17", foundProduct.getName());

        assertEquals(
                new BigDecimal("85000.00"),
                foundProduct.getPrice()
        );

        assertEquals(10, foundProduct.getStockQuantity());
        assertNotNull(foundProduct.getCreatedAt());
    }


    // 2. Получение всех товаров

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

        productRepository.save(firstProduct);
        productRepository.save(secondProduct);

        // Act
        productRepository.flush();
        entityManager.clear();

        List<Product> products = productRepository.findAll();

        // Assert
        assertEquals(2, products.size());

        assertTrue(
                products.stream()
                        .anyMatch(p -> p.getName().equals("iPhone 17"))
        );

        assertTrue(
                products.stream()
                        .anyMatch(p -> p.getName().equals("Samsung Galaxy"))
        );
    }


    // 3. Проверка отсутствующего товара

    @Test
    void shouldReturnEmptyOptionalWhenProductDoesNotExist() {

        // Act
        Optional<Product> result =
                productRepository.findById(-1L);

        // Assert
        assertTrue(result.isEmpty());
    }


    // 4. Удаление товара

    @Test
    void shouldDeleteProductById() {

        // Arrange
        Product product = new Product(
                "Xiaomi Redmi",
                "Xiaomi smartphone",
                new BigDecimal("35000.00"),
                20
        );

        Product savedProduct = productRepository.saveAndFlush(product);

        Long productId = savedProduct.getId();

        // Act
        productRepository.deleteById(productId);
        productRepository.flush();

        // Assert
        assertFalse(productRepository.existsById(productId));
    }


    // 5. Проверка Dirty Checking

    @Test
    void shouldUpdateProductPrice() {

        // Arrange
        Product product = new Product(
                "iPhone 17",
                "Apple smartphone",
                new BigDecimal("85000.00"),
                10
        );

        Product savedProduct = productRepository.saveAndFlush(product);

        Long productId = savedProduct.getId();

        // Act
        savedProduct.setPrice(new BigDecimal("60000.00"));

        entityManager.flush();
        entityManager.clear();

        Product updatedProduct = productRepository
                .findById(productId)
                .orElseThrow();

        // Assert
        assertEquals(
                0,
                new BigDecimal("60000.00")
                        .compareTo(updatedProduct.getPrice())
        );
    }
}
