import request from '@/utils/request'
// /system/archive/nameList
export function getNameList(data) {
  return request({
    url: '/system/archive/nameList',
    method: 'get',
    params: data
  })
}

// /bipcustomer/getCustomerList
export function getCustomerList(data) {
  return request({
    url: '/bipcustomer/getCustomerList',
    method: 'get',
    params: data
  })
}
// /pricecontract/main/detail
export function getDetail(data) {
  return request({
    url: '/pricecontract/main/detail',
    method: 'post',
    data: data
  })
}

// /pricecontract/main/calculate
export function calculate(data) {
  return request({
    url: '/pricecontract/main/calculate',
    method: 'post',
    data: data
  })
}

// /pricecontract/main/updateDetail
export function updateDetail(data) {
  return request({
    url: '/pricecontract/main/updateDetail',
    method: 'put',
    data: data
  })
}

// /system/log/detailApprovalTask
export function detailApprovalTask(data) {
  return request({
    url: '/system/log/detailApprovalTask',
    method: 'post',
    data: data
  })
}

// /system/log/rejectApprovalTask
export function rejectApprovalTask(data) {
  return request({
    url: '/system/log/rejectApprovalTask',
    method: 'post',
    data: data
  })
}

// /pricecontract/main/sonList
export function sonList(data) {
  return request({
    url: '/pricecontract/main/sonList',
    method: 'get',
    params: data
  })
}

// /pricecontract/son/importData
export function importData(data) {
  return request({
    url: '/pricecontract/son/importData',
    method: 'post',
    data: data
  })
}
// /pricecontract/main/cancelApproval
export function cancelApproval(data) {
  return request({
    url: '/pricecontract/main/cancelApproval',
    method: 'post',
    data: data
  })
}

// /cost/details/getProgress
export function getProgress(data) {
  return request({
    url: '/cost/details/getProgress',
    method: 'get',
    params: data
  })
}


// /pricecontract/main/delete
export function deleteContract(data) {
  return request({
    url: '/pricecontract/main/delete',
    method: 'PUT',
    data: data
  })
}