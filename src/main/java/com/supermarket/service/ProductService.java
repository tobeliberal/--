package com.supermarket.service;

import com.supermarket.model.Product;
import java.util.List;

/**
 * 商品业务逻辑层接口
 */
public interface ProductService {
    
    /**
     * 新增商品
     * @param product 商品信息
     * @return 是否成功
     */
    boolean addProduct(Product product);
    
    /**
     * 更新商品
     * @param product 商品信息
     * @return 是否成功
     */
    boolean updateProduct(Product product);
    
    /**
     * 根据ID删除商品
     * @param productId 商品ID
     * @return 是否成功
     */
    boolean deleteProduct(Integer productId);
    
    /**
     * 根据ID查询商品
     * @param productId 商品ID
     * @return 商品信息
     */
    Product getProductById(Integer productId);
    
    /**
     * 根据RFID标签查询商品
     * @param rfidTag RFID标签
     * @return 商品信息
     */
    Product getProductByRfidTag(String rfidTag);
    
    /**
     * 根据条形码查询商品
     * @param barcode 条形码
     * @return 商品信息
     */
    Product getProductByBarcode(String barcode);
    
    /**
     * 根据名称查询商品
     * @param productName 商品名称
     * @return 商品信息
     */
    Product getProductByName(String productName);
    
    /**
     * 查询所有商品
     * @return 商品列表
     */
    List<Product> getAllProducts();
    
    /**
     * 根据类别查询商品
     * @param categoryId 类别ID
     * @return 商品列表
     */
    List<Product> getProductsByCategoryId(Integer categoryId);
    
    /**
     * 根据供应商查询商品
     * @param supplierId 供应商ID
     * @return 商品列表
     */
    List<Product> getProductsBySupplierId(Integer supplierId);
    
    /**
     * 分页查询商品
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 商品列表
     */
    List<Product> getProductsByPage(Integer offset, Integer limit);
    
    /**
     * 搜索商品
     * @param keyword 关键字（名称、规格、描述）
     * @return 商品列表
     */
    List<Product> searchProducts(String keyword);
    
    /**
     * 高级搜索商品
     * @param categoryId 类别ID
     * @param supplierId 供应商ID
     * @param keyword 关键字
     * @return 商品列表
     */
    List<Product> advancedSearch(Integer categoryId, Integer supplierId, String keyword);
    
    /**
     * 获取商品总数
     * @return 商品总数
     */
    int getProductCount();
    
    /**
     * 根据类别获取商品总数
     * @param categoryId 类别ID
     * @return 商品总数
     */
    int getProductCountByCategoryId(Integer categoryId);
    
    /**
     * 根据供应商获取商品总数
     * @param supplierId 供应商ID
     * @return 商品总数
     */
    int getProductCountBySupplierId(Integer supplierId);
    
    /**
     * 检查RFID标签是否存在
     * @param rfidTag RFID标签
     * @param productId 商品ID（排除自身）
     * @return 是否存在
     */
    boolean existsRfidTag(String rfidTag, Integer productId);
    
    /**
     * 检查条形码是否存在
     * @param barcode 条形码
     * @param productId 商品ID（排除自身）
     * @return 是否存在
     */
    boolean existsBarcode(String barcode, Integer productId);
    
    /**
     * 检查商品名称是否存在
     * @param productName 商品名称
     * @param productId 商品ID（排除自身）
     * @return 是否存在
     */
    boolean existsProductName(String productName, Integer productId);
    
    /**
     * 启用商品
     * @param productId 商品ID
     * @return 是否成功
     */
    boolean enableProduct(Integer productId);
    
    /**
     * 禁用商品
     * @param productId 商品ID
     * @return 是否成功
     */
    boolean disableProduct(Integer productId);
}