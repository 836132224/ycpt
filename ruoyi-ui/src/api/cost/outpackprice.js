import request from '@/utils/request'

// 查询外包材报价列表
export function listOutpackprice(query) {
  return request({
    url: '/cost/outpackprice/list',
    method: 'get',
    params: query
  })
}

// 查询外包材报价详细
export function getOutpackprice(id) {
  return request({
    url: '/cost/outpackprice/' + id,
    method: 'get'
  })
}

// 新增外包材报价
export function addOutpackprice(data) {
  return request({
    url: '/cost/outpackprice',
    method: 'post',
    data: data
  })
}

// 修改外包材报价
export function updateOutpackprice(data) {
  return request({
    url: '/cost/outpackprice',
    method: 'put',
    data: data
  })
}

// 删除外包材报价
export function delOutpackprice(id) {
  return request({
    url: '/cost/outpackprice/' + id,
    method: 'delete'
  })
}


// /cost/inpackprice/batch
// 外包材报价批量新增
export function POSTBatchOutpackprice(data) {
  return request({
    url: '/cost/outpackprice/batch',
    method: 'POST',
    data: data
  })
}

// /cost/inpackprice/listNoPage
// 外包材报价列表（不包含分页）
export function listNoPageOutpackprice(data) {
  return request({
    url: '/cost/outpackprice/listNoPage',
    method: 'get',
    params: data
  })
}

//模版下载
// /cost/outpackprice/importTemplate
// 外包材报价模版下载

//数据导入
// /cost/outpackprice/importData



export function getOutMaxdef1(data) {
  return request({
    url: '/cost/outpackprice/getMaxdef1',
    method: 'get',
    params: data
  })
}