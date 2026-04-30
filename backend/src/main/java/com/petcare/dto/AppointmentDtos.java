package com.petcare.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class AppointmentDtos {

    public record CreateAppointmentRequest(
            @NotNull Long petId,
            @NotNull Long serviceItemId,
            Long promotionId,
            @NotNull @Future(message = "预约时间必须晚于当前时间") LocalDateTime appointmentTime,
            String notes) {}

    public record UpdateStatusRequest(String notes) {}
}
