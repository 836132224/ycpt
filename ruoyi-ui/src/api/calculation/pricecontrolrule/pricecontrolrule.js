import request from '@/utils/request'

// 查询二手价规格维护列表
export function listPricecontrolrule(query) {
  return request({
    url: '/calculation/pricecontrolrule/list',
    method: 'get',
    params: query
  })
}

// 查询二手价规格维护详细
export function getPricecontrolrule(id) {
  return request({
    url: '/calculation/pricecontrolrule/' + id,
    method: 'get'
  })
}

// 新增二手价规格维护
export function addPricecontrolrule(data) {
  return request({
    url: '/calculation/pricecontrolrule',
    method: 'post',
    data: data
  })
}

// 修改二手价规格维护
export function updatePricecontrolrule(data) {
  return request({
    url: '/calculation/pricecontrolrule',
    method: 'put',
    data: data
  })
}

// 删除二手价规格维护
export function delPricecontrolrule(id) {
  return request({
    url: '/calculation/pricecontrolrule/' + id,
    method: 'delete'
  })
}
