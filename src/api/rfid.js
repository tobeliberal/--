import request from './request'

// 获取入库记录列表
export const getInboundRecords = (params) => {
  return request({
    url: '/rfid/inbound/records',
    method: 'get',
    params
  })
}

// 获取入库记录详情
export const getInboundRecordById = (id) => {
  return request({
    url: `/rfid/inbound/records/${id}`,
    method: 'get'
  })
}

// 创建入库记录
export const createInboundRecord = (data) => {
  return request({
    url: '/rfid/inbound/records',
    method: 'post',
    data
  })
}

// 更新入库记录状态
export const updateInboundStatus = (id, status) => {
  return request({
    url: `/rfid/inbound/records/${id}/status`,
    method: 'patch',
    data: {
      status
    }
  })
}

// RFID扫描
export const scanRFID = (rfidCode) => {
  return request({
    url: '/rfid/scan',
    method: 'post',
    data: {
      rfidCode
    }
  })
}

// 批量扫描RFID
export const batchScanRFID = (rfidCodes) => {
  return request({
    url: '/rfid/scan/batch',
    method: 'post',
    data: {
      rfidCodes
    }
  })
}

// 获取RFID标签状态
export const getRFIDStatus = (rfidCode) => {
  return request({
    url: `/rfid/tags/${rfidCode}/status`,
    method: 'get'
  })
}

// 绑定RFID标签到商品
export const bindRFIDToProduct = (data) => {
  return request({
    url: '/rfid/tags/bind',
    method: 'post',
    data
  })
}

// 解绑RFID标签
export const unbindRFID = (rfidCode) => {
  return request({
    url: `/rfid/tags/${rfidCode}/unbind`,
    method: 'post'
  })
}

// 获取未绑定的RFID标签
export const getUnboundTags = (params) => {
  return request({
    url: '/rfid/tags/unbound',
    method: 'get',
    params
  })
}

// 导入RFID标签
export const importRFIDTags = (formData) => {
  return request({
    url: '/rfid/tags/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 导出入库记录
export const exportInboundRecords = (params) => {
  return request({
    url: '/rfid/inbound/records/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 获取入库统计
export const getInboundStats = (params) => {
  return request({
    url: '/rfid/inbound/stats',
    method: 'get',
    params
  })
}