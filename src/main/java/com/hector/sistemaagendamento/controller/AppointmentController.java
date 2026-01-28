package com.hector.sistemaagendamento.controller;

import com.hector.sistemaagendamento.Service.AppointmentService;
import com.hector.sistemaagendamento.dto.AppointmentResponseDTO;
import com.hector.sistemaagendamento.dto.CreateAppointmentDTO;
import com.hector.sistemaagendamento.dto.UpdateAppointmentDTO;
import com.hector.sistemaagendamento.model.Appointment;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    private final AppointmentService service;

    public AppointmentController(AppointmentService service){
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponseDTO> create(@Valid @RequestBody CreateAppointmentDTO dto){
        Appointment appointment = service.save(dto);
        AppointmentResponseDTO response = new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getDate(),
                appointment.getHour(),
                appointment.getClient().getId(),
                appointment.getProvider().getId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponseDTO> getById(@PathVariable Long id){
        Appointment appointment = service.findById(id);
        AppointmentResponseDTO response = new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getDate(),
                appointment.getHour(),
                appointment.getClient().getId(),
                appointment.getProvider().getId()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponseDTO>> listAll(){
        List<Appointment> appointments = service.listAll();
        List<AppointmentResponseDTO> response = appointments.stream()
                .map(a -> new AppointmentResponseDTO(
                        a.getId(),
                        a.getDate(),
                        a.getHour(),
                        a.getClient().getId(),
                        a.getProvider().getId()
                ))
                .toList();
        return ResponseEntity.ok(response);
    }


    @PutMapping("/{id}")
    public ResponseEntity<AppointmentResponseDTO> update(@PathVariable Long id,
                                                        @Valid @RequestBody UpdateAppointmentDTO dto){
        Appointment appointment = service.update(id, dto);
        AppointmentResponseDTO response = new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getDate(),
                appointment.getHour(),
                appointment.getClient().getId(),
                appointment.getProvider().getId()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.deleteAppointmentById(id);
        return ResponseEntity.noContent().build();
    }



}
