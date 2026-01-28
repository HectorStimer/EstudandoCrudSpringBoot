package com.hector.sistemaagendamento.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.hector.sistemaagendamento.model.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;

public interface AppointmentRepository extends JpaRepository<Appointment, Long>{
    boolean existsByProviderIdAndDateAndHour(Long providerId, LocalDate date, LocalTime hour);
}
