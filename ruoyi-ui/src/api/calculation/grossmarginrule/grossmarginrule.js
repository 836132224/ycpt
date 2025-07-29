import request from '@/utils/request'

// 查询毛利率规则维护列表
export function listGrossmarginrule(query) {
  return request({
    url: '/system/grossmarginrule/list',
    method: 'get',
    params: query
  })
}

// 查询毛利率规则维护详细
export function getGrossmarginrule(mechanismType) {
  return request({
    url: '/system/grossmarginrule/' + mechanismType,
    method: 'get'
  })
}

// 新增毛利率规则维护
export function addGrossmarginrule(data) {
  return request({
    url: '/system/grossmarginrule',
    method: 'post',
    data: data
  })
}

// 修改毛利率规则维护
export function updateGrossmarginrule(data) {
  return request({
    url: '/system/grossmarginrule',
    method: 'put',
    data: data
  })
}

// 删除毛利率规则维护
export function delGrossmarginrule(mechanismType) {
  return request({
    url: '/system/grossmarginrule/' + mechanismType,
    method: 'delete'
  })
}

// 获取毛利率规则维护字典
export function getGrossprofitRules() {
  return request({
    url: '/system/dict/data/type/grossprofit_rules',
    method: 'get'
  })
}

// system/dict/data
// 获取毛利率规则维护字典
export function putDictData(data) {
  return request({
    url: '/system/dict/data',
    method: 'PUT',
    data: data
  })
}