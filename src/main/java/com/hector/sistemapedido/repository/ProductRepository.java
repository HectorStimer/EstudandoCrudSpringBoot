package com.hector.sistemapedido.repository;

import com.hector.sistemapedido.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
