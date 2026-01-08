import request from '@/utils/request'
// /cost/info/nopage
export function getHistoricalCostNoPage(query) {
  return request({
    url: '/cost/info/nopage',
    method: 'get',
    params: query
  })
}


// /cost/info  put  修改
export function updateHistoricalCost(data) {
  return request({
    url: '/cost/info',
    method: 'put',
    data: data
  })
}

// /cost/info post 新增
export function addHistoricalCost(data) {
  return request({
    url: '/cost/info',
    method: 'post',
    data: data
  })
}

// /cost/info delete 删除
export function deleteHistoricalCost(productCategorys) {
  return request({
    url: '/cost/info/' + productCategorys,
    method: 'delete'
  })
}

// /cost/info id get 查询详情
export function getHistoricalCostById(productCategory) {
  return request({
    url: '/cost/info/' + productCategory,
    method: 'get'
  })
}

// /approval/main/getApprovalDetail get 查询详情
export function getApprovalDetail(data) {
  return request({
    url: '/approval/main/getApprovalDetail',
    method: 'get',
    params: data
  })
}

// /approval/main/yumiApproval post 提交
export function yumiApproval(data) {
  return request({
    url: '/approval/main/yumiApproval',
    method: 'post',
    data: data
  })
}

// /approval/main/zyxApproval post 拒绝
export function zyxApproval(data) {
  return request({
    url: '/approval/main/zyxApproval',
    method: 'post',
    data: data
  })
}

//approval/details/editBatch 更新详情
export function putApprovalDetails(data) {
  return request({
    url: '/approval/details/editBatch',
    method: 'put',
    data: data
  })
}

// /flowable/getApprovalDetail get 查询详情
export function getFlowableDetail(data) {
  return request({
    url: '/approval/main/flowable/getApprovalDetail',
    method: 'get',
    params: data
  })
}

// /cost/resultprice/addBatch post 新增
export function addBatchResultPrice(data) {
  return request({
    url: '/cost/resultprice/addBatch',
    method: 'post',
    data: data
  })
}

// /cost/resultprice/editBatch put 更新
export function editBatchResultPrice(data) {
  return request({
    url: '/cost/resultprice/editBatch',
    method: 'put',
    data: data
  })
}