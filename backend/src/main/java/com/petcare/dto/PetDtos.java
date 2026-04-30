package com.petcare.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PetDtos {

    public record SavePetRequest(
            Long id,
            @NotBlank String name,
            @NotBlank String type,
            String breed,
            String gender,
            LocalDate birthday,
            BigDecimal weightKg,
            String notes,
            String avatarUrl) {}
}
