package com.petcare.config;

import com.petcare.entity.InventoryItem;
import com.petcare.entity.InventoryStatus;
import com.petcare.entity.PetProfile;
import com.petcare.entity.PromotionCampaign;
import com.petcare.entity.PromotionStatus;
import com.petcare.entity.Role;
import com.petcare.entity.ServiceItem;
import com.petcare.entity.UserAccount;
import com.petcare.repository.InventoryItemRepository;
import com.petcare.repository.PetProfileRepository;
import com.petcare.repository.PromotionCampaignRepository;
import com.petcare.repository.ServiceItemRepository;
import com.petcare.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final PetProfileRepository petProfileRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final PromotionCampaignRepository promotionCampaignRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataInitializer(
            UserAccountRepository userAccountRepository,
            PetProfileRepository petProfileRepository,
            InventoryItemRepository inventoryItemRepository,
            ServiceItemRepository serviceItemRepository,
            PromotionCampaignRepository promotionCampaignRepository) {
        this.userAccountRepository = userAccountRepository;
        this.petProfileRepository = petProfileRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.promotionCampaignRepository = promotionCampaignRepository;
    }

    @Override
    public void run(String... args) {
        if (userAccountRepository.count() > 0) {
            return;
        }

        UserAccount admin = userAccountRepository.save(UserAccount.builder()
                .username("admin")
                .password(encoder.encode("admin123"))
                .displayName("系统管理员")
                .phone("13800000001")
                .email("admin@petcare.local")
                .role(Role.ADMIN)
                .build());

        UserAccount staff = userAccountRepository.save(UserAccount.builder()
                .username("staff")
                .password(encoder.encode("staff123"))
                .displayName("前台员工")
                .phone("13800000002")
                .email("staff@petcare.local")
                .role(Role.STAFF)
                .build());

        UserAccount customer = userAccountRepository.save(UserAccount.builder()
                .username("customer")
                .password(encoder.encode("customer123"))
                .displayName("演示客户")
                .phone("13800000003")
                .email("customer@petcare.local")
                .role(Role.CUSTOMER)
                .build());

        InventoryItem shampoo = inventoryItemRepository.save(InventoryItem.builder()
                .name("舒敏洗护液")
                .category("洗护耗材")
                .stock(30)
                .lowStockThreshold(8)
                .unitCost(new BigDecimal("25.00"))
                .unit("瓶")
                .status(InventoryStatus.ENABLED)
                .build());

        InventoryItem conditioner = inventoryItemRepository.save(InventoryItem.builder()
                .name("顺毛护理剂")
                .category("洗护耗材")
                .stock(18)
                .lowStockThreshold(5)
                .unitCost(new BigDecimal("32.00"))
                .unit("瓶")
                .status(InventoryStatus.ENABLED)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("基础洗澡")
                .description("常规清洁、吹干、梳毛")
                .price(new BigDecimal("88.00"))
                .imageUrl("https://images.unsplash.com/photo-1517849845537-4d257902454a?auto=format&fit=crop&w=800&q=80")
                .inventoryItem(shampoo)
                .inventoryUsage(1)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("精致美容")
                .description("深层洗护、修毛、造型整理")
                .price(new BigDecimal("168.00"))
                .imageUrl("https://images.unsplash.com/photo-1516734212186-a967f81ad0d7?auto=format&fit=crop&w=800&q=80")
                .inventoryItem(conditioner)
                .inventoryUsage(1)
                .build());

        promotionCampaignRepository.save(PromotionCampaign.builder()
                .name("新客立减")
                .description("首次预约立减 20 元")
                .discountAmount(new BigDecimal("20.00"))
                .startDate(LocalDate.now().minusDays(1))
                .endDate(LocalDate.now().plusDays(30))
                .status(PromotionStatus.ONLINE)
                .coverUrl("https://images.unsplash.com/photo-1450778869180-41d0601e046e?auto=format&fit=crop&w=800&q=80")
                .build());

        petProfileRepository.save(PetProfile.builder()
                .owner(customer)
                .name("Milo")
                .type("Dog")
                .breed("Corgi")
                .gender("公")
                .birthday(LocalDate.of(2022, 5, 2))
                .weightKg(new BigDecimal("11.30"))
                .notes("洗澡时怕吹风机")
                .avatarUrl("https://images.unsplash.com/photo-1517849845537-4d257902454a?auto=format&fit=crop&w=600&q=80")
                .build());
    }
}
