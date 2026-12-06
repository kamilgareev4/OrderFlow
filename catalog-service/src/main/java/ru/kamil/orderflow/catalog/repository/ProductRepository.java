package ru.kamil.orderflow.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kamil.orderflow.catalog.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}