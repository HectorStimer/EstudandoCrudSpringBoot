package com.hector.controleprodutos.controller;

import com.hector.controleprodutos.model.Product;
import com.hector.controleprodutos.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Produtos")
public class ProductController {

    @Autowired
    private ProductService service;

    @PostMapping
    public Product create(@RequestBody Product product) {
        return service.save(product);
    }

    @PutMapping
    public Product update(@RequestBody Product product) {
        return service.save(product);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping
    public List<Product> listAll() {
        return service.listAll();
    }

    @GetMapping("/ativos")
    public List<Product> listActive() {
        return service.listProductActive();
    }


    @PatchMapping("/{id}/desativar")
    public Product unActive(@PathVariable long id){
        return service.turnInactive(id);
    }

}

