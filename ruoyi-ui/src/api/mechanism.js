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