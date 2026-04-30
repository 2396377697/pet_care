package com.petcare.repository;

import com.petcare.entity.OrderStatus;
import com.petcare.entity.ServiceOrder;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {

    List<ServiceOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<ServiceOrder> findAllByOrderByCreatedAtDesc();

    Optional<ServiceOrder> findByAppointmentId(Long appointmentId);

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    List<ServiceOrder> findTop10ByStatusOrderByCreatedAtDesc(OrderStatus status);
}
