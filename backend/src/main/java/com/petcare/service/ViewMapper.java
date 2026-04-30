package com.petcare.service;

import com.petcare.entity.Appointment;
import com.petcare.entity.InventoryItem;
import com.petcare.entity.InventoryTransaction;
import com.petcare.entity.PetProfile;
import com.petcare.entity.PromotionCampaign;
import com.petcare.entity.ServiceItem;
import com.petcare.entity.ServiceOrder;
import com.petcare.entity.ServiceOrderItem;
import com.petcare.entity.UserAccount;
import com.petcare.vo.ViewObjects;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ViewMapper {

    public ViewObjects.UserView toUserView(UserAccount user) {
        return new ViewObjects.UserView(
                user.getId(), user.getUsername(), user.getDisplayName(), user.getPhone(), user.getEmail(), user.getRole());
    }

    public ViewObjects.PetView toPetView(PetProfile pet) {
        return new ViewObjects.PetView(
                pet.getId(),
                pet.getName(),
                pet.getType(),
                pet.getBreed(),
                pet.getGender(),
                pet.getBirthday(),
                pet.getWeightKg(),
                pet.getNotes(),
                pet.getAvatarUrl());
    }

    public ViewObjects.ServiceView toServiceView(ServiceItem item) {
        return new ViewObjects.ServiceView(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getImageUrl(),
                item.getInventoryItem() == null ? null : item.getInventoryItem().getId(),
                item.getInventoryUsage());
    }

    public ViewObjects.PromotionView toPromotionView(PromotionCampaign campaign) {
        if (campaign == null) {
            return null;
        }
        return new ViewObjects.PromotionView(
                campaign.getId(),
                campaign.getName(),
                campaign.getDescription(),
                campaign.getDiscountAmount(),
                campaign.getStartDate(),
                campaign.getEndDate(),
                campaign.getStatus(),
                campaign.getCoverUrl());
    }

    public ViewObjects.AppointmentView toAppointmentView(Appointment appointment) {
        return new ViewObjects.AppointmentView(
                appointment.getId(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getNotes(),
                toPetView(appointment.getPet()),
                toServiceView(appointment.getServiceItem()),
                toPromotionView(appointment.getPromotion()),
                toUserView(appointment.getCustomer()));
    }

    public ViewObjects.OrderView toOrderView(ServiceOrder order, List<ServiceOrderItem> items) {
        List<ViewObjects.OrderItemView> itemViews = items.stream()
                .map(item -> new ViewObjects.OrderItemView(
                        item.getId(), toServiceView(item.getServiceItem()), item.getPrice(), item.getQuantity()))
                .toList();
        return new ViewObjects.OrderView(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getPaymentMethod(),
                order.getPaid(),
                order.getNotes(),
                order.getCreatedAt(),
                toAppointmentView(order.getAppointment()),
                toPromotionView(order.getPromotion()),
                itemViews);
    }

    public ViewObjects.InventoryView toInventoryView(InventoryItem item) {
        return new ViewObjects.InventoryView(
                item.getId(),
                item.getName(),
                item.getCategory(),
                item.getStock(),
                item.getLowStockThreshold(),
                item.getUnitCost(),
                item.getUnit(),
                item.getStatus());
    }

    public ViewObjects.InventoryTransactionView toTransactionView(InventoryTransaction transaction) {
        return new ViewObjects.InventoryTransactionView(
                transaction.getId(),
                transaction.getInventoryItem().getId(),
                transaction.getInventoryItem().getName(),
                transaction.getQuantity(),
                transaction.getType(),
                transaction.getReason(),
                transaction.getCreatedAt());
    }
}
