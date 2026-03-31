// 统一导出所有API模块
import * as authAPI from './auth'
import * as inventoryAPI from './inventory'
import * as checkoutAPI from './checkout'
import * as rfidAPI from './rfid'

// 导出所有API
export {
  authAPI,
  inventoryAPI,
  checkoutAPI,
  rfidAPI
}

// 导出请求实例，以便在特殊情况下直接使用
export { default as request } from './request'