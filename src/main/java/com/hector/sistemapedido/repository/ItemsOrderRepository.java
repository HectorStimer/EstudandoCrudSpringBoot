package com.hector.sistemapedido.repository;

import com.hector.sistemapedido.model.ItemsOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemsOrderRepository extends JpaRepository<ItemsOrder, Long> {
    List<ItemsOrder> findAllById(Long id);
}
