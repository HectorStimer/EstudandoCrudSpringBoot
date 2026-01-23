package com.hector.crudcategorias.repository;

import com.hector.crudcategorias.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long>{

    List<Category> findByActiveTrue();
}
