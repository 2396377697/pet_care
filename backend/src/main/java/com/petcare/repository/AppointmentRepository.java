package com.petcare.repository;

import com.petcare.entity.Appointment;
import com.petcare.entity.AppointmentStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByCustomerIdOrderByAppointmentTimeDesc(Long customerId);

    List<Appointment> findAllByOrderByAppointmentTimeDesc();

    long countByAppointmentTimeBetween(LocalDateTime start, LocalDateTime end);

    boolean existsByPetIdAndAppointmentTimeBetweenAndStatusIn(
            Long petId, LocalDateTime start, LocalDateTime end, List<AppointmentStatus> statuses);
}
