package com.petcare.service;

import com.petcare.common.BizException;
import com.petcare.dto.AdminDtos;
import com.petcare.entity.InventoryItem;
import com.petcare.entity.InventoryTransaction;
import com.petcare.repository.InventoryItemRepository;
import com.petcare.repository.InventoryTransactionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final ViewMapper viewMapper;

    public InventoryService(
            InventoryItemRepository inventoryItemRepository,
            InventoryTransactionRepository inventoryTransactionRepository,
            ViewMapper viewMapper) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.viewMapper = viewMapper;
    }

    public List<?> listItems() {
        return inventoryItemRepository.findAllByOrderByCreatedAtDesc().stream().map(viewMapper::toInventoryView).toList();
    }

    public List<?> listTransactions() {
        return inventoryTransactionRepository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(viewMapper::toTransactionView)
                .toList();
    }

    @Transactional
    public Object save(AdminDtos.SaveInventoryRequest request) {
        InventoryItem item = request.id() == null
                ? new InventoryItem()
                : inventoryItemRepository.findById(request.id()).orElseThrow(() -> new BizException("库存项不存在"));
        item.setName(request.name());
        item.setCategory(request.category());
        item.setStock(request.stock());
        item.setLowStockThreshold(request.lowStockThreshold());
        item.setUnitCost(request.unitCost());
        item.setUnit(request.unit());
        item.setStatus(request.status());
        return viewMapper.toInventoryView(inventoryItemRepository.save(item));
    }

    @Transactional
    public Object adjust(AdminDtos.InventoryAdjustRequest request) {
        InventoryItem item = inventoryItemRepository.findById(request.itemId())
                .orElseThrow(() -> new BizException("库存项不存在"));
        int quantity = request.quantity() == null ? 0 : request.quantity();
        int next = "OUT".equalsIgnoreCase(request.type()) ? item.getStock() - quantity : item.getStock() + quantity;
        if (next < 0) {
            throw new BizException("库存不足");
        }
        item.setStock(next);
        inventoryItemRepository.save(item);
        inventoryTransactionRepository.save(InventoryTransaction.builder()
                .inventoryItem(item)
                .quantity(quantity)
                .type(request.type().toUpperCase())
                .reason(request.reason())
                .build());
        return viewMapper.toInventoryView(item);
    }

    @Transactional
    public void consume(InventoryItem item, int quantity, String reason) {
        int next = item.getStock() - quantity;
        if (next < 0) {
            throw new BizException("库存不足，无法完成订单");
        }
        item.setStock(next);
        inventoryItemRepository.save(item);
        inventoryTransactionRepository.save(InventoryTransaction.builder()
                .inventoryItem(item)
                .quantity(quantity)
                .type("OUT")
                .reason(reason)
                .build());
    }
}
