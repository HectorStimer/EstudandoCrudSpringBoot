package com.hector.sistemapedido.model;

import jakarta.persistence.*;

@Entity
@Table(name="products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private float price;
    @Column(nullable= false)
    private int stock;

    protected Product(){}

    public Product(String name, float price, int stock){
        this.name= name;
        this.price=price;
        this.stock= stock;
    }


    public Long getId(){
        return id;
    }

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
    public float getPrice(){
        return price;
    }

    public void setPrice(float price){
        this.price=price;
    }

    public int getStock(){
        return stock;
    }
    public void setStock(int stock){
        this.stock=stock;
    }




}
