package com.petcare.repository;

import com.petcare.entity.PromotionCampaign;
import com.petcare.entity.PromotionStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionCampaignRepository extends JpaRepository<PromotionCampaign, Long> {

    List<PromotionCampaign> findByStatusOrderByCreatedAtDesc(PromotionStatus status);
}
