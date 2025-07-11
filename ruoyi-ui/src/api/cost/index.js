import request from '@/utils/request'

// /cost/flow put 
export function updateCostFlow(data) {
  return request({
    url: '/cost/flow',
    method: 'put',
    data: data
  })
}