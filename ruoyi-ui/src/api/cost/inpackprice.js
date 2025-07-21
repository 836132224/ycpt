import request from '@/utils/request'

// 查询内包材报价列表
export function listInpackprice(query) {
  return request({
    url: '/cost/inpackprice/list',
    method: 'get',
    params: query
  })
}

// 查询内包材报价详细
export function getInpackprice(id) {
  return request({
    url: '/cost/inpackprice/' + id,
    method: 'get'
  })
}

// 新增内包材报价
export function addInpackprice(data) {
  return request({
    url: '/cost/inpackprice',
    method: 'post',
    data: data
  })
}

// 修改内包材报价
export function updateInpackprice(data) {
  return request({
    url: '/cost/inpackprice',
    method: 'put',
    data: data
  })
}

// 删除内包材报价
export function delInpackprice(id) {
  return request({
    url: '/cost/inpackprice/' + id,
    method: 'delete'
  })
}


// /cost/inpackprice/batch
// 内包材报价批量删除
export function POSTBatchInpackprice(data) {
  return request({
    url: '/cost/inpackprice/batch',
    method: 'POST',
    data: data
  })
}

// /cost/inpackprice/listNoPage
// 内包材报价列表（不包含分页）
export function listNoPageInpackprice(data) {
  return request({
    url: '/cost/inpackprice/listNoPage',
    method: 'get',
    params: data
  })
}


//模版下载
// /cost/inpackprice/importTemplate

//数据导入
// /cost/inpackprice/importData



export function getMaxdef1(data) {
  return request({
    url: '/cost/inpackprice/getMaxdef1',
    method: 'get',
    params: data
  })
}