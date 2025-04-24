import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listMain(query) {
  return request({
    url: '/system/main/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getMain(id) {
  return request({
    url: '/system/main/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addMain(data) {
  return request({
    url: '/system/main',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateMain(data) {
  return request({
    url: '/system/main',
    method: 'put',
    data: data
  })
}

// 删除【请填写功能名称】
export function delMain(id) {
  return request({
    url: '/system/main/' + id,
    method: 'delete'
  })
}
