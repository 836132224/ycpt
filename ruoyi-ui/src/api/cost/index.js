import request from '@/utils/request'

// /cost/flow put 
// 工时上报、确认配方
export function updateCostFlow(data) {
  return request({
    url: '/cost/flow',
    method: 'put',
    data: data
  })
}

// /approval/main/getProcess
export function getProcess(data) {
  return request({
    url: '/approval/main/getProcess',
    method: 'get',
    params: data
  })
}

// /approval/main/approvePass
export function approvePass(data) {
  return request({
    url: '/approval/main/approvePass',
    method: 'post',
    data: data
  })
}

// /approval/main/listOfProduct
export function listOfProduct(data) {
  return request({
    url: '/approval/main/listOfProduct',
    method: 'get',
    params: data
  })
}


// /approval/main/cbReport
export function cbReport(data) {
  return request({
    url: '/approval/main/cbReport',
    method: 'get',
    params: data
  })
}

// /approval/main/getBipDW
export function getBipDW(data) {
  return request({
    url: '/approval/main/getBipDW',
    method: 'get',
    params: data
  })
}

// /approval/main/kjSubmit
export function kjSubmit(data) {
  return request({
    url: '/approval/main/kjSubmit',
    method: 'post',
    data: data
  })
}

// /cost/product/getMaterialList
export function getMaterialList(data) {
  return request({
    url: '/cost/product/getMaterialList',
    method: 'get',
    params: data
  })
}

// /approval/main/resetPackDef2
export function resetPackDef2(data) {
  return request({
    url: '/approval/main/resetPackDef2',
    method: 'get',
    params: data
  })
}