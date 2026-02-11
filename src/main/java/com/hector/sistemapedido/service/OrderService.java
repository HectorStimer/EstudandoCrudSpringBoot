package com.hector.sistemapedido.service;


import com.hector.sistemapedido.dto.UpdateOrderDTO;
import com.hector.sistemapedido.model.Client;
import com.hector.sistemapedido.model.Order;
import com.hector.sistemapedido.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private static final Logger logger=
            LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;

    public OrderService(OrderRepository repository){
        this.repository=repository;
    }

    @Transactional
    public Order save(UpdateOrderDTO dto){

        logger.info("Processing order for client: {}", dto.client().getId());
        logger.info("saving the Order");
        Order order = new Order(dto.date(), dto.total(), dto.client());
        return repository.save(order);
    }

    public Order update(UpdateOrderDTO dto, Long id){
        logger.info("updating the order");
        Order order = repository.findById(id)
                .orElseThrow(()-> new RuntimeException("Order not found"));
        order.setDate(dto.date());
        order.setTotal(dto.total());
        order.setClient(dto.client());
        return repository.save(order);

    }

    public void delete(Long id){
        logger.info("Deleting order");
        repository.deleteById(id);
    }

    public List<Order> listAllOrders(){
        logger.info("listing orders");
        return repository.findAll();
    }

    public Order listById(Long id) { // Alterado de List<Order> para Order
        logger.info("Listing {} order", id);
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado"));
    }


    public List<Order> listAllOrdersClient(Client client){
        return repository.findAllByClient(client);

    }




}
