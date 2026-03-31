package com.supermarket.service;

import com.supermarket.model.Product;
import com.supermarket.model.SalesOrder;
import com.supermarket.model.SalesItem;
import com.supermarket.service.dto.CheckoutRequest;
import com.supermarket.service.dto.QuickCheckoutRequest;
import com.supermarket.service.dto.CheckoutResult;
import com.supermarket.service.dto.SalesItemDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.util.*;

/**
 * 智能收银结账服务类
 */
@Service
@Transactional
public class CheckoutService {
    
    private static final Logger logger = LoggerFactory.getLogger(CheckoutService.class);
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private InventoryService inventoryService;
    
    @Autowired
    private SalesOrderService salesOrderService;
    
    @Autowired
    private RFIDService rfidService;
    
    /**
     * 智能收银结账
     */
    public CheckoutResult checkout(CheckoutRequest request) {
        logger.info("开始智能收银结账流程");
        
        try {
            // 验证支付信息
            validatePayment(request.getPaymentMethod(), request.getPaymentInfo());
            logger.info("支付信息验证通过");
            
            // 创建销售订单
            SalesOrder order = createSalesOrder(request);
            logger.info("销售订单创建完成: {}", order.getOrderNo());
            
            // 处理商品销售
            processSalesItems(order, request.getItems());
            logger.info("商品销售处理完成");
            
            // 更新库存
            updateInventory(request.getItems());
            logger.info("库存更新完成");
            
            // 处理支付
            processPayment(order, request.getPaymentMethod(), request.getPaymentInfo());
            logger.info("支付处理完成");
            
            // 更新订单状态为已完成
            salesOrderService.updateOrderStatus(order.getOrderId(), 1);
            logger.info("订单状态更新为已完成");
            
            // 构建返回结果
            CheckoutResult result = new CheckoutResult(order.getOrderId(), order.getTotalAmount(), "结账成功");
            result.setOrderNo(order.getOrderNo());
            result.setPaymentStatus("SUCCESS");
            result.setOrderStatus(1);
            result.setCheckoutTime(new Date());
            result.setItems(convertToSalesItemDto(order.getSalesItems()));
            
            logger.info("智能收银结账流程完成: {}", order.getOrderNo());
            return result;
        } catch (Exception e) {
            logger.error("智能收银结账失败: {}", e.getMessage(), e);
            throw new RuntimeException("结账失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * RFID快速结账
     */
    public CheckoutResult quickCheckout(QuickCheckoutRequest request) {
        logger.info("开始RFID快速结账流程");
        
        try {
            // 通过RFID读取商品
            List<SalesItem> items = scanProductsByRFID();
            logger.info("RFID扫描完成，共扫描到{}件商品", items.size());
            
            if (items.isEmpty()) {
                throw new RuntimeException("未扫描到任何商品，请重试");
            }
            
            // 计算总金额
            BigDecimal totalAmount = calculateTotalAmount(items);
            logger.info("计算总金额完成: {}", totalAmount);
            
            // 构建结账请求
            CheckoutRequest checkoutRequest = new CheckoutRequest();
            checkoutRequest.setItems(convertToSalesItemDto(items));
            checkoutRequest.setTotalAmount(totalAmount);
            checkoutRequest.setPaymentMethod(request.getPaymentMethod());
            checkoutRequest.setPaymentInfo(request.getPaymentInfo());
            checkoutRequest.setCashierId(request.getCashierId());
            checkoutRequest.setTerminalId(request.getTerminalId());
            
            // 执行结账
            return checkout(checkoutRequest);
        } catch (Exception e) {
            logger.error("RFID快速结账失败: {}", e.getMessage(), e);
            throw new RuntimeException("快速结账失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 通过RFID扫描商品
     */
    private List<SalesItem> scanProductsByRFID() {
        List<SalesItem> items = new ArrayList<>();
        Map<String, Integer> productCounts = new HashMap<>();
        
        try {
            // 启动RFID扫描
            rfidService.startScanning();
            
            // 等待3秒收集商品数据
            Thread.sleep(3000);
            
            // 获取扫描结果
            productCounts = rfidService.getScanResults();
            logger.info("获取RFID扫描结果，标签数量: {}", productCounts.size());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("RFID扫描过程被中断: {}", e.getMessage());
        } finally {
            rfidService.stopScanning();
        }
        
        // 转换为销售项
        for (Map.Entry<String, Integer> entry : productCounts.entrySet()) {
            String rfidTag = entry.getKey();
            int quantity = entry.getValue();
            
            // 根据RFID标签查询商品信息
            Product product = productService.getProductByRfidTag(rfidTag);
            if (product != null) {
                // 检查库存
                int inventoryCount = inventoryService.getCurrentInventory(product.getProductId());
                if (inventoryCount < quantity) {
                    throw new RuntimeException("商品'" + product.getProductName() + "'库存不足，当前库存: " + inventoryCount);
                }
                
                SalesItem item = new SalesItem();
                item.setProductId(product.getProductId());
                item.setProductName(product.getProductName());
                item.setBarcode(product.getBarcode());
                item.setRfidTag(product.getRfidTag());
                item.setQuantity(quantity);
                item.setUnitPrice(product.getPrice());
                item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
                item.setUnit(product.getUnit());
                
                items.add(item);
                logger.info("添加销售商品: {} x {}", product.getProductName(), quantity);
            } else {
                logger.warn("未找到RFID标签对应的商品: {}", rfidTag);
            }
        }
        
        return items;
    }
    
    /**
     * 计算总金额
     */
    private BigDecimal calculateTotalAmount(List<SalesItem> items) {
        return items.stream()
                .map(SalesItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 验证支付信息
     */
    private void validatePayment(String paymentMethod, Map<String, Object> paymentInfo) {
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            throw new IllegalArgumentException("支付方式不能为空");
        }
        
        // 验证支付方式是否支持
        List<String> supportedMethods = Arrays.asList("cash", "alipay", "wechat", "card");
        if (!supportedMethods.contains(paymentMethod)) {
            throw new IllegalArgumentException("不支持的支付方式: " + paymentMethod);
        }
        
        // 根据不同支付方式验证必要信息
        if ("card".equals(paymentMethod) && (paymentInfo == null || !paymentInfo.containsKey("cardNumber"))) {
            throw new IllegalArgumentException("银行卡支付需要提供卡号信息");
        }
    }
    
    /**
     * 创建销售订单
     */
    private SalesOrder createSalesOrder(CheckoutRequest request) {
        SalesOrder order = new SalesOrder();
        order.setOrderNo(salesOrderService.generateOrderNo());
        order.setTotalAmount(request.getTotalAmount());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus("PENDING");
        order.setOrderStatus(0);
        order.setCashierId(request.getCashierId());
        order.setTerminalId(request.getTerminalId());
        order.setCreateTime(new Date());
        
        return salesOrderService.createSalesOrder(order);
    }
    
    /**
     * 处理商品销售
     */
    private void processSalesItems(SalesOrder order, List<SalesItemDto> itemDtos) {
        List<SalesItem> items = new ArrayList<>();
        
        for (SalesItemDto dto : itemDtos) {
            SalesItem item = new SalesItem();
            item.setOrderId(order.getOrderId());
            item.setProductId(dto.getProductId());
            item.setProductName(dto.getProductName());
            item.setBarcode(dto.getBarcode());
            item.setRfidTag(dto.getRfidTag());
            item.setQuantity(dto.getQuantity());
            item.setUnitPrice(dto.getUnitPrice());
            item.setSubtotal(dto.getSubtotal());
            item.setUnit(dto.getUnit());
            
            items.add(item);
        }
        
        if (!items.isEmpty()) {
            order.setSalesItems(items);
            salesOrderService.addSalesItems(items);
        }
    }
    
    /**
     * 更新库存
     */
    private void updateInventory(List<SalesItemDto> items) {
        for (SalesItemDto item : items) {
            // 检查库存是否充足
            int currentInventory = inventoryService.getCurrentInventory(item.getProductId());
            if (currentInventory < item.getQuantity()) {
                Product product = productService.getProductById(item.getProductId());
                throw new RuntimeException("商品'" + (product != null ? product.getProductName() : "未知商品") 
                        + "'库存不足，当前库存: " + currentInventory);
            }
            
            // 扣减库存
            boolean success = inventoryService.updateInventory(item.getProductId(), -item.getQuantity(), "销售出库");
            if (!success) {
                throw new RuntimeException("更新商品库存失败: " + item.getProductName());
            }
            
            logger.info("库存扣减成功: {} - {}", item.getProductName(), item.getQuantity());
        }
    }
    
    /**
     * 处理支付
     */
    private void processPayment(SalesOrder order, String paymentMethod, Map<String, Object> paymentInfo) {
        // 模拟支付处理
        logger.info("处理支付请求: 订单号={}, 支付方式={}, 金额={}", 
                order.getOrderNo(), paymentMethod, order.getTotalAmount());
        
        // 这里可以集成实际的支付接口
        // 模拟支付成功
        boolean paymentSuccess = true;
        
        if (paymentSuccess) {
            // 更新支付状态
            salesOrderService.updatePaymentStatus(order.getOrderId(), "SUCCESS");
            logger.info("支付成功: 订单号={}", order.getOrderNo());
        } else {
            salesOrderService.updatePaymentStatus(order.getOrderId(), "FAILED");
            throw new RuntimeException("支付失败，请重试");
        }
    }
    
    /**
     * 将SalesItem转换为SalesItemDto
     */
    private List<SalesItemDto> convertToSalesItemDto(List<SalesItem> items) {
        List<SalesItemDto> dtos = new ArrayList<>();
        for (SalesItem item : items) {
            SalesItemDto dto = new SalesItemDto();
            dto.setProductId(item.getProductId());
            dto.setProductName(item.getProductName());
            dto.setBarcode(item.getBarcode());
            dto.setRfidTag(item.getRfidTag());
            dto.setQuantity(item.getQuantity());
            dto.setUnitPrice(item.getUnitPrice());
            dto.setSubtotal(item.getSubtotal());
            dto.setUnit(item.getUnit());
            dtos.add(dto);
        }
        return dtos;
    }
    
    /**
     * 启动RFID扫描（供前端调用）
     */
    public Map<String, Object> startRFIDScan() {
        try {
            rfidService.startScanning();
            logger.info("RFID扫描已启动");
            
            // 等待2秒收集数据
            Thread.sleep(2000);
            
            // 获取扫描结果
            Map<String, Integer> scanResults = rfidService.getScanResults();
            List<SalesItemDto> items = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;
            
            // 转换为销售商品项
            for (Map.Entry<String, Integer> entry : scanResults.entrySet()) {
                String rfidTag = entry.getKey();
                int quantity = entry.getValue();
                
                Product product = productService.getProductByRfidTag(rfidTag);
                if (product != null) {
                    SalesItemDto item = new SalesItemDto();
                    item.setProductId(product.getProductId());
                    item.setProductName(product.getProductName());
                    item.setBarcode(product.getBarcode());
                    item.setRfidTag(product.getRfidTag());
                    item.setQuantity(quantity);
                    item.setUnitPrice(product.getPrice());
                    item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
                    item.setUnit(product.getUnit());
                    
                    items.add(item);
                    totalAmount = totalAmount.add(item.getSubtotal());
                }
            }
            
            rfidService.stopScanning();
            
            Map<String, Object> result = new HashMap<>();
            result.put("items", items);
            result.put("totalAmount", totalAmount);
            result.put("itemCount", items.size());
            
            return result;
        } catch (Exception e) {
            logger.error("RFID扫描失败: {}", e.getMessage(), e);
            throw new RuntimeException("扫描失败: " + e.getMessage(), e);
        }
    }
}