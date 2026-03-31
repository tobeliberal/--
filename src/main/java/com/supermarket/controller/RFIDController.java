package com.supermarket.controller;

import com.supermarket.service.RFIDService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * RFID控制器类
 */
@RestController
@RequestMapping("/api/rfid")
public class RFIDController {
    
    @Autowired
    private RFIDService rfidService;
    
    /**
     * 初始化RFID读写器
     */
    @PostMapping("/init")
    public ResponseEntity<Map<String, Object>> initReader(@RequestBody Map<String, String> request) {
        try {
            String hostname = request.get("hostname");
            if (hostname == null || hostname.isEmpty()) {
                return ResponseEntity.badRequest().body(createResponse("error", "主机名不能为空"));
            }
            
            rfidService.initReader(hostname);
            return ResponseEntity.ok(createResponse("success", "RFID读写器初始化成功"));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createResponse("error", "初始化失败: " + e.getMessage()));
        }
    }
    
    /**
     * 开始扫描RFID标签
     */
    @PostMapping("/start-scan")
    public ResponseEntity<Map<String, Object>> startScanning() {
        try {
            rfidService.startScanning();
            return ResponseEntity.ok(createResponse("success", "扫描已开始"));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createResponse("error", "开始扫描失败: " + e.getMessage()));
        }
    }
    
    /**
     * 停止扫描RFID标签
     */
    @PostMapping("/stop-scan")
    public ResponseEntity<Map<String, Object>> stopScanning() {
        try {
            rfidService.stopScanning();
            return ResponseEntity.ok(createResponse("success", "扫描已停止"));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createResponse("error", "停止扫描失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取扫描状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        try {
            boolean isScanning = rfidService.isScanning();
            Map<String, Object> response = createResponse("success", "获取状态成功");
            response.put("isScanning", isScanning);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createResponse("error", "获取状态失败: " + e.getMessage()));
        }
    }
    
    /**
     * 关闭RFID读写器连接
     */
    @PostMapping("/close")
    public ResponseEntity<Map<String, Object>> closeReader() {
        try {
            rfidService.closeReader();
            return ResponseEntity.ok(createResponse("success", "RFID读写器已关闭"));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createResponse("error", "关闭读写器失败: " + e.getMessage()));
        }
    }
    
    /**
     * 手动触发库存更新（测试用）
     */
    @PostMapping("/manual-update")
    public ResponseEntity<Map<String, Object>> manualUpdateInventory(@RequestBody Map<String, Object> request) {
        try {
            String rfidTag = (String) request.get("rfidTag");
            Integer quantity = (Integer) request.get("quantity");
            
            if (rfidTag == null || rfidTag.isEmpty()) {
                return ResponseEntity.badRequest().body(createResponse("error", "RFID标签不能为空"));
            }
            
            if (quantity == null || quantity <= 0) {
                return ResponseEntity.badRequest().body(createResponse("error", "数量必须大于0"));
            }
            
            rfidService.manualUpdateInventory(rfidTag, quantity);
            return ResponseEntity.ok(createResponse("success", "手动更新库存成功"));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createResponse("error", "手动更新失败: " + e.getMessage()));
        }
    }
    
    /**
     * 创建统一的响应格式
     */
    private Map<String, Object> createResponse(String status, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", status);
        response.put("message", message);
        return response;
    }
}