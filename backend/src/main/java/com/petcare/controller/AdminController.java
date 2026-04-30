package com.petcare.controller;

import com.petcare.common.ApiResponse;
import com.petcare.config.RequireRole;
import com.petcare.dto.AdminDtos;
import com.petcare.dto.OrderDtos;
import com.petcare.entity.AppointmentStatus;
import com.petcare.entity.OrderStatus;
import com.petcare.entity.Role;
import com.petcare.service.AdminService;
import com.petcare.service.AppointmentService;
import com.petcare.service.CatalogService;
import com.petcare.service.DashboardService;
import com.petcare.service.InventoryService;
import com.petcare.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequireRole({Role.STAFF, Role.ADMIN})
public class AdminController {

    private final AppointmentService appointmentService;
    private final OrderService orderService;
    private final CatalogService catalogService;
    private final InventoryService inventoryService;
    private final AdminService adminService;
    private final DashboardService dashboardService;

    public AdminController(
            AppointmentService appointmentService,
            OrderService orderService,
            CatalogService catalogService,
            InventoryService inventoryService,
            AdminService adminService,
            DashboardService dashboardService) {
        this.appointmentService = appointmentService;
        this.orderService = orderService;
        this.catalogService = catalogService;
        this.inventoryService = inventoryService;
        this.adminService = adminService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<?> dashboard() {
        return ApiResponse.ok(dashboardService.getDashboard());
    }

    @GetMapping("/appointments")
    public ApiResponse<?> appointments() {
        return ApiResponse.ok(appointmentService.listForCurrentUser(
                com.petcare.entity.UserAccount.builder().role(Role.STAFF).build()));
    }

    @PostMapping("/appointments/{appointmentId}/confirm")
    public ApiResponse<?> confirm(@PathVariable Long appointmentId) {
        return ApiResponse.ok("已确认", appointmentService.updateStatus(appointmentId, AppointmentStatus.CONFIRMED, null));
    }

    @PostMapping("/appointments/{appointmentId}/arrive")
    public ApiResponse<?> arrive(@PathVariable Long appointmentId) {
        return ApiResponse.ok("已到店", appointmentService.updateStatus(appointmentId, AppointmentStatus.ARRIVED, null));
    }

    @PostMapping("/orders")
    public ApiResponse<?> createOrder(@Valid @RequestBody OrderDtos.CreateOrderRequest request) {
        return ApiResponse.ok("开单成功", orderService.create(request));
    }

    @GetMapping("/orders")
    public ApiResponse<?> orders() {
        return ApiResponse.ok(orderService.list(com.petcare.entity.UserAccount.builder().role(Role.STAFF).build()));
    }

    @PostMapping("/orders/{orderId}/start")
    public ApiResponse<?> startOrder(@PathVariable Long orderId) {
        return ApiResponse.ok("服务中", orderService.updateStatus(orderId, OrderStatus.IN_SERVICE, null));
    }

    @PostMapping("/orders/{orderId}/payment")
    public ApiResponse<?> toPayment(@PathVariable Long orderId) {
        return ApiResponse.ok("待结算", orderService.updateStatus(orderId, OrderStatus.PENDING_PAYMENT, null));
    }

    @PostMapping("/orders/{orderId}/finish")
    public ApiResponse<?> finish(@PathVariable Long orderId, @Valid @RequestBody OrderDtos.FinishOrderRequest request) {
        return ApiResponse.ok("订单完成", orderService.finish(orderId, request));
    }

    @GetMapping("/services")
    public ApiResponse<?> services() {
        return ApiResponse.ok(catalogService.listServices());
    }

    @PostMapping("/services")
    @RequireRole(Role.ADMIN)
    public ApiResponse<?> saveService(@Valid @RequestBody AdminDtos.SaveServiceRequest request) {
        return ApiResponse.ok("保存成功", catalogService.saveService(request));
    }

    @GetMapping("/inventory/items")
    public ApiResponse<?> inventoryItems() {
        return ApiResponse.ok(inventoryService.listItems());
    }

    @GetMapping("/inventory/transactions")
    public ApiResponse<?> inventoryTransactions() {
        return ApiResponse.ok(inventoryService.listTransactions());
    }

    @PostMapping("/inventory/items")
    @RequireRole(Role.ADMIN)
    public ApiResponse<?> saveInventory(@Valid @RequestBody AdminDtos.SaveInventoryRequest request) {
        return ApiResponse.ok("保存成功", inventoryService.save(request));
    }

    @PostMapping("/inventory/adjust")
    @RequireRole(Role.ADMIN)
    public ApiResponse<?> adjustInventory(@Valid @RequestBody AdminDtos.InventoryAdjustRequest request) {
        return ApiResponse.ok("调整成功", inventoryService.adjust(request));
    }

    @GetMapping("/promotions")
    public ApiResponse<?> promotions() {
        return ApiResponse.ok(catalogService.listPromotions());
    }

    @PostMapping("/promotions")
    @RequireRole(Role.ADMIN)
    public ApiResponse<?> savePromotion(@Valid @RequestBody AdminDtos.SavePromotionRequest request) {
        return ApiResponse.ok("保存成功", catalogService.savePromotion(request));
    }

    @GetMapping("/users")
    @RequireRole(Role.ADMIN)
    public ApiResponse<?> users() {
        return ApiResponse.ok(adminService.listUsers());
    }

    @PostMapping("/users")
    @RequireRole(Role.ADMIN)
    public ApiResponse<?> saveUser(@Valid @RequestBody AdminDtos.SaveUserRequest request) {
        return ApiResponse.ok("保存成功", adminService.saveUser(request));
    }
}
