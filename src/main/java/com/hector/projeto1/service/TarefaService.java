package com.hector.projeto1.service;

import com.hector.projeto1.model.Tarefa;
import com.hector.projeto1.repository.TarefaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TarefaService {

    @Autowired
    private TarefaRepository repository;

    public Tarefa salvar(Tarefa tarefa){
        return repository.save(tarefa);

    }

    public List<Tarefa> listar(){
        return repository.findAll();
    }

}
