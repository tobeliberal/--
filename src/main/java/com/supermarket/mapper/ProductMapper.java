package com.supermarket.mapper;

import com.supermarket.model.Product;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ProductMapper {
    
    /**
     * 新增商品
     */
    @Insert("INSERT INTO products(product_name, category_id, supplier_id, rfid_tag, price, cost, specification, description, status) VALUES(#{productName}, #{categoryId}, #{supplierId}, #{rfidTag}, #{price}, #{cost}, #{specification}, #{description}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "productId")
    int insert(Product product);
    
    /**
     * 根据ID更新商品
     */
    @Update("UPDATE products SET product_name = #{productName}, category_id = #{categoryId}, supplier_id = #{supplierId}, rfid_tag = #{rfidTag}, price = #{price}, cost = #{cost}, specification = #{specification}, description = #{description}, status = #{status} WHERE product_id = #{productId}")
    int updateById(Product product);
    
    /**
     * 根据ID删除商品
     */
    @Delete("DELETE FROM products WHERE product_id = #{productId}")
    int deleteById(Integer productId);
    
    /**
     * 根据ID查询商品
     */
    @Select("SELECT p.*, c.category_name, s.supplier_name FROM products p LEFT JOIN categories c ON p.category_id = c.category_id LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.product_id = #{productId}")
    Product selectById(Integer productId);
    
    /**
     * 根据RFID标签查询商品
     */
    @Select("SELECT p.*, c.category_name, s.supplier_name FROM products p LEFT JOIN categories c ON p.category_id = c.category_id LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.rfid_tag = #{rfidTag}")
    Product selectByRfid(String rfidTag);
    

    
    /**
     * 查询所有商品
     */
    @Select("SELECT p.*, c.category_name, s.supplier_name FROM products p LEFT JOIN categories c ON p.category_id = c.category_id LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id")
    List<Product> selectAll();
    
    /**
     * 查询所有上架商品
     */
    @Select("SELECT p.*, c.category_name, s.supplier_name FROM products p LEFT JOIN categories c ON p.category_id = c.category_id LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.status = 1")
    List<Product> selectEnabled();
    
    /**
     * 根据类别ID查询商品
     */
    @Select("SELECT p.*, c.category_name, s.supplier_name FROM products p LEFT JOIN categories c ON p.category_id = c.category_id LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.category_id = #{categoryId}")
    List<Product> selectByCategoryId(Integer categoryId);
    
    /**
     * 根据供应商ID查询商品
     */
    @Select("SELECT p.*, c.category_name, s.supplier_name FROM products p LEFT JOIN categories c ON p.category_id = c.category_id LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.supplier_id = #{supplierId}")
    List<Product> selectBySupplierId(Integer supplierId);
    
    /**
     * 根据商品名称模糊查询
     */
    @Select("SELECT p.*, c.category_name, s.supplier_name FROM products p LEFT JOIN categories c ON p.category_id = c.category_id LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.product_name LIKE CONCAT('%', #{productName}, '%')")
    List<Product> selectByName(String productName);
    
    /**
     * 批量查询商品（通过ID列表）
     */
    @Select({"<script>",
            "SELECT p.*, c.category_name, s.supplier_name FROM products p LEFT JOIN categories c ON p.category_id = c.category_id LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id WHERE p.product_id IN (",
            "<foreach collection='ids' item='id' separator=','>",
            "#{id}",
            "</foreach>",
            ")",
            "</script>"})
    List<Product> selectByIds(@Param("ids") List<Integer> ids);
}