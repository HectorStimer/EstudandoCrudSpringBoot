package com.hector.sistemapedido.model;


import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name="Orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDate date;
    @Column(nullable = false)
    private float total;

    @ManyToOne
    @JoinColumn(name="client_id", nullable = false)
    private Client client;

    protected Order(){}

    public Order(
            LocalDate date,
            float total,
            Client client
    ){
        this.date=date;
        this.total=total;
        this.client = client;
    }



    public Long getId() {
        return id;
    }

    public LocalDate getDate(){
        return date;
    }

    public void setDate(LocalDate date){
        this.date = date;
    }

    public float getTotal(){
        return total;
    }
    public void setTotal(float total){
        this.total = total;
    }
    public Client getClient(){
        return client;
    }
    public void setClient(Client client){
        this.client=client;
    }

}
