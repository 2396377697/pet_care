package com.petcare.dto;

import com.petcare.entity.InventoryStatus;
import com.petcare.entity.PromotionStatus;
import com.petcare.entity.Role;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class AdminDtos {

    public record SaveServiceRequest(
            Long id,
            @NotBlank String name,
            String description,
            @NotNull BigDecimal price,
            String imageUrl,
            Long inventoryItemId,
            Integer inventoryUsage) {}

    public record SaveInventoryRequest(
            Long id,
            @NotBlank String name,
            String category,
            @NotNull @Min(0) Integer stock,
            @NotNull @Min(0) Integer lowStockThreshold,
            BigDecimal unitCost,
            String unit,
            @NotNull InventoryStatus status) {}

    public record InventoryAdjustRequest(@NotNull Long itemId, Integer quantity, @NotBlank String type, String reason) {}

    public record SavePromotionRequest(
            Long id,
            @NotBlank String name,
            String description,
            @NotNull BigDecimal discountAmount,
            LocalDate startDate,
            LocalDate endDate,
            @NotNull PromotionStatus status,
            String coverUrl) {}

    public record SaveUserRequest(
            Long id,
            @NotBlank String username,
            String password,
            @NotBlank String displayName,
            @NotBlank String phone,
            String email,
            @NotNull Role role) {}
}
