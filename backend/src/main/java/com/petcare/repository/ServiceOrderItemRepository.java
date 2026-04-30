package com.petcare.repository;

import com.petcare.entity.ServiceOrderItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderItemRepository extends JpaRepository<ServiceOrderItem, Long> {

    List<ServiceOrderItem> findByOrderId(Long orderId);
}
