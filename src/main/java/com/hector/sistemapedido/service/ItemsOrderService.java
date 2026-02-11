package com.hector.sistemapedido.service;

import com.hector.sistemapedido.dto.UpdateItemsOrderDTO;
import com.hector.sistemapedido.model.ItemsOrder;
import com.hector.sistemapedido.repository.ItemsOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemsOrderService {
    private static final Logger logger=
            LoggerFactory.getLogger(ItemsOrderService.class);

    private final ItemsOrderRepository repository;
    private final ProductService productService;

    public ItemsOrderService(ItemsOrderRepository repository, ProductService productService){
        this.repository = repository;
        this.productService = productService;
    }

    public ItemsOrder save(UpdateItemsOrderDTO dto){
        logger.info("Creating a new Item in order");
        productService.validateStock(dto.product().getId());
        ItemsOrder itemOrder = new ItemsOrder(
                dto.amount(),
                dto.unitPrice(),
                dto.product(),
                dto.order());
        return repository.save(itemOrder);

    }

    public ItemsOrder update(UpdateItemsOrderDTO dto, Long id){
        logger.info("Updating... ");
        ItemsOrder itemsOrder = repository.findById(id).orElseThrow(()-> new RuntimeException("the id cannot found"));
        itemsOrder.setAmount(dto.amount());
        itemsOrder.setUnitPrice(dto.unitPrice());
        itemsOrder.setProduct(dto.product());
        itemsOrder.setOrder(dto.order());
        return repository.save(itemsOrder);

    }

    public void delete(Long id){
        logger.info("deleting id {}",id);
        repository.deleteById(id);
    }

    public List<ItemsOrder> listAll(){
        return repository.findAll();
    }

    public ItemsOrder listById(Long id){
        return repository.findById(id).orElseThrow(() -> new RuntimeException("ItemsOrder not found"));
    }



}
