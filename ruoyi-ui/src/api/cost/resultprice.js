import request from '@/utils/request'

// 查询测算结果列表
export function listResultprice(query) {
  return request({
    url: '/cost/resultprice/list',
    method: 'get',
    params: query
  })
}

// 查询测算结果详细
export function getResultprice(id) {
  return request({
    url: '/cost/resultprice/' + id,
    method: 'get'
  })
}

// 新增测算结果
export function addResultprice(data) {
  return request({
    url: '/cost/resultprice',
    method: 'post',
    data: data
  })
}

// 修改测算结果
export function updateResultprice(data) {
  return request({
    url: '/cost/resultprice',
    method: 'put',
    data: data
  })
}

// 删除测算结果
export function delResultprice(id) {
  return request({
    url: '/cost/resultprice/' + id,
    method: 'delete'
  })
}
