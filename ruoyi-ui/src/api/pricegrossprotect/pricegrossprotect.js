import request from '@/utils/request'

// 查询毛保比例映射列表
export function listMapping(query) {
  return request({
    url: '/system/mapping/list',
    method: 'get',
    params: query
  })
}

// 查询毛保比例映射详细
export function getMapping(customerCode) {
  return request({
    url: '/system/mapping/' + customerCode,
    method: 'get'
  })
}

// 新增毛保比例映射
export function addMapping(data) {
  return request({
    url: '/system/mapping',
    method: 'post',
    data: data
  })
}

// 修改毛保比例映射
export function updateMapping(data) {
  return request({
    url: '/system/mapping',
    method: 'put',
    data: data
  })
}

// 删除毛保比例映射
export function delMapping(customerCode) {
  return request({
    url: '/system/mapping/' + customerCode,
    method: 'delete'
  })
}

// 导出毛保比例映射
export function exportMapping(query) {
  return request({
    url: '/system/mapping/export',
    method: 'get',
    params: query
  })
}

// 下载导入模板
export function importTemplate() {
  return request({
    url: '/system/mapping/importTemplate',
    method: 'get',
    responseType: 'blob'
  })
}

// 导入数据
export function importData(data) {
  return request({
    url: '/system/mapping/importData',
    method: 'post',
    data: data
  })
}