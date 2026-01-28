import request from '@/utils/request'
// /system/pricemechanismfillingmain/getUserDetail
export function getUserDetail() {
  return request({
    url: '/system/pricemechanismfillingmain/getUserDetail',
    method: 'get'
  })
}

// /cost/flow/getUserApprovalInfo
export function getUserApprovalInfo() {
  return request({
    url: '/cost/flow/getUserApprovalInfo',
    method: 'get'
  })
}

//approval/main/getIndexDetail
export function getIndexDetail() {
  return request({
    url: '/approval/main/getIndexDetail',
    method: 'get'
  })
}

// /approval/main/todoList
export function getCostTodoList() {
  return request({
    url: '/approval/main/todoList',
    method: 'get'
  })
}