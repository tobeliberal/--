package com.supermarket.service.impl;

import com.supermarket.mapper.InventoryMapper;
import com.supermarket.mapper.ProductMapper;
import com.supermarket.model.Inventory;
import com.supermarket.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 库存业务逻辑层实现
 */
@Service
public class InventoryServiceImpl implements InventoryService {
    
    private static final Logger log = LoggerFactory.getLogger(InventoryServiceImpl.class);
    
    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Override
    @Transactional
    public boolean addInventory(Inventory inventory) {
        // 检查商品是否存在
        if (productMapper.selectById(inventory.getProductId()) == null) {
            return false;
        }
        
        // 检查是否已存在该商品的库存记录
        if (inventoryMapper.selectByProductId(inventory.getProductId()) != null) {
            return false;
        }
        
        // 设置更新时间
        Date now = new Date();
        inventory.setUpdateTime(now);
        
        // 默认数量
        if (inventory.getQuantity() == null) {
            inventory.setQuantity(0);
        }
        
        // 默认最小库存量
        if (inventory.getMinQuantity() == null) {
            inventory.setMinQuantity(10);
        }
        
        return inventoryMapper.insert(inventory) > 0;
    }
    
    @Override
    @Transactional
    public boolean updateInventory(Inventory inventory) {
        // 检查库存记录是否存在
        Inventory existingInventory = inventoryMapper.selectById(inventory.getInventoryId());
        if (existingInventory == null) {
            return false;
        }
        
        // 设置更新时间
        inventory.setUpdateTime(new Date());
        
        // 确保数量不为负数
        if (inventory.getQuantity() < 0) {
            return false;
        }
        
        return inventoryMapper.updateById(inventory) > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteInventory(Integer inventoryId) {
        // 检查库存记录是否存在
        Inventory inventory = inventoryMapper.selectById(inventoryId);
        if (inventory == null) {
            return false;
        }
        
        // 检查是否有库存
        if (inventory.getQuantity() > 0) {
            return false;
        }
        
        return inventoryMapper.deleteById(inventoryId) > 0;
    }
    
    @Override
    public Inventory getInventoryById(Integer inventoryId) {
        return inventoryMapper.selectById(inventoryId);
    }
    
    @Override
    public Inventory getInventoryByProductId(Integer productId) {
        return inventoryMapper.selectByProductId(productId);
    }
    
    @Override
    public List<Inventory> getAllInventory() {
        return inventoryMapper.selectAll();
    }
    
    @Override
    public List<Inventory> getInventoryByPage(Integer offset, Integer limit) {
        // 使用selectAll方法并手动进行分页处理
        List<Inventory> allInventory = inventoryMapper.selectAll();
        
        // 验证参数
        if (offset < 0 || limit <= 0) {
            return allInventory;
        }
        
        // 计算起始索引
        int startIndex = Math.min(offset, allInventory.size());
        // 计算结束索引
        int endIndex = Math.min(startIndex + limit, allInventory.size());
        
        // 返回分页结果
        return allInventory.subList(startIndex, endIndex);
    }
    
    @Override
    public List<Inventory> getLowStockInventory() {
        return inventoryMapper.selectLowStock();
    }
    
    @Override
    @Transactional
    public boolean increaseStock(Integer productId, Integer quantity) {
        if (quantity <= 0) {
            return false;
        }
        
        // 获取当前库存
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null) {
            // 如果不存在库存记录，创建新的
            inventory = new Inventory();
            inventory.setProductId(productId);
            inventory.setQuantity(quantity);
            inventory.setMinQuantity(10);
            inventory.setUpdateTime(new Date());
            return inventoryMapper.insert(inventory) > 0;
        }
        
        // 增加库存
        int newQuantity = inventory.getQuantity() + quantity;
        inventory.setQuantity(newQuantity);
        inventory.setUpdateTime(new Date());
        
        // 更新库存
        return inventoryMapper.updateById(inventory) > 0;
    }
    
    @Override
    @Transactional
    public boolean decreaseStock(Integer productId, Integer quantity) {
        if (quantity <= 0) {
            return false;
        }
        
        // 获取当前库存
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null || inventory.getQuantity() < quantity) {
            return false;
        }
        
        // 减少库存
        int newQuantity = inventory.getQuantity() - quantity;
        inventory.setQuantity(newQuantity);
        inventory.setUpdateTime(new Date());
        
        // 更新库存
        boolean success = inventoryMapper.updateById(inventory) > 0;
        
        // 检查库存预警
        if (success && inventory.getQuantity() <= inventory.getMinQuantity()) {
            log.warn("商品库存低于安全阈值: 商品ID={}, 当前库存={}, 安全库存={}", 
                     inventory.getProductId(), inventory.getQuantity(), inventory.getMinQuantity());
        }
        
        return success;
    }
    
    @Override
    public boolean checkStock(Integer productId, Integer quantity) {
        if (quantity <= 0) {
            return true;
        }
        
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        return inventory != null && inventory.getQuantity() >= quantity;
    }
    
    @Override
    public List<Inventory> searchInventory(String keyword) {
        // 使用selectAll方法并手动过滤
        List<Inventory> allInventory = inventoryMapper.selectAll();
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return allInventory;
        }
        
        String lowerKeyword = keyword.toLowerCase().trim();
        return allInventory.stream()
            .filter(inventory -> {
                // 这里可以根据需要添加更多过滤条件
                // 由于缺少商品名称信息，暂时只返回所有库存
                return true;
            })
            .toList();
    }
    
    @Override
    public int getInventoryCount() {
        // 使用selectAll方法获取所有库存，然后返回数量
        return inventoryMapper.selectAll().size();
    }
    
    @Override
    public int getLowStockCount() {
        // 使用selectLowStock方法获取低库存商品，然后返回数量
        return inventoryMapper.selectLowStock().size();
    }
    
    @Override
    public Integer getStockQuantity(Integer productId) {
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        return inventory != null ? inventory.getQuantity() : 0;
    }
    
    @Override
    @Transactional
    public boolean updateMinQuantity(Integer productId, Integer minQuantity) {
        if (minQuantity < 0) {
            return false;
        }
        
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null) {
            return false;
        }
        
        inventory.setMinQuantity(minQuantity);
        inventory.setUpdateTime(new Date());
        
        boolean success = inventoryMapper.updateById(inventory) > 0;
        
        // 检查库存预警
        if (success && inventory.getQuantity() <= inventory.getMinQuantity()) {
            log.warn("商品库存低于安全阈值: 商品ID={}, 当前库存={}, 安全库存={}", 
                     inventory.getProductId(), inventory.getQuantity(), inventory.getMinQuantity());
        }
        
        return success;
    }
    
    @Override
    @Transactional
    public boolean batchUpdateInventory(List<Inventory> inventories) {
        Date now = new Date();
        boolean allSuccess = true;
        
        for (Inventory inventory : inventories) {
            // 检查库存记录是否存在
            Inventory existingInventory = inventoryMapper.selectById(inventory.getInventoryId());
            if (existingInventory == null) {
                allSuccess = false;
                continue;
            }
            
            // 确保数量不为负数
            if (inventory.getQuantity() < 0) {
                allSuccess = false;
                continue;
            }
            
            // 设置更新时间
            inventory.setUpdateTime(now);
            
            if (inventoryMapper.updateById(inventory) <= 0) {
                allSuccess = false;
            } else {
                // 检查库存预警
                if (inventory.getQuantity() <= inventory.getMinQuantity()) {
                    log.warn("商品库存低于安全阈值: 商品ID={}, 当前库存={}, 安全库存={}", 
                             inventory.getProductId(), inventory.getQuantity(), inventory.getMinQuantity());
                }
            }
        }
        
        return allSuccess;
    }
    
    @Override
    @Transactional
    public boolean resetStock(Integer productId, Integer quantity) {
        if (quantity < 0) {
            return false;
        }
        
        Inventory inventory = inventoryMapper.selectByProductId(productId);
        if (inventory == null) {
            return false;
        }
        
        inventory.setQuantity(quantity);
        inventory.setUpdateTime(new Date());
        
        boolean success = inventoryMapper.updateById(inventory) > 0;
        
        // 检查库存预警
        if (success && inventory.getQuantity() <= inventory.getMinQuantity()) {
            log.warn("商品库存低于安全阈值: 商品ID={}, 当前库存={}, 安全库存={}", 
                     inventory.getProductId(), inventory.getQuantity(), inventory.getMinQuantity());
        }
        
        return success;
    }
}