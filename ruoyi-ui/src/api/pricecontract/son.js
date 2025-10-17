import request from '@/utils/request'

// 查询合同价格申请子列表
export function listSon(query) {
  return request({
    url: '/pricecontract/son/list',
    method: 'get',
    params: query
  })
}

// 查询合同价格申请子详细
export function getSon(id) {
  return request({
    url: '/pricecontract/son/' + id,
    method: 'get'
  })
}

// 新增合同价格申请子
export function addSon(data) {
  return request({
    url: '/pricecontract/son',
    method: 'post',
    data: data
  })
}

// 修改合同价格申请子
export function updateSon(data) {
  return request({
    url: '/pricecontract/son',
    method: 'put',
    data: data
  })
}

// 删除合同价格申请子
export function delSon(id) {
  return request({
    url: '/pricecontract/son/' + id,
    method: 'delete'
  })
}
