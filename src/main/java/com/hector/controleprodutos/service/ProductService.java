package com.hector.controleprodutos.service;

import com.hector.controleprodutos.model.Product;
import com.hector.controleprodutos.repository.productRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private productRepository repository;

    public void verifyProduct(Product product) {
        if (product.getAmount() < 0 || product.getPrice() < 0) {
            throw new RuntimeException("Preço ou quantidade não podem ser negativos");
        }
    }

    public Product save(Product product) {
        verifyProduct(product);
        return repository.save(product);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Product turnInactive(Long id) {

        Product product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        if (!product.isActive()) {
            throw new RuntimeException("O item já está inativo.");
        }

        product.turnActive(false);
        return repository.save(product);
    }


    public List<Product> listProductActive() {
        return repository.findByActiveTrue();
    }

    public List<Product> listAll() {
        return repository.findAll();
    }




}

