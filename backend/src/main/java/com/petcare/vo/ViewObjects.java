package com.petcare.vo;

import com.petcare.entity.AppointmentStatus;
import com.petcare.entity.InventoryStatus;
import com.petcare.entity.OrderStatus;
import com.petcare.entity.PaymentMethod;
import com.petcare.entity.PromotionStatus;
import com.petcare.entity.Role;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ViewObjects {

    public record UserView(Long id, String username, String displayName, String phone, String email, Role role) {}

    public record PetView(
            Long id,
            String name,
            String type,
            String breed,
            String gender,
            LocalDate birthday,
            BigDecimal weightKg,
            String notes,
            String avatarUrl) {}

    public record ServiceView(
            Long id,
            String name,
            String description,
            BigDecimal price,
            String imageUrl,
            Long inventoryItemId,
            Integer inventoryUsage) {}

    public record PromotionView(
            Long id,
            String name,
            String description,
            BigDecimal discountAmount,
            LocalDate startDate,
            LocalDate endDate,
            PromotionStatus status,
            String coverUrl) {}

    public record AppointmentView(
            Long id,
            LocalDateTime appointmentTime,
            AppointmentStatus status,
            String notes,
            PetView pet,
            ServiceView serviceItem,
            PromotionView promotion,
            UserView customer) {}

    public record OrderItemView(Long id, ServiceView serviceItem, BigDecimal price, Integer quantity) {}

    public record OrderView(
            Long id,
            OrderStatus status,
            BigDecimal totalAmount,
            PaymentMethod paymentMethod,
            Boolean paid,
            String notes,
            LocalDateTime createdAt,
            AppointmentView appointment,
            PromotionView promotion,
            List<OrderItemView> items) {}

    public record InventoryView(
            Long id,
            String name,
            String category,
            Integer stock,
            Integer lowStockThreshold,
            BigDecimal unitCost,
            String unit,
            InventoryStatus status) {}

    public record InventoryTransactionView(
            Long id,
            Long inventoryItemId,
            String inventoryItemName,
            Integer quantity,
            String type,
            String reason,
            LocalDateTime createdAt) {}

    public record DashboardView(
            long todayAppointments,
            long todayOrders,
            BigDecimal todayRevenue,
            List<String> hotServices,
            List<InventoryView> lowStockItems,
            long promotionUsageCount) {}

    public record HomeView(
            List<ServiceView> services,
            List<PromotionView> promotions) {}
}
