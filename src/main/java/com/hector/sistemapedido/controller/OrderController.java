package com.hector.sistemapedido.controller;

import com.hector.sistemapedido.dto.OrderResponseDTO;
import com.hector.sistemapedido.dto.UpdateOrderDTO;
import com.hector.sistemapedido.model.Client;
import com.hector.sistemapedido.model.Order;
import com.hector.sistemapedido.service.ClientService;
import com.hector.sistemapedido.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    private final ClientService clientService;

    public OrderController(OrderService orderService, ClientService clientService){
        this.orderService= orderService;
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> create(@Valid @RequestBody UpdateOrderDTO dto){
        Order order = orderService.save(dto);
        OrderResponseDTO response  = new OrderResponseDTO(
                order.getId(),
                order.getDate(),
                order.getTotal(),
                order.getClient()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/listOrder")
    public List<Order> listOrder(){
        return orderService.listAllOrders();
    }

    @GetMapping("/listOrder/{id}")
    public ResponseEntity<Order> ListOrderById(@PathVariable Long id){
        return ResponseEntity.ok(orderService.listById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Order>> ListClientOrders(@PathVariable("clientId") Long clientId){
        Client client = clientService.findById(clientId);
        List<Order> orders = orderService.listAllOrdersClient(client);
        return ResponseEntity.ok(orders);
    }

}
