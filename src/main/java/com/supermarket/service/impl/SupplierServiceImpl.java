package com.supermarket.service.impl;

import com.supermarket.mapper.SupplierMapper;
import com.supermarket.mapper.ProductMapper;
import com.supermarket.mapper.PurchaseOrderMapper;
import com.supermarket.model.Supplier;
import com.supermarket.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

/**
 * 供应商业务逻辑层实现
 */
@Service
public class SupplierServiceImpl implements SupplierService {
    
    @Autowired
    private SupplierMapper supplierMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;
    
    @Override
    @Transactional
    public boolean addSupplier(Supplier supplier) {
        // 检查供应商名称是否已存在
        if (existsSupplierName(supplier.getSupplierName(), null)) {
            return false;
        }
        
        // 检查供应商电话是否已存在
        if (supplier.getPhone() != null && !supplier.getPhone().isEmpty() && 
                existsSupplierPhone(supplier.getPhone(), null)) {
            return false;
        }
        
        // 设置创建时间
        Date now = new Date();
        supplier.setCreateTime(now);
        supplier.setUpdateTime(now);
        
        return supplierMapper.insert(supplier) > 0;
    }
    
    @Override
    @Transactional
    public boolean updateSupplier(Supplier supplier) {
        // 检查是否存在
        Supplier existingSupplier = supplierMapper.selectById(supplier.getSupplierId());
        if (existingSupplier == null) {
            return false;
        }
        
        // 检查供应商名称是否已存在（排除自身）
        if (existsSupplierName(supplier.getSupplierName(), supplier.getSupplierId())) {
            return false;
        }
        
        // 检查供应商电话是否已存在（排除自身）
        if (supplier.getPhone() != null && !supplier.getPhone().isEmpty() && 
                existsSupplierPhone(supplier.getPhone(), supplier.getSupplierId())) {
            return false;
        }
        
        // 设置更新时间
        supplier.setUpdateTime(new Date());
        
        return supplierMapper.updateById(supplier) > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteSupplier(Integer supplierId) {
        // 检查是否存在
        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier == null) {
            return false;
        }
        
        // 检查是否有关联商品
        if (hasProducts(supplierId)) {
            return false;
        }
        
        // 检查是否有关联入库记录
        if (hasPurchaseOrders(supplierId)) {
            return false;
        }
        
        return supplierMapper.deleteById(supplierId) > 0;
    }
    
    @Override
    public Supplier getSupplierById(Integer supplierId) {
        return supplierMapper.selectById(supplierId);
    }
    
    @Override
    public Supplier getSupplierByName(String supplierName) {
        return supplierMapper.selectByName(supplierName);
    }
    
    @Override
    public Supplier getSupplierByPhone(String phone) {
        return supplierMapper.selectByPhone(phone);
    }
    
    @Override
    public List<Supplier> getAllSuppliers() {
        return supplierMapper.selectAll();
    }
    
    @Override
    public List<Supplier> getSuppliersByPage(Integer offset, Integer limit) {
        return supplierMapper.selectByPage(offset, limit);
    }
    
    @Override
    public List<Supplier> searchSuppliers(String keyword) {
        return supplierMapper.search(keyword);
    }
    
    @Override
    public int getSupplierCount() {
        return supplierMapper.count();
    }
    
    @Override
    public boolean existsSupplierName(String supplierName, Integer supplierId) {
        return supplierMapper.countByName(supplierName, supplierId) > 0;
    }
    
    @Override
    public boolean existsSupplierPhone(String phone, Integer supplierId) {
        return supplierMapper.countByPhone(phone, supplierId) > 0;
    }
    
    @Override
    public boolean hasProducts(Integer supplierId) {
        return productMapper.countBySupplierId(supplierId) > 0;
    }
    
    @Override
    public boolean hasPurchaseOrders(Integer supplierId) {
        // 这里可以调用PurchaseOrderMapper的方法来检查
        // 暂时返回false，实际项目中应该实现这个逻辑
        return false;
    }
}