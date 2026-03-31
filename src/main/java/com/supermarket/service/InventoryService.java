package com.supermarket.service;

import com.supermarket.model.Inventory;
import java.util.List;

/**
 * 库存业务逻辑层接口
 */
public interface InventoryService {
    
    /**
     * 新增库存记录
     * @param inventory 库存信息
     * @return 是否成功
     */
    boolean addInventory(Inventory inventory);
    
    /**
     * 更新库存信息
     * @param inventory 库存信息
     * @return 是否成功
     */
    boolean updateInventory(Inventory inventory);
    
    /**
     * 根据ID删除库存记录
     * @param inventoryId 库存ID
     * @return 是否成功
     */
    boolean deleteInventory(Integer inventoryId);
    
    /**
     * 根据ID查询库存
     * @param inventoryId 库存ID
     * @return 库存信息
     */
    Inventory getInventoryById(Integer inventoryId);
    
    /**
     * 根据商品ID查询库存
     * @param productId 商品ID
     * @return 库存信息
     */
    Inventory getInventoryByProductId(Integer productId);
    
    /**
     * 查询所有库存记录
     * @return 库存列表
     */
    List<Inventory> getAllInventory();
    
    /**
     * 分页查询库存
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 库存列表
     */
    List<Inventory> getInventoryByPage(Integer offset, Integer limit);
    
    /**
     * 查询低库存商品
     * @return 低库存商品列表
     */
    List<Inventory> getLowStockInventory();
    
    /**
     * 增加库存
     * @param productId 商品ID
     * @param quantity 增加数量
     * @return 是否成功
     */
    boolean increaseStock(Integer productId, Integer quantity);
    
    /**
     * 减少库存
     * @param productId 商品ID
     * @param quantity 减少数量
     * @return 是否成功
     */
    boolean decreaseStock(Integer productId, Integer quantity);
    
    /**
     * 检查库存是否充足
     * @param productId 商品ID
     * @param quantity 检查数量
     * @return 是否充足
     */
    boolean checkStock(Integer productId, Integer quantity);
    
    /**
     * 搜索库存
     * @param keyword 关键字（商品名称、RFID标签）
     * @return 库存列表
     */
    List<Inventory> searchInventory(String keyword);
    
    /**
     * 获取库存总数
     * @return 库存总数
     */
    int getInventoryCount();
    
    /**
     * 获取低库存商品数量
     * @return 低库存商品数量
     */
    int getLowStockCount();
    
    /**
     * 获取商品的当前库存量
     * @param productId 商品ID
     * @return 库存量
     */
    Integer getStockQuantity(Integer productId);
    
    /**
     * 更新最小库存量
     * @param productId 商品ID
     * @param minQuantity 最小库存量
     * @return 是否成功
     */
    boolean updateMinQuantity(Integer productId, Integer minQuantity);
    
    /**
     * 批量更新库存
     * @param inventories 库存列表
     * @return 是否成功
     */
    boolean batchUpdateInventory(List<Inventory> inventories);
    
    /**
     * 重置库存数量
     * @param productId 商品ID
     * @param quantity 新数量
     * @return 是否成功
     */
    boolean resetStock(Integer productId, Integer quantity);
}