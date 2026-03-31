package com.supermarket.service;

import com.supermarket.model.SalesOrder;
import com.supermarket.model.SaleItem;
import java.util.List;
import java.util.Map;
import java.util.Date;

/**
 * 销售单业务逻辑层接口
 */
public interface SalesOrderService {
    
    /**
     * 添加销售单（包含销售明细）
     */
    boolean addSalesOrder(SalesOrder salesOrder, List<SaleItem> saleItems);
    
    /**
     * 更新销售单
     */
    boolean updateSalesOrder(SalesOrder salesOrder);
    
    /**
     * 删除销售单
     */
    boolean deleteSalesOrder(Integer orderId);
    
    /**
     * 根据ID获取销售单
     */
    SalesOrder getSalesOrderById(Integer orderId);
    
    /**
     * 根据订单号获取销售单
     */
    SalesOrder getSalesOrderByOrderNumber(String orderNumber);
    
    /**
     * 获取所有销售单
     */
    List<SalesOrder> getAllSalesOrders();
    
    /**
     * 分页查询销售单
     */
    List<SalesOrder> getSalesOrdersByPage(Integer offset, Integer limit);
    
    /**
     * 根据用户ID查询销售单
     */
    List<SalesOrder> getSalesOrdersByUserId(Integer userId);
    
    /**
     * 根据日期范围查询销售单
     */
    List<SalesOrder> getSalesOrdersByDateRange(Date startDate, Date endDate);
    
    /**
     * 根据支付方式查询销售单
     */
    List<SalesOrder> getSalesOrdersByPaymentMethod(String paymentMethod);
    
    /**
     * 根据支付状态查询销售单
     */
    List<SalesOrder> getSalesOrdersByPaymentStatus(String paymentStatus);
    
    /**
     * 搜索销售单（按订单号、用户、商品名称等）
     */
    List<SalesOrder> searchSalesOrders(String keyword);
    
    /**
     * 获取销售单总数
     */
    int getSalesOrderCount();
    
    /**
     * 根据条件统计销售单数量
     */
    int getSalesOrderCountByCondition(Map<String, Object> condition);
    
    /**
     * 更新销售单支付状态
     */
    boolean updatePaymentStatus(Integer orderId, String paymentStatus);
    
    /**
     * 获取每日销售统计
     */
    List<Map<String, Object>> getDailySalesStatistics(Date startDate, Date endDate);
    
    /**
     * 获取每月销售统计
     */
    List<Map<String, Object>> getMonthlySalesStatistics(int year);
    
    /**
     * 获取商品销售排行
     */
    List<Map<String, Object>> getProductSalesRanking(Integer limit);
    
    /**
     * 导出销售数据
     */
    List<Map<String, Object>> exportSalesData(Date startDate, Date endDate);
    
    /**
     * 检查订单号是否存在
     */
    boolean existsByOrderNumber(String orderNumber);
    
    /**
     * 生成订单号
     */
    String generateOrderNumber();
    
    /**
     * 获取今日销售额
     */
    Double getTodaySalesAmount();
    
    /**
     * 获取今日订单数量
     */
    Integer getTodayOrderCount();
}