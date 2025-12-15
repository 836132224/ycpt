import request from '@/utils/request'

// 完成任务
export function complete(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/complete',
    method: 'post',
    data: data
  })
}

// 委派任务
export function delegate(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/delegate',
    method: 'post',
    data: data
  })
}

// 转办任务
export function transfer(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/transfer',
    method: 'post',
    data: data
  })
}

// 退回任务
export function returnTask(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/return',
    method: 'post',
    data: data
  })
}

// 拒绝任务
export function rejectTask(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/reject',
    method: 'post',
    data: data
  })
}

// 签收任务
export function claimTask(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/claim',
    method: 'post',
    data: data
  })
}

// 可退回任务列表
export function returnList(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/returnList',
    method: 'post',
    data: data
  })
}