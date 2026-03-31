import request from './request'

// 获取商品列表
export const getProducts = (params) => {
  return request({
    url: '/inventory/products',
    method: 'get',
    params
  })
}

// 获取商品详情
export const getProductById = (id) => {
  return request({
    url: `/inventory/products/${id}`,
    method: 'get'
  })
}

// 新增商品
export const addProduct = (data) => {
  return request({
    url: '/inventory/products',
    method: 'post',
    data
  })
}

// 更新商品
export const updateProduct = (id, data) => {
  return request({
    url: `/inventory/products/${id}`,
    method: 'put',
    data
  })
}

// 删除商品
export const deleteProduct = (id) => {
  return request({
    url: `/inventory/products/${id}`,
    method: 'delete'
  })
}

// 批量删除商品
export const batchDeleteProducts = (ids) => {
  return request({
    url: '/inventory/products/batch',
    method: 'delete',
    data: {
      ids
    }
  })
}

// 更新库存
export const updateStock = (id, data) => {
  return request({
    url: `/inventory/products/${id}/stock`,
    method: 'patch',
    data
  })
}

// 获取库存变动记录
export const getStockLogs = (params) => {
  return request({
    url: '/inventory/stock-logs',
    method: 'get',
    params
  })
}

// 获取库存预警商品
export const getLowStockProducts = (params) => {
  return request({
    url: '/inventory/low-stock',
    method: 'get',
    params
  })
}

// 导入商品数据
export const importProducts = (formData) => {
  return request({
    url: '/inventory/products/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 导出商品数据
export const exportProducts = (params) => {
  return request({
    url: '/inventory/products/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}