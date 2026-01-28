import request from '@/utils/request'

// 查询流程分类列表
export function listCategory(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/category/list',
    method: 'get',
    params: query
  })
}

// 查询流程分类列表
export function listAllCategory(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/category/listAll',
    method: 'get',
    params: query
  })
}

// 查询流程分类详细
export function getCategory(categoryId) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/category/' + categoryId,
    method: 'get'
  })
}

// 新增流程分类
export function addCategory(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/category',
    method: 'post',
    data: data
  })
}

// 修改流程分类
export function updateCategory(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/category',
    method: 'put',
    data: data
  })
}

// 删除流程分类
export function delCategory(categoryId) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/category/' + categoryId,
    method: 'delete'
  })
}