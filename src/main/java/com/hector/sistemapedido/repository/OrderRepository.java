package com.hector.sistemapedido.repository;

import com.hector.sistemapedido.model.Client;
import com.hector.sistemapedido.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository <Order, Long> {
    List<Order> findAllById(Long id);

    List<Order> findAllByClient(Client client);
}
