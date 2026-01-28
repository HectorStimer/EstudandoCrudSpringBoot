package com.hector.sistemaagendamento.Service;

import com.hector.sistemaagendamento.dto.CreateAppointmentDTO;
import com.hector.sistemaagendamento.dto.UpdateAppointmentDTO;
import com.hector.sistemaagendamento.exception.InvalidAppointmentException;
import com.hector.sistemaagendamento.exception.ResourceNotFoundException;
import com.hector.sistemaagendamento.model.Appointment;
import com.hector.sistemaagendamento.model.User;
import com.hector.sistemaagendamento.repository.AppointmentRepository;
import com.hector.sistemaagendamento.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);
    
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, UserRepository userRepository){
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    public void verifyAppointmentPast(LocalDate date, LocalTime hour) {
        LocalDateTime appointmentDateTime = LocalDateTime.of(date, hour);
        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            logger.warn("Attempted to create appointment in the past: {}", appointmentDateTime);
            throw new InvalidAppointmentException("Appointments cannot be made in the past");
        }
    }

    public void verifyProviderAppointment(Long providerId, LocalDate date, LocalTime hour){
        boolean exists = appointmentRepository
                .existsByProviderIdAndDateAndHour(providerId, date, hour);

        if(exists){
            logger.warn("Provider {} already has appointment on {} at {}", providerId, date, hour);
            throw new InvalidAppointmentException("This provider already has an appointment at this time");
        }
    }





    public Appointment save(CreateAppointmentDTO dto){
        logger.info("Creating appointment for client {} with provider {}", dto.clientId(), dto.providerId());
        
        User client = userRepository.findById(dto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));

        User provider = userRepository.findById(dto.providerId())
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

        verifyAppointmentPast(dto.date(), dto.hour());
        verifyProviderAppointment(provider.getId(), dto.date(), dto.hour());

        Appointment appointment = new Appointment(dto.date(), dto.hour(), client, provider);
        return appointmentRepository.save(appointment);
    }





    public Appointment findById(Long id){
        logger.info("Fetching appointment with id: {}", id);
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
    }





    public List<Appointment> listAll(){
        logger.info("Fetching all appointments");
        return appointmentRepository.findAll();
    }






    public void deleteAppointmentById(Long id){
        logger.info("Deleting appointment with id: {}", id);
        if(!appointmentRepository.existsById(id)){
            throw new ResourceNotFoundException("Appointment not found with id: " + id);
        }
        appointmentRepository.deleteById(id);
    }




    public Appointment update(Long id, UpdateAppointmentDTO dto) {
        logger.info("Updating appointment with id: {}", id);
        
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        User client = userRepository.findById(dto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));

        User provider = userRepository.findById(dto.providerId())
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

        verifyAppointmentPast(dto.date(), dto.hour());
        verifyProviderAppointment(dto.providerId(), dto.date(), dto.hour());

        appointment.setDate(dto.date());
        appointment.setHour(dto.hour());
        appointment.setClient(client);
        appointment.setProvider(provider);

        return appointmentRepository.save(appointment);
    }
}
