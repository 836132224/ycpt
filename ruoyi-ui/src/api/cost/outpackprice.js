import request from '@/utils/request'

// 查询外包材报价列表
export function listOutpackprice(query) {
  return request({
    url: '/cost/outpackprice/list',
    method: 'get',
    params: query
  })
}

// 查询外包材报价详细
export function getOutpackprice(id) {
  return request({
    url: '/cost/outpackprice/' + id,
    method: 'get'
  })
}

// 新增外包材报价
export function addOutpackprice(data) {
  return request({
    url: '/cost/outpackprice',
    method: 'post',
    data: data
  })
}

// 修改外包材报价
export function updateOutpackprice(data) {
  return request({
    url: '/cost/outpackprice',
    method: 'put',
    data: data
  })
}

// 删除外包材报价
export function delOutpackprice(id) {
  return request({
    url: '/cost/outpackprice/' + id,
    method: 'delete'
  })
}
