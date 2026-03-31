package com.supermarket.service.impl;

import com.supermarket.mapper.PurchaseItemMapper;
import com.supermarket.mapper.ProductMapper;
import com.supermarket.mapper.InventoryMapper;
import com.supermarket.model.PurchaseItem;
import com.supermarket.service.PurchaseItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Map;

/**
 * 入库明细业务逻辑层实现
 */
@Service
@Transactional
public class PurchaseItemServiceImpl implements PurchaseItemService {
    
    private static final Logger logger = LoggerFactory.getLogger(PurchaseItemServiceImpl.class);
    
    @Autowired
    private PurchaseItemMapper purchaseItemMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Override
    public boolean addPurchaseItem(PurchaseItem purchaseItem) {
        try {
            // 计算小计金额
            purchaseItem.setSubtotal(purchaseItem.getUnitPrice() * purchaseItem.getQuantity());
            
            int result = purchaseItemMapper.insert(purchaseItem);
            if (result > 0) {
                // 更新库存
                updateInventory(purchaseItem.getProductId(), purchaseItem.getQuantity());
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("添加入库明细失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public boolean batchAddPurchaseItems(List<PurchaseItem> purchaseItems) {
        try {
            if (purchaseItems == null || purchaseItems.isEmpty()) {
                return false;
            }
            
            // 计算每个明细的小计金额并批量插入
            for (PurchaseItem item : purchaseItems) {
                item.setSubtotal(item.getUnitPrice() * item.getQuantity());
            }
            
            int result = purchaseItemMapper.batchInsert(purchaseItems);
            
            if (result > 0) {
                // 批量更新库存
                for (PurchaseItem item : purchaseItems) {
                    updateInventory(item.getProductId(), item.getQuantity());
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("批量添加入库明细失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public boolean updatePurchaseItem(PurchaseItem purchaseItem) {
        try {
            // 获取原记录，用于更新库存
            PurchaseItem oldItem = purchaseItemMapper.selectById(purchaseItem.getItemId());
            
            // 计算小计金额
            purchaseItem.setSubtotal(purchaseItem.getUnitPrice() * purchaseItem.getQuantity());
            
            int result = purchaseItemMapper.updateById(purchaseItem);
            
            if (result > 0 && oldItem != null) {
                // 调整库存数量（先减去原数量，再加新数量）
                inventoryMapper.increaseQuantity(oldItem.getProductId(), -oldItem.getQuantity());
                inventoryMapper.increaseQuantity(purchaseItem.getProductId(), purchaseItem.getQuantity());
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("更新入库明细失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public boolean deletePurchaseItem(Integer itemId) {
        try {
            // 获取原记录，用于更新库存
            PurchaseItem oldItem = purchaseItemMapper.selectById(itemId);
            
            int result = purchaseItemMapper.deleteById(itemId);
            
            if (result > 0 && oldItem != null) {
                // 减少库存数量
                inventoryMapper.increaseQuantity(oldItem.getProductId(), -oldItem.getQuantity());
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("删除入库明细失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public PurchaseItem getPurchaseItemById(Integer itemId) {
        try {
            return purchaseItemMapper.selectDetailById(itemId);
        } catch (Exception e) {
            logger.error("获取入库明细失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseItem> getPurchaseItemsByPurchaseId(Integer purchaseId) {
        try {
            return purchaseItemMapper.selectDetailsByPurchaseId(purchaseId);
        } catch (Exception e) {
            logger.error("根据入库单ID获取入库明细失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseItem> getPurchaseItemsByProductId(Integer productId) {
        try {
            return purchaseItemMapper.selectByProductId(productId);
        } catch (Exception e) {
            logger.error("根据商品ID获取入库明细失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseItem> getPurchaseItemsByPage(Integer offset, Integer limit) {
        try {
            return purchaseItemMapper.selectByPage(offset, limit);
        } catch (Exception e) {
            logger.error("分页获取入库明细失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public int getPurchaseItemCount() {
        try {
            return purchaseItemMapper.count();
        } catch (Exception e) {
            logger.error("获取入库明细总数失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public int getPurchaseItemCountByCondition(Integer purchaseId, Integer productId) {
        try {
            return purchaseItemMapper.countByCondition(purchaseId, productId);
        } catch (Exception e) {
            logger.error("根据条件获取入库明细数量失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<Map<String, Object>> getPurchaseStatisticsByDateRange(String startDate, String endDate) {
        try {
            return purchaseItemMapper.statisticsByDateRange(startDate, endDate);
        } catch (Exception e) {
            logger.error("根据日期范围统计入库失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public Map<String, Object> getProductPurchaseStatistics(Integer productId, String startDate, String endDate) {
        try {
            return purchaseItemMapper.productStatistics(productId, startDate, endDate);
        } catch (Exception e) {
            logger.error("统计商品入库失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<Map<String, Object>> getSupplierPurchaseStatistics(Integer supplierId, String startDate, String endDate) {
        try {
            return purchaseItemMapper.supplierStatistics(supplierId, startDate, endDate);
        } catch (Exception e) {
            logger.error("统计供应商商品入库失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * 更新库存数量
     */
    private void updateInventory(Integer productId, Integer quantity) {
        try {
            // 检查是否已有该商品的库存记录
            if (inventoryMapper.selectByProductId(productId) != null) {
                // 增加库存数量
                inventoryMapper.increaseQuantity(productId, quantity);
            } else {
                // 创建新的库存记录
                inventoryMapper.insertProductInventory(productId, quantity);
            }
        } catch (Exception e) {
            logger.error("更新库存失败: " + e.getMessage(), e);
            throw e;
        }
    }
}