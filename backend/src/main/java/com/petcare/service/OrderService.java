package com.petcare.service;

import com.petcare.common.BizException;
import com.petcare.dto.OrderDtos;
import com.petcare.entity.Appointment;
import com.petcare.entity.AppointmentStatus;
import com.petcare.entity.InventoryItem;
import com.petcare.entity.OrderStatus;
import com.petcare.entity.ServiceItem;
import com.petcare.entity.ServiceOrder;
import com.petcare.entity.ServiceOrderItem;
import com.petcare.entity.UserAccount;
import com.petcare.repository.AppointmentRepository;
import com.petcare.repository.ServiceOrderItemRepository;
import com.petcare.repository.ServiceOrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceOrderRepository serviceOrderRepository;
    private final ServiceOrderItemRepository serviceOrderItemRepository;
    private final InventoryService inventoryService;
    private final ViewMapper viewMapper;

    public OrderService(
            AppointmentRepository appointmentRepository,
            ServiceOrderRepository serviceOrderRepository,
            ServiceOrderItemRepository serviceOrderItemRepository,
            InventoryService inventoryService,
            ViewMapper viewMapper) {
        this.appointmentRepository = appointmentRepository;
        this.serviceOrderRepository = serviceOrderRepository;
        this.serviceOrderItemRepository = serviceOrderItemRepository;
        this.inventoryService = inventoryService;
        this.viewMapper = viewMapper;
    }

    @Transactional
    public Object create(OrderDtos.CreateOrderRequest request) {
        Appointment appointment = appointmentRepository.findById(request.appointmentId())
                .orElseThrow(() -> new BizException("预约不存在"));
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BizException("已取消预约不能转单");
        }
        serviceOrderRepository.findByAppointmentId(appointment.getId()).ifPresent(item -> {
            throw new BizException("该预约已生成订单");
        });
        ServiceItem serviceItem = appointment.getServiceItem();
        BigDecimal total = serviceItem.getPrice();
        if (appointment.getPromotion() != null) {
            total = total.subtract(appointment.getPromotion().getDiscountAmount());
            if (total.signum() < 0) {
                total = BigDecimal.ZERO;
            }
        }
        ServiceOrder order = ServiceOrder.builder()
                .appointment(appointment)
                .customer(appointment.getCustomer())
                .pet(appointment.getPet())
                .promotion(appointment.getPromotion())
                .status(OrderStatus.PENDING_SERVICE)
                .totalAmount(total)
                .paid(false)
                .notes(request.notes())
                .build();
        order = serviceOrderRepository.save(order);
        serviceOrderItemRepository.save(ServiceOrderItem.builder()
                .order(order)
                .serviceItem(serviceItem)
                .price(serviceItem.getPrice())
                .quantity(1)
                .build());
        appointment.setStatus(AppointmentStatus.ARRIVED);
        appointmentRepository.save(appointment);
        return viewMapper.toOrderView(order, serviceOrderItemRepository.findByOrderId(order.getId()));
    }

    public List<?> list(UserAccount user) {
        List<ServiceOrder> orders = user.getRole().name().equals("CUSTOMER")
                ? serviceOrderRepository.findByCustomerIdOrderByCreatedAtDesc(user.getId())
                : serviceOrderRepository.findAllByOrderByCreatedAtDesc();
        return orders.stream()
                .map(order -> viewMapper.toOrderView(order, serviceOrderItemRepository.findByOrderId(order.getId())))
                .toList();
    }

    @Transactional
    public Object updateStatus(Long orderId, OrderStatus status, String notes) {
        ServiceOrder order = serviceOrderRepository.findById(orderId).orElseThrow(() -> new BizException("订单不存在"));
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new BizException("已完成订单不能重复流转");
        }
        order.setStatus(status);
        if (notes != null && !notes.isBlank()) {
            order.setNotes(notes);
        }
        return viewMapper.toOrderView(serviceOrderRepository.save(order), serviceOrderItemRepository.findByOrderId(orderId));
    }

    @Transactional
    public Object finish(Long orderId, OrderDtos.FinishOrderRequest request) {
        ServiceOrder order = serviceOrderRepository.findById(orderId).orElseThrow(() -> new BizException("订单不存在"));
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new BizException("订单已完成");
        }
        List<ServiceOrderItem> items = serviceOrderItemRepository.findByOrderId(orderId);
        for (ServiceOrderItem item : items) {
            InventoryItem inventoryItem = item.getServiceItem().getInventoryItem();
            Integer usage = item.getServiceItem().getInventoryUsage();
            if (inventoryItem != null && usage != null && usage > 0) {
                inventoryService.consume(inventoryItem, usage * item.getQuantity(), "订单#" + orderId + "服务耗材扣减");
            }
        }
        order.setStatus(OrderStatus.COMPLETED);
        order.setPaymentMethod(request.paymentMethod());
        order.setPaid(request.paid());
        order.setNotes(request.notes());
        order.getAppointment().setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(order.getAppointment());
        return viewMapper.toOrderView(serviceOrderRepository.save(order), items);
    }
}
