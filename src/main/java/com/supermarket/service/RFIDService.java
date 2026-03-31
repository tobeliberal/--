package com.supermarket.service;

import com.supermarket.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RFID服务类
 */
@Service
public class RFIDService {
    
    private static final Logger log = LoggerFactory.getLogger(RFIDService.class);
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private InventoryService inventoryService;
    
    // RFID读写器实例
    private Reader reader;
    
    // 扫描状态标志
    private boolean isScanning = false;
    
    /**
     * 初始化RFID读写器
     */
    public void initReader(String hostname) {
        try {
            // 创建RFID读写器实例
            reader = new Reader(hostname);
            // 连接到读写器
            reader.connect();
            
            // 配置读写器参数
            Settings settings = reader.queryDefaultSettings();
            // 启用天线1和天线2
            settings.getAntennas().getAntenna(1).setEnabled(true);
            settings.getAntennas().getAntenna(2).setEnabled(true);
            // 设置搜索模式为双目标
            settings.setSearchMode(SearchMode.DualTarget);
            // 设置会话为2
            settings.setSession(2);
            // 应用设置
            reader.applySettings(settings);
            
            log.info("RFID读写器初始化成功: {}", hostname);
            
        } catch (Exception e) {
            log.error("RFID读写器初始化失败", e);
            throw new RuntimeException("RFID读写器初始化失败", e);
        }
    }
    
    /**
     * 开始扫描商品
     */
    public void startScanning() {
        if (isScanning) {
            log.warn("扫描已经在进行中");
            return;
        }
        
        try {
            // 确保读写器已初始化
            if (reader == null) {
                throw new IllegalStateException("RFID读写器尚未初始化");
            }
            
            // 添加标签读取监听器
            reader.addTagReportListener(new TagReportListener() {
                @Override
                public void onTagReport(Reader reader, TagReport report) {
                    // 处理读取到的标签
                    processTags(report.getTags());
                }
            });
            
            // 开始读取
            reader.start();
            isScanning = true;
            log.info("RFID标签扫描已开始");
            
        } catch (Exception e) {
            log.error("开始扫描失败", e);
            throw new RuntimeException("开始扫描失败", e);
        }
    }
    
    /**
     * 处理读取到的标签
     */
    private void processTags(List<Tag> tags) {
        Map<String, Integer> tagCounts = new HashMap<>();
        
        // 统计每个标签的出现次数（防重）
        for (Tag tag : tags) {
            String epc = tag.getEpc().toString();
            tagCounts.put(epc, tagCounts.getOrDefault(epc, 0) + 1);
        }
        
        log.info("扫描到 {} 个不同的RFID标签", tagCounts.size());
        
        // 批量处理商品入库
        for (Map.Entry<String, Integer> entry : tagCounts.entrySet()) {
            String rfidTag = entry.getKey();
            int quantity = entry.getValue();
            
            processProductInbound(rfidTag, quantity);
        }
    }
    
    /**
     * 处理商品入库
     */
    private void processProductInbound(String rfidTag, int quantity) {
        try {
            // 根据RFID标签查询商品信息
            Product product = productService.getProductByRfidTag(rfidTag);
            
            if (product == null) {
                log.warn("未找到RFID标签对应的商品: {}", rfidTag);
                return;
            }
            
            // 更新库存（使用用户要求的特定实现方法）
            inventoryService.updateInventory(product.getProductId(), quantity);
            
            log.info("商品入库成功: {} × {}", product.getProductName(), quantity);
            
        } catch (Exception e) {
            log.error("商品入库处理失败: {}", rfidTag, e);
        }
    }
    
    /**
     * 停止扫描
     */
    public void stopScanning() {
        if (!isScanning) {
            log.warn("扫描尚未开始");
            return;
        }
        
        try {
            if (reader != null) {
                reader.stop();
                reader.removeTagReportListeners();
            }
            isScanning = false;
            log.info("RFID标签扫描已停止");
        } catch (Exception e) {
            log.error("停止扫描失败", e);
            throw new RuntimeException("停止扫描失败", e);
        }
    }
    
    /**
     * 获取扫描状态
     */
    public boolean isScanning() {
        return isScanning;
    }
    
    /**
     * 关闭RFID读写器连接
     */
    public void closeReader() {
        if (reader != null) {
            try {
                if (isScanning) {
                    stopScanning();
                }
                reader.disconnect();
                reader = null;
                log.info("RFID读写器已关闭");
            } catch (Exception e) {
                log.error("关闭RFID读写器失败", e);
                throw new RuntimeException("关闭RFID读写器失败", e);
            }
        }
    }
    
    /**
     * 手动更新库存（用于测试）
     */
    public void manualUpdateInventory(String rfidTag, int quantity) {
        try {
            processProductInbound(rfidTag, quantity);
            log.info("手动更新库存成功: RFID标签={}, 数量={}", rfidTag, quantity);
        } catch (Exception e) {
            log.error("手动更新库存失败", e);
            throw new RuntimeException("手动更新库存失败", e);
        }
    }
    
    // 内部接口和类，模拟RFID读写器API（在实际项目中应使用真实的RFID读写器SDK）
    
    /**
     * RFID读写器接口
     */
    private interface Reader {
        void connect() throws Exception;
        void disconnect() throws Exception;
        Settings queryDefaultSettings() throws Exception;
        void applySettings(Settings settings) throws Exception;
        void addTagReportListener(TagReportListener listener);
        void removeTagReportListeners();
        void start() throws Exception;
        void stop() throws Exception;
    }
    
    /**
     * 读写器设置类
     */
    private interface Settings {
        Antennas getAntennas();
        void setSearchMode(SearchMode mode);
        void setSession(int session);
    }
    
    /**
     * 天线配置类
     */
    private interface Antennas {
        Antenna getAntenna(int index);
    }
    
    /**
     * 单个天线配置类
     */
    private interface Antenna {
        void setEnabled(boolean enabled);
    }
    
    /**
     * 搜索模式枚举
     */
    private enum SearchMode {
        DualTarget
    }
    
    /**
     * 标签报告监听器接口
     */
    private interface TagReportListener {
        void onTagReport(Reader reader, TagReport report);
    }
    
    /**
     * 标签报告类
     */
    private interface TagReport {
        List<Tag> getTags();
    }
    
    /**
     * RFID标签类
     */
    private interface Tag {
        Epc getEpc();
    }
    
    /**
     * 标签EPC类
     */
    private interface Epc {
        String toString();
    }
}