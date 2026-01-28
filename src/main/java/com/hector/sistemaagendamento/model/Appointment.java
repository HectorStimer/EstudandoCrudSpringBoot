package com.hector.sistemaagendamento.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name="appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDate date;
    @Column(nullable = false)
    private LocalTime hour;

    @ManyToOne
    @JoinColumn(name="client_id", nullable=false)
    private User client;

    @ManyToOne
    @JoinColumn(name="provider_id", nullable = false)
    private User provider;





    protected Appointment(){}


    public Appointment(
            LocalDate date,
            LocalTime hour,
            User client,
            User provider
    ) {
        this.date = date;
        this.hour = hour;
        this.client = client;
        this.provider = provider;
    }





    public Long getId(){
        return id;
    }




    public LocalDate getDate(){
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }





    public LocalTime getHour() {
        return hour;
    }
    public void setHour(LocalTime hour){
        this.hour= hour;
    }





    public User getClient(){
        return client;
    }
    public void setClient(User client){
        this.client=client;
    }




    public User getProvider(){
        return provider;
    }
    public void setProvider(User provider){
        this.provider = provider;
    }
}
