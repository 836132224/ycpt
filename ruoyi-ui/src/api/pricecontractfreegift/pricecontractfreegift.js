import request from '@/utils/request'

// 查询赠品价值清单列表
export function listGift(query) {
  return request({
    url: '/system/gift/list',
    method: 'get',
    params: query
  })
}

// 查询赠品价值清单详细
export function getGift(customerCode) {
  return request({
    url: '/system/gift/' + customerCode,
    method: 'get'
  })
}

// 新增赠品价值清单
export function addGift(data) {
  return request({
    url: '/system/gift',
    method: 'post',
    data: data
  })
}

// 修改赠品价值清单
export function updateGift(data) {
  return request({
    url: '/system/gift',
    method: 'put',
    data: data
  })
}

// 删除赠品价值清单
export function delGift(customerCode) {
  return request({
    url: '/system/gift/' + customerCode,
    method: 'delete'
  })
}

// 下载赠品价值清单模板
export function importTemplate() {
  return request({
    url: '/system/gift/importTemplate',
    method: 'get'
  })
}

// 导入赠品价值清单数据
export function importData(data) {
  return request({
    url: '/system/gift/importData',
    method: 'post',
    data: data
  })
}
