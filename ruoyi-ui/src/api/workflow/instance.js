import request from '@/utils/request'

// 查询流程实例详情信息
export function getDetailInstance(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/instance/detail',
    method: 'get',
    params: query
  })
}