package com.petcare.service;

import com.petcare.dto.AdminDtos;
import com.petcare.entity.InventoryItem;
import com.petcare.entity.PromotionCampaign;
import com.petcare.entity.PromotionStatus;
import com.petcare.entity.ServiceItem;
import com.petcare.repository.InventoryItemRepository;
import com.petcare.repository.PromotionCampaignRepository;
import com.petcare.repository.ServiceItemRepository;
import com.petcare.vo.ViewObjects;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {

    private final ServiceItemRepository serviceItemRepository;
    private final PromotionCampaignRepository promotionCampaignRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final ViewMapper viewMapper;

    public CatalogService(
            ServiceItemRepository serviceItemRepository,
            PromotionCampaignRepository promotionCampaignRepository,
            InventoryItemRepository inventoryItemRepository,
            ViewMapper viewMapper) {
        this.serviceItemRepository = serviceItemRepository;
        this.promotionCampaignRepository = promotionCampaignRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.viewMapper = viewMapper;
    }

    public ViewObjects.HomeView getHome() {
        return new ViewObjects.HomeView(
                serviceItemRepository.findAllByOrderByCreatedAtDesc().stream().map(viewMapper::toServiceView).toList(),
                promotionCampaignRepository.findByStatusOrderByCreatedAtDesc(PromotionStatus.ONLINE).stream()
                        .map(viewMapper::toPromotionView)
                        .toList());
    }

    public List<?> listServices() {
        return serviceItemRepository.findAllByOrderByCreatedAtDesc().stream().map(viewMapper::toServiceView).toList();
    }

    public List<?> listPromotions() {
        return promotionCampaignRepository.findAll().stream().map(viewMapper::toPromotionView).toList();
    }

    @Transactional
    public Object saveService(AdminDtos.SaveServiceRequest request) {
        ServiceItem serviceItem = request.id() == null
                ? new ServiceItem()
                : serviceItemRepository.findById(request.id()).orElseThrow();
        InventoryItem inventoryItem = request.inventoryItemId() == null
                ? null
                : inventoryItemRepository.findById(request.inventoryItemId()).orElseThrow();
        serviceItem.setName(request.name());
        serviceItem.setDescription(request.description());
        serviceItem.setPrice(request.price());
        serviceItem.setImageUrl(request.imageUrl());
        serviceItem.setInventoryItem(inventoryItem);
        serviceItem.setInventoryUsage(request.inventoryUsage());
        return viewMapper.toServiceView(serviceItemRepository.save(serviceItem));
    }

    @Transactional
    public Object savePromotion(AdminDtos.SavePromotionRequest request) {
        PromotionCampaign campaign = request.id() == null
                ? new PromotionCampaign()
                : promotionCampaignRepository.findById(request.id()).orElseThrow();
        campaign.setName(request.name());
        campaign.setDescription(request.description());
        campaign.setDiscountAmount(request.discountAmount());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        campaign.setStatus(request.status());
        campaign.setCoverUrl(request.coverUrl());
        return viewMapper.toPromotionView(promotionCampaignRepository.save(campaign));
    }
}
