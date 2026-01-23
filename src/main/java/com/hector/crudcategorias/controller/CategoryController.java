package com.hector.crudcategorias.controller;


import com.hector.crudcategorias.model.Category;
import com.hector.crudcategorias.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    @Autowired
    private CategoryService service;

    @PostMapping
    public Category create(@RequestBody Category category){
        return service.save(category);
    }

    @GetMapping("/actives")
    public List<Category> listActive(){
        return service.listCategoryActive();
    }

    @PatchMapping("/categories/{id}/desativate")
    public Category desativateCategory(Long id){
        return service.desativate(id);
    }



}
