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