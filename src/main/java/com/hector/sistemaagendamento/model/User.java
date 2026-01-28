package com.hector.sistemaagendamento.model;


import jakarta.persistence.*;

@Entity
@Table(name= "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserType type;

    protected User(){}


    public User(String name, String email, UserType type) {
        this.name = name;
        this.email = email;
        this.type = type;
    }


    public enum UserType{
        CLIENT,
        PROVIDER
    }

    public Long getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name=name;
    }

    public String getEmail(){
        return email;
    }

    public void setEmail(String email){
        this.email=email;
    }

    public UserType getType() {
        return type;
    }

    public boolean isClient(){
        return this.type == UserType.CLIENT;
    }

    public boolean isProvider(){
        return this.type == UserType.PROVIDER;
    }


}
