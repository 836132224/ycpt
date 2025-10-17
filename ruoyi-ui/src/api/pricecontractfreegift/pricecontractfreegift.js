import request from '@/utils/request'

// 查询赠品价值清单列表
export function listGift(query) {
  return request({
    url: '/system/gift/list',
    method: 'get',
    params: query
  })
}

// 查询赠品价值清单详细
export function getGift(id) {
  return request({
    url: '/system/gift/' + id,
    method: 'get'
  })
}

// 新增赠品价值清单
export function addGift(data) {
  return request({
    url: '/system/gift',
    method: 'post',
    data: data
  })
}

// 修改赠品价值清单
export function updateGift(data) {
  return request({
    url: '/system/gift',
    method: 'put',
    data: data
  })
}

// 删除赠品价值清单
export function delGift(id) {
  return request({
    url: '/system/gift/batch' + id,
    method: 'delete'
  })
}

// 导出赠品价值清单
export function exportGift(query) {
  return request({
    url: '/system/gift/export',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}

// 下载赠品价值清单模板
export function importTemplate() {
  return request({
    url: '/system/gift/importTemplate',
    method: 'get',
    responseType: 'blob'
  })
}

// 导入赠品价值清单数据 - 这个函数现在不需要了，因为使用自动上传
// export function importData(data) {
//   return request({
//     url: '/system/gift/importData',
//     method: 'post',
//     data: data,
//     headers: {
//       'Content-Type': 'multipart/form-data'
//     }
//   })
// }