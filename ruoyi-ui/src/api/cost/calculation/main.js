import request from '@/utils/request'

// 查询成本测算审批主列表
export function listMain(query) {
  return request({
    url: '/approval/main/list',
    method: 'get',
    params: query
  })
}

// 查询成本测算审批主详细
export function getMain(id) {
  return request({
    url: '/approval/main/' + id,
    method: 'get'
  })
}

// 新增成本测算审批主
export function addMain(data) {
  return request({
    url: '/approval/main',
    method: 'post',
    data: data
  })
}

// 修改成本测算审批主
export function updateMain(data) {
  return request({
    url: '/approval/main',
    method: 'put',
    data: data
  })
}

// 删除成本测算审批主
export function delMain(id) {
  return request({
    url: '/approval/main/' + id,
    method: 'delete'
  })
}

// 批量修改成本测算审批主
export function updateMainBatch(data) {
  return request({
    url: '/approval/main/editBatch',
    method: 'put',
    data: data
  })
}

// /approval/main/details/{id}
// 成本测算审批详情列表
export function listDetails(params) {
  return request({
    url: '/approval/main/details/' + params.approvalId,
    method: 'get'
  })
}

// /approval/details/{ids}
// 成本测算审批详情列表
export function delDetailsBatch(ids) {
  return request({
    url: '/approval/details/' + ids,
    method: 'delete'
  })
}

// /approval/main/newList
export function mainnewList(data) {
  return request({
    url: '/approval/main/newList',
    method: 'get',
    params: data
  })
}