package com.supermarket.service;

import com.supermarket.model.Supplier;
import java.util.List;

/**
 * 供应商业务逻辑层接口
 */
public interface SupplierService {
    
    /**
     * 新增供应商
     * @param supplier 供应商信息
     * @return 是否成功
     */
    boolean addSupplier(Supplier supplier);
    
    /**
     * 更新供应商
     * @param supplier 供应商信息
     * @return 是否成功
     */
    boolean updateSupplier(Supplier supplier);
    
    /**
     * 根据ID删除供应商
     * @param supplierId 供应商ID
     * @return 是否成功
     */
    boolean deleteSupplier(Integer supplierId);
    
    /**
     * 根据ID查询供应商
     * @param supplierId 供应商ID
     * @return 供应商信息
     */
    Supplier getSupplierById(Integer supplierId);
    
    /**
     * 根据名称查询供应商
     * @param supplierName 供应商名称
     * @return 供应商信息
     */
    Supplier getSupplierByName(String supplierName);
    
    /**
     * 根据手机号查询供应商
     * @param phone 手机号
     * @return 供应商信息
     */
    Supplier getSupplierByPhone(String phone);
    
    /**
     * 查询所有供应商
     * @return 供应商列表
     */
    List<Supplier> getAllSuppliers();
    
    /**
     * 分页查询供应商
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 供应商列表
     */
    List<Supplier> getSuppliersByPage(Integer offset, Integer limit);
    
    /**
     * 搜索供应商
     * @param keyword 关键字（名称、联系人、电话）
     * @return 供应商列表
     */
    List<Supplier> searchSuppliers(String keyword);
    
    /**
     * 获取供应商总数
     * @return 供应商总数
     */
    int getSupplierCount();
    
    /**
     * 检查供应商名称是否存在
     * @param supplierName 供应商名称
     * @param supplierId 供应商ID（排除自身）
     * @return 是否存在
     */
    boolean existsSupplierName(String supplierName, Integer supplierId);
    
    /**
     * 检查供应商电话是否存在
     * @param phone 电话
     * @param supplierId 供应商ID（排除自身）
     * @return 是否存在
     */
    boolean existsSupplierPhone(String phone, Integer supplierId);
    
    /**
     * 检查供应商是否有关联的商品
     * @param supplierId 供应商ID
     * @return 是否有关联商品
     */
    boolean hasProducts(Integer supplierId);
    
    /**
     * 检查供应商是否有关联的入库记录
     * @param supplierId 供应商ID
     * @return 是否有关联入库记录
     */
    boolean hasPurchaseOrders(Integer supplierId);
}