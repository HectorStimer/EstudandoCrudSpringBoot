package com.hector.sistemapedido.model;

import jakarta.persistence.*;

@Entity
@Table(name="clients")
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
    @Column(nullable= false)
    private String name;
    @Column(nullable = false)
    private String email;

    protected Client(){}

    public Client(String email, String name){
        this.email=email;
        this.name=name;
    }

    public Long getId() {
        return id;
    }

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email = email;
    }
}
