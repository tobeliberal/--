package com.supermarket.service;

import com.supermarket.model.PurchaseOrder;
import com.supermarket.model.PurchaseItem;
import java.util.List;
import java.util.Date;

/**
 * 入库单业务逻辑层接口
 */
public interface PurchaseOrderService {
    
    /**
     * 添加入库单（包含入库明细）
     */
    boolean addPurchaseOrder(PurchaseOrder purchaseOrder, List<PurchaseItem> purchaseItems);
    
    /**
     * 更新入库单
     */
    boolean updatePurchaseOrder(PurchaseOrder purchaseOrder);
    
    /**
     * 删除入库单
     */
    boolean deletePurchaseOrder(Integer purchaseId);
    
    /**
     * 根据ID获取入库单
     */
    PurchaseOrder getPurchaseOrderById(Integer purchaseId);
    
    /**
     * 根据订单号获取入库单
     */
    PurchaseOrder getPurchaseOrderByOrderNumber(String orderNumber);
    
    /**
     * 获取所有入库单
     */
    List<PurchaseOrder> getAllPurchaseOrders();
    
    /**
     * 分页查询入库单
     */
    List<PurchaseOrder> getPurchaseOrdersByPage(Integer offset, Integer limit);
    
    /**
     * 根据供应商ID查询入库单
     */
    List<PurchaseOrder> getPurchaseOrdersBySupplierId(Integer supplierId);
    
    /**
     * 根据用户ID查询入库单
     */
    List<PurchaseOrder> getPurchaseOrdersByUserId(Integer userId);
    
    /**
     * 根据状态查询入库单
     */
    List<PurchaseOrder> getPurchaseOrdersByStatus(String status);
    
    /**
     * 根据日期范围查询入库单
     */
    List<PurchaseOrder> getPurchaseOrdersByDateRange(Date startDate, Date endDate);
    
    /**
     * 获取入库单总数
     */
    int getPurchaseOrderCount();
    
    /**
     * 根据条件获取入库单数量
     */
    int getPurchaseOrderCountByCondition(Integer supplierId, Integer userId, String status, Date startTime, Date endTime);
    
    /**
     * 生成入库单编号
     */
    String generateOrderNumber();
}