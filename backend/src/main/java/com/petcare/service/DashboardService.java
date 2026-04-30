package com.petcare.service;

import com.petcare.entity.InventoryItem;
import com.petcare.entity.ServiceOrder;
import com.petcare.repository.AppointmentRepository;
import com.petcare.repository.InventoryItemRepository;
import com.petcare.repository.ServiceOrderRepository;
import com.petcare.repository.UserAccountRepository;
import com.petcare.vo.ViewObjects;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceOrderRepository serviceOrderRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final ViewMapper viewMapper;

    public DashboardService(
            AppointmentRepository appointmentRepository,
            ServiceOrderRepository serviceOrderRepository,
            InventoryItemRepository inventoryItemRepository,
            UserAccountRepository userAccountRepository,
            ViewMapper viewMapper) {
        this.appointmentRepository = appointmentRepository;
        this.serviceOrderRepository = serviceOrderRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.viewMapper = viewMapper;
    }

    public ViewObjects.DashboardView getDashboard() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        List<ServiceOrder> allOrders = serviceOrderRepository.findAllByOrderByCreatedAtDesc();
        BigDecimal revenue = allOrders.stream()
                .filter(order -> order.getCreatedAt().isAfter(start) && order.getCreatedAt().isBefore(end))
                .map(ServiceOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<String> hotServices = allOrders.stream()
                .collect(Collectors.groupingBy(order -> order.getAppointment().getServiceItem().getName(), Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();
        List<InventoryItem> lowStockItems = inventoryItemRepository.findAll().stream()
                .filter(item -> item.getStock() <= item.getLowStockThreshold())
                .toList();
        long promotionUsageCount = allOrders.stream().filter(order -> order.getPromotion() != null).count();
        return new ViewObjects.DashboardView(
                appointmentRepository.countByAppointmentTimeBetween(start, end),
                serviceOrderRepository.countByCreatedAtBetween(start, end),
                revenue,
                hotServices,
                lowStockItems.stream().map(viewMapper::toInventoryView).toList(),
                promotionUsageCount);
    }
}
