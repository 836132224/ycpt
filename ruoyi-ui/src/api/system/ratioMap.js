import request from '@/utils/request'

// 查询分销毛保比例映射列表
export function listRatioMap(query) {
  return request({
    url: '/system/ratioMap/list',
    method: 'get',
    params: query
  })
}

// 查询分销毛保比例映射详细
export function getRatioMap(id) {
  return request({
    url: '/system/ratioMap/' + id,
    method: 'get'
  })
}

// 新增分销毛保比例映射
export function addRatioMap(data) {
  return request({
    url: '/system/ratioMap',
    method: 'post',
    data: data
  })
}

// 修改分销毛保比例映射
export function updateRatioMap(data) {
  return request({
    url: '/system/ratioMap',
    method: 'put',
    data: data
  })
}

// 删除分销毛保比例映射
export function delRatioMap(id) {
  return request({
    url: '/system/ratioMap/' + id,
    method: 'delete'
  })
}
