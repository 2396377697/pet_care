package com.petcare.controller;

import com.petcare.common.ApiResponse;
import com.petcare.config.AuthInterceptor;
import com.petcare.config.RequireRole;
import com.petcare.dto.AppointmentDtos;
import com.petcare.dto.PetDtos;
import com.petcare.entity.Role;
import com.petcare.entity.UserAccount;
import com.petcare.service.AppointmentService;
import com.petcare.service.OrderService;
import com.petcare.service.PetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequireRole(Role.CUSTOMER)
public class ClientController {

    private final PetService petService;
    private final AppointmentService appointmentService;
    private final OrderService orderService;

    public ClientController(PetService petService, AppointmentService appointmentService, OrderService orderService) {
        this.petService = petService;
        this.appointmentService = appointmentService;
        this.orderService = orderService;
    }

    @GetMapping("/api/client/pets")
    public ApiResponse<?> pets(HttpServletRequest request) {
        UserAccount user = AuthInterceptor.currentUser(request);
        return ApiResponse.ok(petService.listByOwner(user.getId()));
    }

    @PostMapping("/api/client/pets")
    public ApiResponse<?> savePet(@Valid @RequestBody PetDtos.SavePetRequest body, HttpServletRequest request) {
        UserAccount user = AuthInterceptor.currentUser(request);
        return ApiResponse.ok("保存成功", petService.save(user, body));
    }

    @DeleteMapping("/api/client/pets/{petId}")
    public ApiResponse<?> deletePet(@PathVariable Long petId, HttpServletRequest request) {
        petService.delete(AuthInterceptor.currentUser(request), petId);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping("/api/client/appointments")
    public ApiResponse<?> appointments(HttpServletRequest request) {
        return ApiResponse.ok(appointmentService.listForCurrentUser(AuthInterceptor.currentUser(request)));
    }

    @PostMapping("/api/client/appointments")
    public ApiResponse<?> createAppointment(
            @Valid @RequestBody AppointmentDtos.CreateAppointmentRequest body, HttpServletRequest request) {
        return ApiResponse.ok("预约成功", appointmentService.create(AuthInterceptor.currentUser(request), body));
    }

    @PostMapping("/api/client/appointments/{appointmentId}/cancel")
    public ApiResponse<?> cancelAppointment(@PathVariable Long appointmentId, HttpServletRequest request) {
        return ApiResponse.ok("已取消", appointmentService.cancel(AuthInterceptor.currentUser(request), appointmentId));
    }

    @GetMapping("/api/client/orders")
    public ApiResponse<?> orders(HttpServletRequest request) {
        return ApiResponse.ok(orderService.list(AuthInterceptor.currentUser(request)));
    }
}
