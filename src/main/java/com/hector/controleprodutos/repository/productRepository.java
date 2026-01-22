package com.hector.controleprodutos.repository;
import com.hector.controleprodutos.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface productRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();
}
