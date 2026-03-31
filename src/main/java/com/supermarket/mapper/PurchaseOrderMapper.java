package com.supermarket.mapper;

import com.supermarket.model.PurchaseOrder;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Date;

@Mapper
public interface PurchaseOrderMapper {
    
    /**
     * 新增入库单
     */
    @Insert("INSERT INTO purchase_orders(order_number, supplier_id, user_id, total_quantity, total_amount, status, remark, create_time, update_time) 
             VALUES(#{orderNumber}, #{supplierId}, #{userId}, #{totalQuantity}, #{totalAmount}, #{status}, #{remark}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "purchaseId")
    int insert(PurchaseOrder purchaseOrder);
    
    /**
     * 更新入库单
     */
    @Update("UPDATE purchase_orders SET status = #{status}, remark = #{remark}, update_time = #{updateTime} 
             WHERE purchase_id = #{purchaseId}")
    int updateById(PurchaseOrder purchaseOrder);
    
    /**
     * 更新入库单状态
     */
    @Update("UPDATE purchase_orders SET status = #{status}, update_time = #{updateTime} WHERE purchase_id = #{purchaseId}")
    int updateStatus(@Param("purchaseId") Integer purchaseId, @Param("status") String status, @Param("updateTime") Date updateTime);
    
    /**
     * 根据ID删除入库单
     */
    @Delete("DELETE FROM purchase_orders WHERE purchase_id = #{purchaseId}")
    int deleteById(Integer purchaseId);
    
    /**
     * 根据ID查询入库单
     */
    @Select("SELECT * FROM purchase_orders WHERE purchase_id = #{purchaseId}")
    PurchaseOrder selectById(Integer purchaseId);
    
    /**
     * 根据订单号查询入库单
     */
    @Select("SELECT * FROM purchase_orders WHERE order_number = #{orderNumber}")
    PurchaseOrder selectByOrderNumber(String orderNumber);
    
    /**
     * 查询所有入库单
     */
    @Select("SELECT * FROM purchase_orders ORDER BY create_time DESC")
    List<PurchaseOrder> selectAll();
    
    /**
     * 分页查询入库单
     */
    @Select("SELECT * FROM purchase_orders ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<PurchaseOrder> selectByPage(@Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 根据供应商ID查询入库单
     */
    @Select("SELECT * FROM purchase_orders WHERE supplier_id = #{supplierId} ORDER BY create_time DESC")
    List<PurchaseOrder> selectBySupplierId(Integer supplierId);
    
    /**
     * 根据用户ID查询入库单
     */
    @Select("SELECT * FROM purchase_orders WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<PurchaseOrder> selectByUserId(Integer userId);
    
    /**
     * 根据状态查询入库单
     */
    @Select("SELECT * FROM purchase_orders WHERE status = #{status} ORDER BY create_time DESC")
    List<PurchaseOrder> selectByStatus(String status);
    
    /**
     * 根据时间范围查询入库单
     */
    @Select("SELECT * FROM purchase_orders WHERE create_time BETWEEN #{startTime} AND #{endTime} ORDER BY create_time DESC")
    List<PurchaseOrder> selectByDateRange(@Param("startTime") Date startTime, @Param("endTime") Date endTime);
    
    /**
     * 查询入库单总数量
     */
    @Select("SELECT COUNT(*) FROM purchase_orders")
    int count();
    
    /**
     * 查询指定条件的入库单数量
     */
    @Select({"<script>",
            "SELECT COUNT(*) FROM purchase_orders WHERE 1=1",
            "<if test='supplierId != null'> AND supplier_id = #{supplierId}</if>",
            "<if test='userId != null'> AND user_id = #{userId}</if>",
            "<if test='status != null'> AND status = #{status}</if>",
            "<if test='startTime != null'> AND create_time >= #{startTime}</if>",
            "<if test='endTime != null'> AND create_time <= #{endTime}</if>",
            "</script>"})
    int countByCondition(@Param("supplierId") Integer supplierId, 
                        @Param("userId") Integer userId, 
                        @Param("status") String status,
                        @Param("startTime") Date startTime,
                        @Param("endTime") Date endTime);
    
    /**
     * 查询入库单详情（包含供应商和用户信息）
     */
    @Select("SELECT po.*, s.supplier_name, u.username, u.real_name 
             FROM purchase_orders po 
             LEFT JOIN suppliers s ON po.supplier_id = s.supplier_id
             LEFT JOIN users u ON po.user_id = u.user_id
             WHERE po.purchase_id = #{purchaseId}")
    PurchaseOrder selectDetailById(Integer purchaseId);
}