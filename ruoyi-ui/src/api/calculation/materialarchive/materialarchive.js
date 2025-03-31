import request from '@/utils/request'

// 查询物料档案列表
export function listArchive(query) {
    return request({
        url: '/system/archive/list',
        method: 'get',
        params: query
    })
}

// 查询物料档案详细
export function getArchive(id) {
    return request({
        url: '/system/archive/' + id,
        method: 'get'
    })
}

// 新增物料档案
export function addArchive(data) {
    return request({
        url: '/system/archive',
        method: 'post',
        data: data
    })
}

// 修改物料档案
export function updateArchive(data) {
    return request({
        url: '/system/archive',
        method: 'put',
        data: data
    })
}

// 删除物料档案
export function delArchive(id) {
    return request({
        url: '/system/archive/' + id,
        method: 'delete'
    })
}
