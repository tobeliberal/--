package com.supermarket.service.impl;

import com.supermarket.mapper.PurchaseOrderMapper;
import com.supermarket.mapper.PurchaseItemMapper;
import com.supermarket.mapper.InventoryMapper;
import com.supermarket.mapper.ProductMapper;
import com.supermarket.model.PurchaseOrder;
import com.supermarket.model.PurchaseItem;
import com.supermarket.model.Inventory;
import com.supermarket.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 入库单业务逻辑层实现
 */
@Service
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(PurchaseOrderServiceImpl.class);
    
    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;
    
    @Autowired
    private PurchaseItemMapper purchaseItemMapper;
    
    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Override
    public boolean addPurchaseOrder(PurchaseOrder purchaseOrder, List<PurchaseItem> purchaseItems) {
        try {
            // 设置创建时间和更新时间
            Date now = new Date();
            purchaseOrder.setCreateTime(now);
            
            // 生成订单编号
            purchaseOrder.setOrderNumber(generateOrderNumber());
            
            // 设置默认状态为未完成
            purchaseOrder.setStatus("未完成");
            
            // 计算总数量和总金额
            int totalQuantity = 0;
            double totalAmount = 0.0;
            for (PurchaseItem item : purchaseItems) {
                totalQuantity += item.getQuantity();
                totalAmount += item.getSubtotal();
            }
            purchaseOrder.setTotalQuantity(totalQuantity);
            purchaseOrder.setTotalAmount(totalAmount);
            
            // 保存入库单
            int result = purchaseOrderMapper.insert(purchaseOrder);
            if (result > 0) {
                // 保存入库明细
                for (PurchaseItem item : purchaseItems) {
                    item.setPurchaseId(purchaseOrder.getPurchaseId());
                    purchaseItemMapper.insert(item);
                    
                    // 更新库存
                    updateInventory(item.getProductId(), item.getQuantity());
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("添加入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public boolean updatePurchaseOrder(PurchaseOrder purchaseOrder) {
        try {
            // 设置更新时间
            purchaseOrder.setUpdateTime(new Date());
            
            int result = purchaseOrderMapper.updateById(purchaseOrder);
            return result > 0;
        } catch (Exception e) {
            logger.error("更新入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public boolean deletePurchaseOrder(Integer purchaseId) {
        try {
            // 先删除入库明细
            purchaseItemMapper.deleteByPurchaseId(purchaseId);
            
            // 然后删除入库单
            int result = purchaseOrderMapper.deleteById(purchaseId);
            return result > 0;
        } catch (Exception e) {
            logger.error("删除入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public PurchaseOrder getPurchaseOrderById(Integer purchaseId) {
        try {
            PurchaseOrder purchaseOrder = purchaseOrderMapper.selectDetailById(purchaseId);
            if (purchaseOrder != null) {
                // 获取入库明细
                List<PurchaseItem> items = purchaseItemMapper.selectDetailsByPurchaseId(purchaseId);
                purchaseOrder.setItems(items);
            }
            return purchaseOrder;
        } catch (Exception e) {
            logger.error("获取入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public PurchaseOrder getPurchaseOrderByOrderNumber(String orderNumber) {
        try {
            return purchaseOrderMapper.selectByOrderNumber(orderNumber);
        } catch (Exception e) {
            logger.error("根据订单号获取入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseOrder> getAllPurchaseOrders() {
        try {
            return purchaseOrderMapper.selectAll();
        } catch (Exception e) {
            logger.error("获取所有入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseOrder> getPurchaseOrdersByPage(Integer offset, Integer limit) {
        try {
            return purchaseOrderMapper.selectByPage(offset, limit);
        } catch (Exception e) {
            logger.error("分页获取入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseOrder> getPurchaseOrdersBySupplierId(Integer supplierId) {
        try {
            return purchaseOrderMapper.selectBySupplierId(supplierId);
        } catch (Exception e) {
            logger.error("根据供应商ID获取入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseOrder> getPurchaseOrdersByUserId(Integer userId) {
        try {
            return purchaseOrderMapper.selectByUserId(userId);
        } catch (Exception e) {
            logger.error("根据用户ID获取入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseOrder> getPurchaseOrdersByStatus(String status) {
        try {
            return purchaseOrderMapper.selectByStatus(status);
        } catch (Exception e) {
            logger.error("根据状态获取入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public List<PurchaseOrder> getPurchaseOrdersByDateRange(Date startDate, Date endDate) {
        try {
            return purchaseOrderMapper.selectByDateRange(startDate, endDate);
        } catch (Exception e) {
            logger.error("根据日期范围获取入库单失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public int getPurchaseOrderCount() {
        try {
            return purchaseOrderMapper.count();
        } catch (Exception e) {
            logger.error("获取入库单总数失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public int getPurchaseOrderCountByCondition(Integer supplierId, Integer userId, String status, Date startTime, Date endTime) {
        try {
            return purchaseOrderMapper.countByCondition(supplierId, userId, status, startTime, endTime);
        } catch (Exception e) {
            logger.error("根据条件获取入库单数量失败: " + e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public String generateOrderNumber() {
        // 格式: RK + 年月日 + 4位随机数
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String randomStr = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "RK" + dateStr + randomStr;
    }
    
    /**
     * 更新库存数量
     */
    private void updateInventory(Integer productId, Integer quantity) {
        try {
            // 检查是否已有该商品的库存记录
            Inventory inventory = inventoryMapper.selectByProductId(productId);
            if (inventory != null) {
                // 增加库存数量
                inventoryMapper.increaseQuantity(productId, quantity);
            } else {
                // 创建新的库存记录
                inventory = new Inventory();
                inventory.setProductId(productId);
                inventory.setQuantity(quantity);
                inventory.setMinQuantity(10); // 设置默认最小库存数量
                inventoryMapper.insert(inventory);
            }
        } catch (Exception e) {
            logger.error("更新库存失败: " + e.getMessage(), e);
            throw e;
        }
    }
}