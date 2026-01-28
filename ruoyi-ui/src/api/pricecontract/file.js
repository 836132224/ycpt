import request from '@/utils/request'

// 查询合同价格申请附件列表
export function listFile(query) {
  return request({
    url: '/pricecontract/file/list',
    method: 'get',
    params: query
  })
}

// 查询合同价格申请附件详细
export function getFile(id) {
  return request({
    url: '/pricecontract/file/' + id,
    method: 'get'
  })
}

// 新增合同价格申请附件
export function addFile(data) {
  return request({
    url: '/pricecontract/file',
    method: 'post',
    data: data
  })
}

// 修改合同价格申请附件
export function updateFile(data) {
  return request({
    url: '/pricecontract/file',
    method: 'put',
    data: data
  })
}

// 删除合同价格申请附件
export function delFile(id) {
  return request({
    url: '/pricecontract/file/' + id,
    method: 'delete'
  })
}
