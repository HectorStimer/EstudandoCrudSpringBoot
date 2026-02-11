package com.hector.sistemapedido.service;

import com.hector.sistemapedido.dto.UpdateProductDTO;
import com.hector.sistemapedido.model.Product;
import com.hector.sistemapedido.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private static final Logger logger=
            LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository repository;

    public ProductService (ProductRepository repository){
        this.repository= repository;
    }


    public Product save(UpdateProductDTO dto){
        logger.info("saving product");
        Product product = new Product(dto.name(), dto.price(), dto.stock());
        return repository.save(product);
    }

    public Product update(UpdateProductDTO dto, Long id){
        logger.info("updating product");
        Product product = repository.findById(id).orElseThrow(()-> new RuntimeException("Cannot found"));
        product.setName(dto.name());
        product.setPrice(dto.price());
        product.setStock(dto.stock());
        return repository.save(product);
    }


    public void validateStock(Long productId) {
        Product product = repository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < 1) {
            throw new RuntimeException("Product " + product.getName() + " is out of stock!");
        }
    }

    public void removeFromStock(Long id) {
        logger.info("Removing 1 unit from stock for product ID: {}", id);

        Product product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        int newStock = product.getStock() - 1;

        product.setStock(newStock);

        repository.save(product);
    }


}
