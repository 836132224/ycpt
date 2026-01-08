import request from '@/utils/request'


// /workflow/process/form/complete  审批通过
export function completeForm(data) {
  return request({
    url: '/workflow/process/form/complete',
    method: 'post',
    data
  })
}

// /workflow/process/form/reject     审批拒绝
export function rejectForm(data) {
  return request({
    url: '/workflow/process/form/reject',
    method: 'post',
    data
  })
}
// /workflow/process/form/revokeProcess   审批撤回
export function revokeProcess(data) {
  return request({
    url: '/workflow/process/form/revokeProcess',
    method: 'post',
    data
  })
}
// /workflow/process/form/delegate   审批委派
export function delegateForm(data) {
  return request({
    url: '/workflow/process/form/delegate',
    method: 'post',
    data
  })
}
// /workflow/process/form/transfer   审批转办
export function transferForm(data) {
  return request({
    url: '/workflow/process/form/transfer',
    method: 'post',
    data
  })
}
// /workflow/process/form/return  退回任务
export function returnForm(data) {
  return request({
    url: '/workflow/process/form/return',
    method: 'post',
    data
  })
}

// /workflow/process/form/returnList
// 退回任务列表
export function returnList(data) {
  return request({
    url: '/workflow/process/form/returnList',
    method: 'post',
    data
  })
}

// /workflow/process/form/detail
// 审批详情
export function getdetail(data) {
  return request({
    url: '/workflow/process/form/detail',
    method: 'get',
    params: data
  })
}

// /approval/main/updateStatus  更新审批状态
export function updateStatus(data) {
  return request({
    url: '/approval/main/updateStatus',
    method: 'put',
    data
  })
}