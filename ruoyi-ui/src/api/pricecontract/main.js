import request from '@/utils/request'

// 查询合同价格申请主表列表
export function listMain(query) {
  return request({
    url: '/pricecontract/main/list',
    method: 'get',
    params: query
  })
}

// 查询合同价格申请主表详细
export function getMain(id) {
  return request({
    url: '/pricecontract/main/' + id,
    method: 'get'
  })
}

// 新增合同价格申请主表
export function addMain(data) {
  return request({
    url: '/pricecontract/main',
    method: 'post',
    data: data
  })
}

// 修改合同价格申请主表
export function updateMain(data) {
  return request({
    url: '/pricecontract/main',
    method: 'put',
    data: data
  })
}

// 删除合同价格申请主表
export function delMain(id) {
  return request({
    url: '/pricecontract/main/' + id,
    method: 'delete'
  })
}
