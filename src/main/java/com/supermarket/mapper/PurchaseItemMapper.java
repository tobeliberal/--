package com.supermarket.mapper;

import com.supermarket.model.PurchaseItem;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PurchaseItemMapper {
    
    /**
     * 新增入库明细
     */
    @Insert("INSERT INTO purchase_items(purchase_id, product_id, quantity, unit_cost, subtotal, batch_number, expiry_date) 
             VALUES(#{purchaseId}, #{productId}, #{quantity}, #{unitCost}, #{subtotal}, #{batchNumber}, #{expiryDate})")
    @Options(useGeneratedKeys = true, keyProperty = "itemId")
    int insert(PurchaseItem purchaseItem);
    
    /**
     * 批量新增入库明细
     */
    @Insert({"<script>",
            "INSERT INTO purchase_items(purchase_id, product_id, quantity, unit_cost, subtotal, batch_number, expiry_date)",
            "VALUES",
            "<foreach collection='items' item='item' separator=','>",
            "(#{item.purchaseId}, #{item.productId}, #{item.quantity}, #{item.unitCost}, #{item.subtotal}, #{item.batchNumber}, #{item.expiryDate})",
            "</foreach>",
            "</script>"})
    int batchInsert(@Param("items") List<PurchaseItem> items);
    
    /**
     * 更新入库明细
     */
    @Update("UPDATE purchase_items SET quantity = #{quantity}, unit_cost = #{unitCost}, subtotal = #{subtotal}, 
             batch_number = #{batchNumber}, expiry_date = #{expiryDate} WHERE item_id = #{itemId}")
    int updateById(PurchaseItem purchaseItem);
    
    /**
     * 根据ID删除入库明细
     */
    @Delete("DELETE FROM purchase_items WHERE item_id = #{itemId}")
    int deleteById(Integer itemId);
    
    /**
     * 根据入库单ID删除所有明细
     */
    @Delete("DELETE FROM purchase_items WHERE purchase_id = #{purchaseId}")
    int deleteByPurchaseId(Integer purchaseId);
    
    /**
     * 根据ID查询入库明细
     */
    @Select("SELECT * FROM purchase_items WHERE item_id = #{itemId}")
    PurchaseItem selectById(Integer itemId);
    
    /**
     * 根据入库单ID查询所有明细
     */
    @Select("SELECT * FROM purchase_items WHERE purchase_id = #{purchaseId}")
    List<PurchaseItem> selectByPurchaseId(Integer purchaseId);
    
    /**
     * 根据商品ID查询入库记录
     */
    @Select("SELECT * FROM purchase_items WHERE product_id = #{productId} ORDER BY purchase_id DESC")
    List<PurchaseItem> selectByProductId(Integer productId);
    
    /**
     * 查询入库明细详情（包含商品信息）
     */
    @Select("SELECT pi.*, p.product_name, p.specification 
             FROM purchase_items pi 
             LEFT JOIN products p ON pi.product_id = p.product_id
             WHERE pi.item_id = #{itemId}")
    PurchaseItem selectDetailById(Integer itemId);
    
    /**
     * 查询入库单的所有明细详情（包含商品信息）
     */
    @Select("SELECT pi.*, p.product_name, p.specification 
             FROM purchase_items pi 
             LEFT JOIN products p ON pi.product_id = p.product_id
             WHERE pi.purchase_id = #{purchaseId}")
    List<PurchaseItem> selectDetailsByPurchaseId(Integer purchaseId);
    
    /**
     * 统计指定入库单的总数量
     */
    @Select("SELECT SUM(quantity) FROM purchase_items WHERE purchase_id = #{purchaseId}")
    Integer sumQuantityByPurchaseId(Integer purchaseId);
    
    /**
     * 统计指定入库单的总金额
     */
    @Select("SELECT SUM(subtotal) FROM purchase_items WHERE purchase_id = #{purchaseId}")
    Double sumSubtotalByPurchaseId(Integer purchaseId);
    
    /**
     * 查询指定商品在指定时间范围内的入库记录
     */
    @Select({"<script>",
            "SELECT pi.*, po.create_time as order_time 
             FROM purchase_items pi 
             LEFT JOIN purchase_orders po ON pi.purchase_id = po.purchase_id
             WHERE pi.product_id = #{productId}",
            "<if test='startTime != null'> AND po.create_time >= #{startTime}</if>",
            "<if test='endTime != null'> AND po.create_time <= #{endTime}</if>",
            "ORDER BY po.create_time DESC",
            "</script>"})
    List<PurchaseItem> selectProductPurchaseHistory(@Param("productId") Integer productId,
                                                  @Param("startTime") java.util.Date startTime,
                                                  @Param("endTime") java.util.Date endTime);
}