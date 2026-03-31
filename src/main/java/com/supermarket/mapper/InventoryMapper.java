package com.supermarket.mapper;

import com.supermarket.model.Inventory;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface InventoryMapper {
    
    /**
     * 新增库存记录
     */
    @Insert("INSERT INTO inventory(product_id, quantity, min_quantity) VALUES(#{productId}, #{quantity}, #{minQuantity})")
    @Options(useGeneratedKeys = true, keyProperty = "inventoryId")
    int insert(Inventory inventory);
    
    /**
     * 更新库存记录
     */
    @Update("UPDATE inventory SET quantity = #{quantity}, min_quantity = #{minQuantity} WHERE inventory_id = #{inventoryId}")
    int updateById(Inventory inventory);
    
    /**
     * 更新库存数量
     */
    @Update("UPDATE inventory SET quantity = #{quantity} WHERE product_id = #{productId}")
    int updateQuantity(@Param("productId") Integer productId, @Param("quantity") Integer quantity);
    
    /**
     * 增加库存
     */
    @Update("UPDATE inventory SET quantity = quantity + #{quantity} WHERE product_id = #{productId}")
    int increaseQuantity(@Param("productId") Integer productId, @Param("quantity") Integer quantity);
    
    /**
     * 减少库存
     */
    @Update("UPDATE inventory SET quantity = quantity - #{quantity} WHERE product_id = #{productId} AND quantity >= #{quantity}")
    int decreaseQuantity(@Param("productId") Integer productId, @Param("quantity") Integer quantity);
    
    /**
     * 根据ID删除库存记录
     */
    @Delete("DELETE FROM inventory WHERE inventory_id = #{inventoryId}")
    int deleteById(Integer inventoryId);
    
    /**
     * 根据商品ID删除库存记录
     */
    @Delete("DELETE FROM inventory WHERE product_id = #{productId}")
    int deleteByProductId(Integer productId);
    
    /**
     * 根据ID查询库存
     */
    @Select("SELECT * FROM inventory WHERE inventory_id = #{inventoryId}")
    Inventory selectById(Integer inventoryId);
    
    /**
     * 根据商品ID查询库存
     */
    @Select("SELECT * FROM inventory WHERE product_id = #{productId}")
    Inventory selectByProductId(Integer productId);
    
    /**
     * 查询所有库存记录
     */
    @Select("SELECT * FROM inventory")
    List<Inventory> selectAll();
    
    /**
     * 查询库存不足的商品
     */
    @Select("SELECT * FROM inventory WHERE quantity <= min_quantity")
    List<Inventory> selectLowStock();
    
    /**
     * 查询商品库存信息（包含商品详情）
     */
    @Select("SELECT i.*, p.product_name, p.price, p.rfid_tag FROM inventory i LEFT JOIN products p ON i.product_id = p.product_id")
    List<Inventory> selectWithProductInfo();
    
    /**
     * 批量查询库存
     */
    @Select({"<script>",
            "SELECT * FROM inventory WHERE product_id IN (",
            "<foreach collection='productIds' item='productId' separator=','>",
            "#{productId}",
            "</foreach>",
            ")",
            "</script>"})
    List<Inventory> selectByProductIds(@Param("productIds") List<Integer> productIds);
}