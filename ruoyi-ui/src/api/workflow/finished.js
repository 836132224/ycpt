import request from '@/utils/request'

// 撤回任务
export function revokeProcess(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/revokeProcess',
    method: 'post',
    data: data
  })
}