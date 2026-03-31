package com.supermarket.service;

import com.supermarket.model.PurchaseItem;
import java.util.List;
import java.util.Map;

/**
 * 入库明细业务逻辑层接口
 */
public interface PurchaseItemService {
    
    /**
     * 添加入库明细
     */
    boolean addPurchaseItem(PurchaseItem purchaseItem);
    
    /**
     * 批量添加入库明细
     */
    boolean batchAddPurchaseItems(List<PurchaseItem> purchaseItems);
    
    /**
     * 更新入库明细
     */
    boolean updatePurchaseItem(PurchaseItem purchaseItem);
    
    /**
     * 删除入库明细
     */
    boolean deletePurchaseItem(Integer itemId);
    
    /**
     * 根据ID获取入库明细
     */
    PurchaseItem getPurchaseItemById(Integer itemId);
    
    /**
     * 根据入库单ID获取入库明细列表
     */
    List<PurchaseItem> getPurchaseItemsByPurchaseId(Integer purchaseId);
    
    /**
     * 根据商品ID获取入库明细列表
     */
    List<PurchaseItem> getPurchaseItemsByProductId(Integer productId);
    
    /**
     * 分页查询入库明细
     */
    List<PurchaseItem> getPurchaseItemsByPage(Integer offset, Integer limit);
    
    /**
     * 获取入库明细总数
     */
    int getPurchaseItemCount();
    
    /**
     * 根据条件获取入库明细数量
     */
    int getPurchaseItemCountByCondition(Integer purchaseId, Integer productId);
    
    /**
     * 根据日期范围统计各商品的入库数量和金额
     */
    List<Map<String, Object>> getPurchaseStatisticsByDateRange(String startDate, String endDate);
    
    /**
     * 统计指定商品的入库数量和金额
     */
    Map<String, Object> getProductPurchaseStatistics(Integer productId, String startDate, String endDate);
    
    /**
     * 统计指定供应商的商品入库数量和金额
     */
    List<Map<String, Object>> getSupplierPurchaseStatistics(Integer supplierId, String startDate, String endDate);
}