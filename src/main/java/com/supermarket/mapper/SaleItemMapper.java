package com.supermarket.mapper;

import com.supermarket.model.SaleItem;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface SaleItemMapper {
    
    /**
     * 新增销售明细
     */
    @Insert("INSERT INTO sale_items(order_id, product_id, quantity, unit_price, subtotal, barcode, rfid_tag, discount_amount) 
             VALUES(#{orderId}, #{productId}, #{quantity}, #{unitPrice}, #{subtotal}, #{barcode}, #{rfidTag}, #{discountAmount})")
    @Options(useGeneratedKeys = true, keyProperty = "itemId")
    int insert(SaleItem saleItem);
    
    /**
     * 批量新增销售明细
     */
    @Insert({"<script>",
            "INSERT INTO sale_items(order_id, product_id, quantity, unit_price, subtotal, barcode, rfid_tag, discount_amount)",
            "VALUES",
            "<foreach collection='items' item='item' separator=','>",
            "(#{item.orderId}, #{item.productId}, #{item.quantity}, #{item.unitPrice}, #{item.subtotal}, #{item.barcode}, #{item.rfidTag}, #{item.discountAmount})",
            "</foreach>",
            "</script>"})
    int batchInsert(@Param("items") List<SaleItem> items);
    
    /**
     * 更新销售明细
     */
    @Update("UPDATE sale_items SET quantity = #{quantity}, unit_price = #{unitPrice}, subtotal = #{subtotal}, 
             barcode = #{barcode}, rfid_tag = #{rfidTag}, discount_amount = #{discountAmount} WHERE item_id = #{itemId}")
    int updateById(SaleItem saleItem);
    
    /**
     * 根据ID删除销售明细
     */
    @Delete("DELETE FROM sale_items WHERE item_id = #{itemId}")
    int deleteById(Integer itemId);
    
    /**
     * 根据订单ID删除所有明细
     */
    @Delete("DELETE FROM sale_items WHERE order_id = #{orderId}")
    int deleteByOrderId(Integer orderId);
    
    /**
     * 根据ID查询销售明细
     */
    @Select("SELECT * FROM sale_items WHERE item_id = #{itemId}")
    SaleItem selectById(Integer itemId);
    
    /**
     * 根据订单ID查询所有明细
     */
    @Select("SELECT * FROM sale_items WHERE order_id = #{orderId}")
    List<SaleItem> selectByOrderId(Integer orderId);
    
    /**
     * 根据商品ID查询销售记录
     */
    @Select("SELECT * FROM sale_items WHERE product_id = #{productId} ORDER BY order_id DESC")
    List<SaleItem> selectByProductId(Integer productId);
    
    /**
     * 根据RFID标签查询销售记录
     */
    @Select("SELECT * FROM sale_items WHERE rfid_tag = #{rfidTag}")
    SaleItem selectByRfidTag(String rfidTag);
    
    /**
     * 根据条形码查询销售记录
     */
    @Select("SELECT * FROM sale_items WHERE barcode = #{barcode} ORDER BY order_id DESC")
    List<SaleItem> selectByBarcode(String barcode);
    
    /**
     * 查询销售明细详情（包含商品信息）
     */
    @Select("SELECT si.*, p.product_name, p.specification, p.unit 
             FROM sale_items si 
             LEFT JOIN products p ON si.product_id = p.product_id
             WHERE si.item_id = #{itemId}")
    SaleItem selectDetailById(Integer itemId);
    
    /**
     * 查询订单的所有明细详情（包含商品信息）
     */
    @Select("SELECT si.*, p.product_name, p.specification, p.unit 
             FROM sale_items si 
             LEFT JOIN products p ON si.product_id = p.product_id
             WHERE si.order_id = #{orderId}")
    List<SaleItem> selectDetailsByOrderId(Integer orderId);
    
    /**
     * 统计指定订单的总数量
     */
    @Select("SELECT SUM(quantity) FROM sale_items WHERE order_id = #{orderId}")
    Integer sumQuantityByOrderId(Integer orderId);
    
    /**
     * 统计指定订单的总金额
     */
    @Select("SELECT SUM(subtotal) FROM sale_items WHERE order_id = #{orderId}")
    Double sumSubtotalByOrderId(Integer orderId);
    
    /**
     * 统计指定订单的总折扣
     */
    @Select("SELECT SUM(discount_amount) FROM sale_items WHERE order_id = #{orderId}")
    Double sumDiscountByOrderId(Integer orderId);
    
    /**
     * 查询热门商品（按销售数量排序）
     */
    @Select({"<script>",
            "SELECT si.product_id, p.product_name, SUM(si.quantity) as totalQuantity, SUM(si.subtotal) as totalSales 
             FROM sale_items si 
             LEFT JOIN products p ON si.product_id = p.product_id
             LEFT JOIN sales_orders so ON si.order_id = so.order_id
             WHERE 1=1",
            "<if test='startTime != null'> AND so.create_time >= #{startTime}</if>",
            "<if test='endTime != null'> AND so.create_time <= #{endTime}</if>",
            "GROUP BY si.product_id, p.product_name
             ORDER BY totalQuantity DESC
             LIMIT #{limit}",
            "</script>"})
    List<Map<String, Object>> selectHotProducts(@Param("startTime") java.util.Date startTime,
                                              @Param("endTime") java.util.Date endTime,
                                              @Param("limit") Integer limit);
    
    /**
     * 查询销售明细（按时间范围）
     */
    @Select({"<script>",
            "SELECT si.*, p.product_name, so.order_number, so.create_time as order_time 
             FROM sale_items si 
             LEFT JOIN products p ON si.product_id = p.product_id
             LEFT JOIN sales_orders so ON si.order_id = so.order_id
             WHERE 1=1",
            "<if test='startTime != null'> AND so.create_time >= #{startTime}</if>",
            "<if test='endTime != null'> AND so.create_time <= #{endTime}</if>",
            "<if test='productId != null'> AND si.product_id = #{productId}</if>",
            "ORDER BY so.create_time DESC",
            "</script>"})
    List<Map<String, Object>> selectByTimeRange(@Param("startTime") java.util.Date startTime,
                                              @Param("endTime") java.util.Date endTime,
                                              @Param("productId") Integer productId);
}