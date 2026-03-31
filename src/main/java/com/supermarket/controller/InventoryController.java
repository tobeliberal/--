package com.supermarket.controller;

import com.supermarket.service.InventoryService;
import com.supermarket.vo.BaseResult;
import com.supermarket.vo.InventoryAlertVO;
import com.supermarket.vo.InventoryVO;
import com.supermarket.vo.PageResult;
import com.supermarket.vo.UpdateInventoryRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);
    
    @Autowired
    private InventoryService inventoryService;
    
    /**
     * 获取库存列表
     */
    @GetMapping("/list")
    public ResponseEntity<PageResult<InventoryVO>> getInventoryList(
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) String keyword) {
        try {
            // 参数验证
            if (page < 1) page = 1;
            if (size < 1 || size > 100) size = 10;
            
            // 计算偏移量
            int offset = (page - 1) * size;
            
            logger.info("获取库存列表 - 页码: {}, 每页大小: {}, 关键词: {}", page, size, keyword);
            
            // 获取库存数据
            List<?> inventoryList;
            int total;
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                inventoryList = inventoryService.searchInventory(keyword.trim());
                total = inventoryList.size();
                // 对于搜索结果进行手动分页
                int startIndex = offset;
                int endIndex = Math.min(offset + size, total);
                if (startIndex < total) {
                    inventoryList = inventoryList.subList(startIndex, endIndex);
                } else {
                    inventoryList = new ArrayList<>();
                }
            } else {
                inventoryList = inventoryService.getInventoryByPage(offset, size);
                total = inventoryService.getInventoryCount();
            }
            
            // 转换为VO对象
            List<InventoryVO> voList = convertToInventoryVOList(inventoryList);
            
            // 创建分页结果
            PageResult<InventoryVO> result = PageResult.success(total, voList, page, size);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("获取库存列表失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(PageResult.success(0, new ArrayList<>(), page, size));
        }
    }
    
    /**
     * 获取库存预警列表
     */
    @GetMapping("/alerts")
    public ResponseEntity<List<InventoryAlertVO>> getInventoryAlerts() {
        try {
            logger.info("获取库存预警列表");
            
            // 获取低库存商品
            List<?> lowStockList = inventoryService.getLowStockInventory();
            
            // 转换为预警VO对象
            List<InventoryAlertVO> alerts = convertToInventoryAlertVOList(lowStockList);
            
            return ResponseEntity.ok(alerts);
        } catch (Exception e) {
            logger.error("获取库存预警列表失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
    
    /**
     * 更新库存信息
     */
    @PutMapping("/{productId}")
    public ResponseEntity<BaseResult> updateInventory(
            @PathVariable Long productId,
            @RequestBody @Valid UpdateInventoryRequest request) {
        try {
            logger.info("更新库存信息 - 商品ID: {}, 数量: {}, 最小库存阈值: {}", 
                      productId, request.getQuantity(), request.getMinQuantity());
            
            // 参数验证
            if (productId == null || productId <= 0) {
                return ResponseEntity.ok(BaseResult.error("商品ID无效"));
            }
            
            if (request.getQuantity() == null || request.getQuantity() < 0) {
                return ResponseEntity.ok(BaseResult.error("库存数量不能为负数"));
            }
            
            if (request.getMinQuantity() != null && request.getMinQuantity() < 0) {
                return ResponseEntity.ok(BaseResult.error("最小库存阈值不能为负数"));
            }
            
            // 重置库存数量
            boolean success = inventoryService.resetStock(productId.intValue(), request.getQuantity());
            
            // 如果还需要更新最小库存阈值
            if (success && request.getMinQuantity() != null) {
                inventoryService.updateMinQuantity(productId.intValue(), request.getMinQuantity());
            }
            
            if (success) {
                logger.info("库存更新成功 - 商品ID: {}", productId);
                return ResponseEntity.ok(BaseResult.success("库存更新成功"));
            } else {
                logger.warn("库存更新失败 - 商品ID: {}", productId);
                return ResponseEntity.ok(BaseResult.error("库存更新失败，商品不存在或库存记录不存在"));
            }
        } catch (Exception e) {
            logger.error("更新库存信息异常: {}", e.getMessage(), e);
            return ResponseEntity.ok(BaseResult.error("系统异常，请稍后重试"));
        }
    }
    
    /**
     * 将库存列表转换为VO列表
     */
    private List<InventoryVO> convertToInventoryVOList(List<?> inventoryList) {
        List<InventoryVO> voList = new ArrayList<>();
        
        if (inventoryList == null) {
            return voList;
        }
        
        for (Object obj : inventoryList) {
            if (obj instanceof com.supermarket.model.Inventory) {
                com.supermarket.model.Inventory inventory = (com.supermarket.model.Inventory) obj;
                InventoryVO vo = new InventoryVO();
                vo.setInventoryId(inventory.getInventoryId());
                vo.setProductId(inventory.getProductId());
                vo.setQuantity(inventory.getQuantity() != null ? inventory.getQuantity() : 0);
                vo.setMinQuantity(inventory.getMinQuantity() != null ? inventory.getMinQuantity() : 0);
                vo.setUpdateTime(inventory.getUpdateTime());
                vo.setIsLowStock(inventory.getQuantity() != null && inventory.getMinQuantity() != null 
                               && inventory.getQuantity() <= inventory.getMinQuantity());
                
                // 设置商品信息
                if (inventory.getProduct() != null) {
                    vo.setProductName(inventory.getProduct().getProductName());
                    vo.setProductCode(inventory.getProduct().getProductCode());
                    if (inventory.getProduct().getCategory() != null) {
                        vo.setCategoryName(inventory.getProduct().getCategory().getCategoryName());
                    }
                }
                
                voList.add(vo);
            }
        }
        
        return voList;
    }
    
    /**
     * 将低库存列表转换为预警VO列表
     */
    private List<InventoryAlertVO> convertToInventoryAlertVOList(List<?> lowStockList) {
        List<InventoryAlertVO> voList = new ArrayList<>();
        
        if (lowStockList == null) {
            return voList;
        }
        
        for (Object obj : lowStockList) {
            if (obj instanceof com.supermarket.model.Inventory) {
                com.supermarket.model.Inventory inventory = (com.supermarket.model.Inventory) obj;
                Integer quantity = inventory.getQuantity() != null ? inventory.getQuantity() : 0;
                Integer minQuantity = inventory.getMinQuantity() != null ? inventory.getMinQuantity() : 0;
                
                InventoryAlertVO vo = new InventoryAlertVO();
                vo.setInventoryId(inventory.getInventoryId());
                vo.setProductId(inventory.getProductId());
                vo.setCurrentQuantity(quantity);
                vo.setMinQuantity(minQuantity);
                vo.setShortage(minQuantity > quantity ? minQuantity - quantity : 0);
                
                // 计算预警级别
                String alertLevel;
                if (minQuantity <= 0 || quantity <= 0) {
                    alertLevel = "紧急";
                } else {
                    int ratio = (quantity * 100) / minQuantity;
                    if (ratio <= 30) {
                        alertLevel = "紧急";
                    } else if (ratio <= 60) {
                        alertLevel = "警告";
                    } else {
                        alertLevel = "提示";
                    }
                }
                vo.setAlertLevel(alertLevel);
                
                // 设置商品信息
                if (inventory.getProduct() != null) {
                    vo.setProductName(inventory.getProduct().getProductName());
                    vo.setProductCode(inventory.getProduct().getProductCode());
                }
                
                voList.add(vo);
            }
        }
        
        return voList;
    }
}