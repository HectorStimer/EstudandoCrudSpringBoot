package com.hector.projeto1.controller;

import com.hector.projeto1.model.Tarefa;
import com.hector.projeto1.service.TarefaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Tarefas")



public class TarefaController {
    @Autowired
    private TarefaService service;

    @PostMapping
    public Tarefa criar(@RequestBody Tarefa tarefa){
        return service.salvar(tarefa);

    }
}
