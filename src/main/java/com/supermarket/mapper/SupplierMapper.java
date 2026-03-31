package com.supermarket.mapper;

import com.supermarket.model.Supplier;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface SupplierMapper {
    
    /**
     * 新增供应商
     */
    @Insert("INSERT INTO suppliers(supplier_name, contact_person, phone, address, email, status) VALUES(#{supplierName}, #{contactPerson}, #{phone}, #{address}, #{email}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "supplierId")
    int insert(Supplier supplier);
    
    /**
     * 根据ID更新供应商
     */
    @Update("UPDATE suppliers SET supplier_name = #{supplierName}, contact_person = #{contactPerson}, phone = #{phone}, address = #{address}, email = #{email}, status = #{status} WHERE supplier_id = #{supplierId}")
    int updateById(Supplier supplier);
    
    /**
     * 根据ID删除供应商
     */
    @Delete("DELETE FROM suppliers WHERE supplier_id = #{supplierId}")
    int deleteById(Integer supplierId);
    
    /**
     * 根据ID查询供应商
     */
    @Select("SELECT * FROM suppliers WHERE supplier_id = #{supplierId}")
    Supplier selectById(Integer supplierId);
    
    /**
     * 查询所有供应商
     */
    @Select("SELECT * FROM suppliers")
    List<Supplier> selectAll();
    
    /**
     * 查询所有启用的供应商
     */
    @Select("SELECT * FROM suppliers WHERE status = 1")
    List<Supplier> selectEnabled();
    
    /**
     * 根据供应商名称模糊查询
     */
    @Select("SELECT * FROM suppliers WHERE supplier_name LIKE CONCAT('%', #{supplierName}, '%')")
    List<Supplier> selectByName(String supplierName);
    
    /**
     * 根据联系人查询
     */
    @Select("SELECT * FROM suppliers WHERE contact_person LIKE CONCAT('%', #{contactPerson}, '%')")
    List<Supplier> selectByContactPerson(String contactPerson);
    
    /**
     * 根据电话查询
     */
    @Select("SELECT * FROM suppliers WHERE phone = #{phone}")
    Supplier selectByPhone(String phone);
}