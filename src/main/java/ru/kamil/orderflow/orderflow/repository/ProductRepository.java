package ru.kamil.orderflow.orderflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kamil.orderflow.orderflow.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long>  {
}
