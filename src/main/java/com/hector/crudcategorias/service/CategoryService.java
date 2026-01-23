package com.hector.crudcategorias.service;

import com.hector.crudcategorias.model.Category;
import com.hector.crudcategorias.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    private CategoryRepository repository;

    public void verify(Category category){
        if (category.getName() == null || category.getName().isBlank()) {
            throw new RuntimeException("O nome nao pode ser vazio");
        }
    }

    public Category save(Category category){
        verify(category);
        return repository.save(category);
    }


    public Category desativate(Long id){
        Category category = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("produto nao encontrado"));


        if (!category.isActive()){
            throw new RuntimeException("A categoria ja esta desativada");

        }
        category.setActive(false);
        return repository.save(category);

    }

    public List<Category> listCategoryActive(){
        return repository.findByActiveTrue();
    }



}
