package com.hector.sistemapedido.repository;

import com.hector.sistemapedido.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
