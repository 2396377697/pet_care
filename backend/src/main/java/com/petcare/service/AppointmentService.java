package com.petcare.service;

import com.petcare.common.BizException;
import com.petcare.dto.AppointmentDtos;
import com.petcare.entity.Appointment;
import com.petcare.entity.AppointmentStatus;
import com.petcare.entity.PetProfile;
import com.petcare.entity.PromotionCampaign;
import com.petcare.entity.Role;
import com.petcare.entity.ServiceItem;
import com.petcare.entity.UserAccount;
import com.petcare.repository.AppointmentRepository;
import com.petcare.repository.PromotionCampaignRepository;
import com.petcare.repository.ServiceItemRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PetService petService;
    private final ServiceItemRepository serviceItemRepository;
    private final PromotionCampaignRepository promotionCampaignRepository;
    private final ViewMapper viewMapper;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PetService petService,
            ServiceItemRepository serviceItemRepository,
            PromotionCampaignRepository promotionCampaignRepository,
            ViewMapper viewMapper) {
        this.appointmentRepository = appointmentRepository;
        this.petService = petService;
        this.serviceItemRepository = serviceItemRepository;
        this.promotionCampaignRepository = promotionCampaignRepository;
        this.viewMapper = viewMapper;
    }

    @Transactional
    public Object create(UserAccount customer, AppointmentDtos.CreateAppointmentRequest request) {
        PetProfile pet = petService.getOwnedPet(customer, request.petId());
        ServiceItem serviceItem = serviceItemRepository.findById(request.serviceItemId())
                .orElseThrow(() -> new BizException("服务项目不存在"));
        PromotionCampaign promotion = request.promotionId() == null
                ? null
                : promotionCampaignRepository.findById(request.promotionId())
                        .orElseThrow(() -> new BizException("活动不存在"));
        LocalDateTime slotStart = request.appointmentTime().minusMinutes(59);
        LocalDateTime slotEnd = request.appointmentTime().plusMinutes(59);
        boolean exists = appointmentRepository.existsByPetIdAndAppointmentTimeBetweenAndStatusIn(
                request.petId(),
                slotStart,
                slotEnd,
                List.of(AppointmentStatus.PENDING_CONFIRMATION, AppointmentStatus.CONFIRMED, AppointmentStatus.ARRIVED));
        if (exists) {
            throw new BizException("该宠物在相近时间已有预约");
        }
        Appointment appointment = Appointment.builder()
                .customer(customer)
                .pet(pet)
                .serviceItem(serviceItem)
                .promotion(promotion)
                .appointmentTime(request.appointmentTime())
                .status(AppointmentStatus.PENDING_CONFIRMATION)
                .notes(request.notes())
                .build();
        return viewMapper.toAppointmentView(appointmentRepository.save(appointment));
    }

    public List<?> listForCurrentUser(UserAccount user) {
        if (user.getRole() == Role.CUSTOMER) {
            return appointmentRepository.findByCustomerIdOrderByAppointmentTimeDesc(user.getId()).stream()
                    .map(viewMapper::toAppointmentView)
                    .toList();
        }
        return appointmentRepository.findAllByOrderByAppointmentTimeDesc().stream()
                .map(viewMapper::toAppointmentView)
                .toList();
    }

    @Transactional
    public Object cancel(UserAccount user, Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new BizException("预约不存在"));
        if (!appointment.getCustomer().getId().equals(user.getId())) {
            throw new BizException("只能取消自己的预约");
        }
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BizException("已完成预约不能取消");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return viewMapper.toAppointmentView(appointmentRepository.save(appointment));
    }

    @Transactional
    public Object updateStatus(Long appointmentId, AppointmentStatus status, String notes) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new BizException("预约不存在"));
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BizException("已取消预约不能继续操作");
        }
        appointment.setStatus(status);
        if (notes != null && !notes.isBlank()) {
            appointment.setNotes(notes);
        }
        return viewMapper.toAppointmentView(appointmentRepository.save(appointment));
    }
}
