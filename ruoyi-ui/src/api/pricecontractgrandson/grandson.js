import request from '@/utils/request'

// 查询合同价格申请商品明细列表
export function listGrandson(query) {
  return request({
    url: '/pricecontractgrandson/grandson/list',
    method: 'get',
    params: query
  })
}

// 查询合同价格申请商品明细详细
export function getGrandson(id) {
  return request({
    url: '/pricecontractgrandson/grandson/' + id,
    method: 'get'
  })
}

// 新增合同价格申请商品明细
export function addGrandson(data) {
  return request({
    url: '/pricecontractgrandson/grandson',
    method: 'post',
    data: data
  })
}

// 修改合同价格申请商品明细
export function updateGrandson(data) {
  return request({
    url: '/pricecontractgrandson/grandson',
    method: 'put',
    data: data
  })
}

// 删除合同价格申请商品明细
export function delGrandson(id) {
  return request({
    url: '/pricecontractgrandson/grandson/' + id,
    method: 'delete'
  })
}
