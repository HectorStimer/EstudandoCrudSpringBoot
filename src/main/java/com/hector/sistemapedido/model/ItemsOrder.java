package com.hector.sistemapedido.model;

import jakarta.persistence.*;

@Entity
@Table(name="ItemsOrder")
public class ItemsOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private int amount;
    @Column(nullable = false)
    private float unitPrice;

    @ManyToOne
    @JoinColumn(name="product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name="Order_id", nullable = false)
    private Order order;

    protected ItemsOrder(){}

    public ItemsOrder(int amount,
                       float unitPrice,
                       Product product,
                       Order order
                       ){
        this.amount = amount;
        this.unitPrice = unitPrice;
        this.product=product;
        this.order=order;

    }


    public Long getId(){
        return id;
    }



    public int getAmount(){
        return amount;
    }
    public void setAmount(int amount){
        this.amount = amount;
    }



    public float getUnitPrice(){
        return unitPrice;
    }
    public void setUnitPrice(float unitPrice){
        this.unitPrice = unitPrice;
    }



    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }



    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }
}
