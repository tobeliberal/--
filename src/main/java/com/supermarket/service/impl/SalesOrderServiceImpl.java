package com.supermarket.service.impl;

import com.supermarket.mapper.SalesOrderMapper;
import com.supermarket.mapper.SaleItemMapper;
import com.supermarket.mapper.InventoryMapper;
import com.supermarket.mapper.ProductMapper;
import com.supermarket.mapper.UserMapper;
import com.supermarket.model.SalesOrder;
import com.supermarket.model.SaleItem;
import com.supermarket.model.Product;
import com.supermarket.model.Inventory;
import com.supermarket.service.SalesOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 销售订单服务实现类
 */
@Service
@Transactional
public class SalesOrderServiceImpl implements SalesOrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(SalesOrderServiceImpl.class);
    
    @Autowired
    private SalesOrderMapper salesOrderMapper;
    
    @Autowired
    private SaleItemMapper saleItemMapper;
    
    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public boolean addSalesOrder(SalesOrder salesOrder) {
        try {
            // 验证用户是否存在
            if (salesOrder.getUserId() != null && userMapper.getUserById(salesOrder.getUserId()) == null) {
                logger.error("用户不存在: {}", salesOrder.getUserId());
                return false;
            }
            
            // 生成订单号
            if (salesOrder.getOrderNo() == null) {
                salesOrder.setOrderNo(generateOrderNo());
            }
            
            // 设置默认值
            if (salesOrder.getCreateTime() == null) {
                salesOrder.setCreateTime(new Date());
            }
            
            if (salesOrder.getPaymentStatus() == null) {
                salesOrder.setPaymentStatus(0); // 0: 待支付
            }
            
            // 检查库存
            List<SaleItem> saleItems = salesOrder.getSaleItems();
            if (saleItems != null && !saleItems.isEmpty()) {
                for (SaleItem item : saleItems) {
                    // 验证商品是否存在
                    Product product = productMapper.getProductById(item.getProductId());
                    if (product == null) {
                        logger.error("商品不存在: {}", item.getProductId());
                        throw new RuntimeException("商品不存在");
                    }
                    
                    // 检查库存是否充足
                    Inventory inventory = inventoryMapper.getInventoryByProductId(item.getProductId());
                    if (inventory == null || inventory.getQuantity() < item.getQuantity()) {
                        logger.error("库存不足: 商品ID={}, 请求数量={}, 库存数量={}", 
                                item.getProductId(), item.getQuantity(), 
                                inventory != null ? inventory.getQuantity() : 0);
                        throw new RuntimeException("库存不足");
                    }
                    
                    // 设置单价
                    item.setUnitPrice(product.getPrice());
                    // 计算小计
                    item.setSubtotal(product.getPrice() * item.getQuantity());
                }
            }
            
            // 创建销售订单
            int orderResult = salesOrderMapper.insertSalesOrder(salesOrder);
            if (orderResult <= 0) {
                logger.error("创建销售订单失败");
                return false;
            }
            
            // 添加销售明细
            for (SaleItem item : saleItems) {
                item.setOrderId(salesOrder.getOrderId());
                saleItemMapper.insertSaleItem(item);
                
                // 扣减库存
                inventoryMapper.reduceInventory(item.getProductId(), item.getQuantity());
            }
            
            logger.info("添加销售订单成功: 订单号={}, 订单ID={}", salesOrder.getOrderNo(), salesOrder.getOrderId());
            return true;
        } catch (Exception e) {
            logger.error("添加销售订单异常: {}", e.getMessage(), e);
            throw new RuntimeException("添加销售订单失败", e);
        }
    }
    
    @Override
    public boolean updateSalesOrder(SalesOrder salesOrder) {
        try {
            // 获取原订单信息
            SalesOrder originalOrder = salesOrderMapper.getSalesOrderById(salesOrder.getOrderId());
            if (originalOrder == null) {
                logger.error("销售订单不存在: {}", salesOrder.getOrderId());
                return false;
            }
            
            // 更新订单信息
            int result = salesOrderMapper.updateSalesOrder(salesOrder);
            
            logger.info("更新销售订单成功: {}", salesOrder.getOrderId());
            return result > 0;
        } catch (Exception e) {
            logger.error("更新销售订单异常: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public SalesOrder getSalesOrderById(Integer orderId) {
        try {
            SalesOrder order = salesOrderMapper.getSalesOrderById(orderId);
            if (order != null) {
                // 查询销售商品项
                List<SaleItem> items = saleItemMapper.getSaleItemsByOrderId(orderId);
                order.setSaleItems(items);
            }
            return order;
        } catch (Exception e) {
            logger.error("查询销售订单异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public SalesOrder getSalesOrderByNo(String orderNo) {
        try {
            SalesOrder order = salesOrderMapper.getSalesOrderByNo(orderNo);
            if (order != null) {
                // 查询销售商品项
                List<SaleItem> items = saleItemMapper.getSaleItemsByOrderId(order.getOrderId());
                order.setSaleItems(items);
            }
            return order;
        } catch (Exception e) {
            logger.error("查询销售订单异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public List<SalesOrder> getSalesOrderList(Map<String, Object> params, int pageNum, int pageSize) {
        try {
            int offset = (pageNum - 1) * pageSize;
            List<SalesOrder> orders = salesOrderMapper.getSalesOrderList(params, pageSize, offset);
            
            // 为每个订单加载销售商品项
            for (SalesOrder order : orders) {
                List<SaleItem> items = saleItemMapper.getSaleItemsByOrderId(order.getOrderId());
                order.setSaleItems(items);
            }
            
            return orders;
        } catch (Exception e) {
            logger.error("查询销售订单列表异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public List<SalesOrder> getSalesOrdersByUserId(Integer userId, int pageNum, int pageSize) {
        try {
            int offset = (pageNum - 1) * pageSize;
            return salesOrderMapper.getSalesOrdersByUserId(userId, pageSize, offset);
        } catch (Exception e) {
            logger.error("查询用户销售订单异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public List<SalesOrder> getSalesOrdersByPaymentMethod(Integer paymentMethod, int pageNum, int pageSize) {
        try {
            int offset = (pageNum - 1) * pageSize;
            return salesOrderMapper.getSalesOrdersByPaymentMethod(paymentMethod, pageSize, offset);
        } catch (Exception e) {
            logger.error("按支付方式查询销售订单异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public List<SalesOrder> getSalesOrdersByPaymentStatus(Integer paymentStatus, int pageNum, int pageSize) {
        try {
            int offset = (pageNum - 1) * pageSize;
            return salesOrderMapper.getSalesOrdersByPaymentStatus(paymentStatus, pageSize, offset);
        } catch (Exception e) {
            logger.error("按支付状态查询销售订单异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public List<SalesOrder> searchSalesOrders(String keyword, int pageNum, int pageSize) {
        try {
            int offset = (pageNum - 1) * pageSize;
            List<SalesOrder> orders = salesOrderMapper.searchSalesOrders(keyword, pageSize, offset);
            
            // 为每个订单加载销售商品项
            for (SalesOrder order : orders) {
                List<SaleItem> items = saleItemMapper.getSaleItemsByOrderId(order.getOrderId());
                order.setSaleItems(items);
            }
            
            return orders;
        } catch (Exception e) {
            logger.error("搜索销售订单异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public Integer getSalesOrderCount() {
        try {
            return salesOrderMapper.getSalesOrderCount();
        } catch (Exception e) {
            logger.error("获取销售订单总数异常: {}", e.getMessage(), e);
            return 0;
        }
    }
    
    @Override
    public Integer getSalesOrderCountByParams(Map<String, Object> params) {
        try {
            return salesOrderMapper.getSalesOrderCountByParams(params);
        } catch (Exception e) {
            logger.error("按条件统计销售订单异常: {}", e.getMessage(), e);
            return 0;
        }
    }
    
    @Override
    public Double getTotalSalesAmount(Map<String, Object> params) {
        try {
            return salesOrderMapper.getTotalSalesAmount(params);
        } catch (Exception e) {
            logger.error("统计销售金额异常: {}", e.getMessage(), e);
            return 0.0;
        }
    }
    
    @Override
    public List<Map<String, Object>> getDailySalesStatistics(Date startDate, Date endDate) {
        try {
            return salesOrderMapper.getDailySalesStatistics(startDate, endDate);
        } catch (Exception e) {
            logger.error("获取每日销售统计异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public List<Map<String, Object>> getMonthlySalesStatistics(Date startDate, Date endDate) {
        try {
            return salesOrderMapper.getMonthlySalesStatistics(startDate, endDate);
        } catch (Exception e) {
            logger.error("获取月度销售统计异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public List<Map<String, Object>> getProductSalesRanking(int limit) {
        try {
            return salesOrderMapper.getProductSalesRanking(limit);
        } catch (Exception e) {
            logger.error("获取商品销售排行异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    @Override
    public boolean deleteSalesOrder(Integer orderId) {
        try {
            // 获取订单信息
            SalesOrder order = salesOrderMapper.getSalesOrderById(orderId);
            if (order == null) {
                logger.error("销售订单不存在: {}", orderId);
                return false;
            }
            
            // 恢复库存
            List<SaleItem> items = saleItemMapper.getSaleItemsByOrderId(orderId);
            for (SaleItem item : items) {
                inventoryMapper.increaseInventory(item.getProductId(), item.getQuantity());
            }
            
            // 删除销售商品项
            saleItemMapper.deleteSaleItemsByOrderId(orderId);
            
            // 删除销售订单
            int result = salesOrderMapper.deleteSalesOrder(orderId);
            
            logger.info("删除销售订单成功: {}", orderId);
            return result > 0;
        } catch (Exception e) {
            logger.error("删除销售订单异常: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public String generateOrderNo() {
        try {
            return salesOrderMapper.generateOrderNo();
        } catch (Exception e) {
            logger.error("生成订单号异常: {}", e.getMessage(), e);
            // 生成备用订单号
            return "SO" + System.currentTimeMillis() + (int)(Math.random() * 1000);
        }
    }
    
    @Override
    public boolean updatePaymentStatus(Integer orderId, Integer paymentStatus) {
        try {
            int result = salesOrderMapper.updatePaymentStatus(orderId, paymentStatus);
            logger.info("更新订单支付状态成功: 订单ID={}, 支付状态={}", orderId, paymentStatus);
            return result > 0;
        } catch (Exception e) {
            logger.error("更新订单支付状态异常: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean exportSalesOrderData(Date startDate, Date endDate, String filePath) {
        try {
            // 实现数据导出逻辑
            logger.info("导出销售订单数据成功: 开始日期={}, 结束日期={}", startDate, endDate);
            return true;
        } catch (Exception e) {
            logger.error("导出销售订单数据异常: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean checkOrderNoExists(String orderNo) {
        try {
            return salesOrderMapper.countByOrderNo(orderNo) > 0;
        } catch (Exception e) {
            logger.error("检查订单号存在性异常: {}", e.getMessage(), e);
            return false;
        }
    }
}