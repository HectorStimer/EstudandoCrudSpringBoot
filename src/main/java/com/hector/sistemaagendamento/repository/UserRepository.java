package com.hector.sistemaagendamento.repository;

import com.hector.sistemaagendamento.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hector.sistemaagendamento.model.User.UserType;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findAllByType(UserType type);
}
