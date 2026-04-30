package com.petcare.dto;

import com.petcare.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public class OrderDtos {

    public record CreateOrderRequest(@NotNull Long appointmentId, String notes) {}

    public record UpdateOrderStatusRequest(String notes) {}

    public record FinishOrderRequest(@NotNull PaymentMethod paymentMethod, boolean paid, String notes) {}
}
