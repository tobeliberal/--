import request from './request'

// 商品扫码查询
export const scanProduct = (code) => {
  return request({
    url: '/checkout/scan',
    method: 'post',
    data: {
      code
    }
  })
}

// 创建订单
export const createOrder = (data) => {
  return request({
    url: '/checkout/orders',
    method: 'post',
    data
  })
}

// 快速结账
export const quickCheckout = (rfidCodes) => {
  return request({
    url: '/checkout/quick',
    method: 'post',
    data: {
      rfidCodes
    }
  })
}

// 获取优惠券列表
export const getCoupons = (params) => {
  return request({
    url: '/checkout/coupons',
    method: 'get',
    params
  })
}

// 验证优惠券
export const validateCoupon = (couponId, totalAmount) => {
  return request({
    url: '/checkout/coupons/validate',
    method: 'post',
    data: {
      couponId,
      totalAmount
    }
  })
}

// 获取交易历史
export const getOrderHistory = (params) => {
  return request({
    url: '/checkout/orders/history',
    method: 'get',
    params
  })
}

// 获取订单详情
export const getOrderDetail = (orderId) => {
  return request({
    url: `/checkout/orders/${orderId}`,
    method: 'get'
  })
}

// 取消订单
export const cancelOrder = (orderId) => {
  return request({
    url: `/checkout/orders/${orderId}/cancel`,
    method: 'post'
  })
}

// 退款
export const refundOrder = (orderId, data) => {
  return request({
    url: `/checkout/orders/${orderId}/refund`,
    method: 'post',
    data
  })
}

// 获取今日统计
export const getTodayStats = () => {
  return request({
    url: '/checkout/stats/today',
    method: 'get'
  })
}

// 商品搜索
export const searchProducts = (keyword) => {
  return request({
    url: '/checkout/products/search',
    method: 'get',
    params: {
      keyword
    }
  })
}