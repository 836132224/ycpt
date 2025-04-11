import request from '@/utils/request'
// /system/pricemechanismfillingmain/getUserDetail
export function getUserDetail() {
  return request({
    url: '/system/pricemechanismfillingmain/getUserDetail',
    method: 'get'
  })
}