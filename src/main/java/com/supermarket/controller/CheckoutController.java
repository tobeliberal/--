package com.supermarket.controller;

import com.supermarket.service.CheckoutService;
import com.supermarket.service.dto.CheckoutRequest;
import com.supermarket.service.dto.QuickCheckoutRequest;
import com.supermarket.service.dto.CheckoutResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

/**
 * 智能收银结账控制器
 */
@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {
    
    private static final Logger logger = LoggerFactory.getLogger(CheckoutController.class);
    
    @Autowired
    private CheckoutService checkoutService;
    
    /**
     * 智能收银结账接口
     */
    @PostMapping("/submit")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest request) {
        logger.info("接收到结账请求");
        try {
            CheckoutResult result = checkoutService.checkout(request);
            logger.info("结账成功，订单号: {}", result.getOrderNo());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("结账失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * RFID快速结账接口
     */
    @PostMapping("/quick")
    public ResponseEntity<?> quickCheckout(@RequestBody QuickCheckoutRequest request) {
        logger.info("接收到快速结账请求");
        try {
            CheckoutResult result = checkoutService.quickCheckout(request);
            logger.info("快速结账成功，订单号: {}", result.getOrderNo());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("快速结账失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * 启动RFID扫描接口
     */
    @PostMapping("/rfid/scan")
    public ResponseEntity<?> startRFIDScan() {
        logger.info("接收到RFID扫描请求");
        try {
            Map<String, Object> result = checkoutService.startRFIDScan();
            logger.info("RFID扫描完成，扫描到 {} 件商品", result.get("itemCount"));
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("RFID扫描失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * 获取收银统计信息接口
     */
    @GetMapping("/stats/today")
    public ResponseEntity<?> getTodayStats() {
        logger.info("接收到获取今日统计信息请求");
        try {
            // 这里可以从SalesOrderService获取今日销售统计数据
            // 暂时返回模拟数据
            Map<String, Object> stats = Map.of(
                "todaySalesAmount", 12850.50,
                "todayOrderCount", 156,
                "averageOrderAmount", 82.37
            );
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("获取统计信息失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * 测试连接接口
     */
    @GetMapping("/test")
    public ResponseEntity<?> testConnection() {
        return ResponseEntity.ok(Map.of("message", "智能收银系统连接正常", "status", "OK"));
    }
}