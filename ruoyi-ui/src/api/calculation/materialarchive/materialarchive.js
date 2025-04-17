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

// 获取存货名称列表
export function getArchiveNameList(query) {
    return request({
        url: '/system/archive/nameList',
        method: 'get',
        params: query
    })
}

// 查询旺店通物料档案信息
export function getArchivefromWdt(query) {
    return request({
        url: '/system/archive/fromWdt',
        method: 'get',
        params: query
    })
}

// 根据品牌查询商品类别 /system/archive/findTypeByBrands
export function findTypeByBrand(query) {
    return request({
        url: '/system/archive/findTypeByBrands',
        method: 'get',
        params: query
    })
}
// 根据品牌查询商品类别 /system/archive/findGoodsByType
export function findGoodsByType(query) {
    return request({
        url: '/system/archive/findNewTypeByBrands',
        method: 'get',
        params: query
    })
}

// /activity/getInfoByMechanismId/{mechanismId}/{type}
export function getInfoByMechanismId(query) {
    return request({
        url: '/activity/getInfoByMechanismId/' + query.mechanismId + '/' + query.type,
        method: 'get'
    })
}
// /system/pricemechanismfillingmain
export function postPriceMechanismFillingMain(data) {
    return request({
        url: '/system/pricemechanismfillingmain',
        method: 'POST',
        data: data
    })
}

// 
export function getId() {
    return request({
        url: '/system/pricemechanismfillingmain/getId',
        method: 'get'
    })
}

// 
export function listPriceMechanism(query) {
    return request({
        url: '/system/pricemechanismfillingmain/list',
        method: 'get',
        params: query
    })
}


//activity/selectActDetailByMechanismId
export function selectActDetailByMechanismId(mechanismId) {
    return request({
        url: '/activity/selectActDetailByMechanismId',
        method: 'get',
        params: {
            mechanismId
        }
    })
}

//activity/selectMaterialByActId
export function selectMaterialByActId(actId) {
    return request({
        url: '/activity/selectMaterialByActId',
        method: 'get',
        params: {
            actId
        }
    })
}
// /activity/findCalData
export function findCalData(query) {
    return request({
        url: '/activity/findCalData',
        method: 'post',
        data: query
    })
}

// /system/details
export function getDetails(query) {
    return request({
        url: '/system/details',
        method: 'post',
        data: query
    })
}

// /system/details/getInfo/{activityId}
export function getInfo(activityId) {
    return request({
        url: '/system/details/getInfo/' + activityId,
        method: 'get'
    })
}

// /system/pricemechanismfillingmain/getDetailData
export function getDetailData(mechanismId) {
    return request({
        url: '/system/pricemechanismfillingmain/getDetailData',
        method: 'get',
        params: {
            mechanismId
        }
    })
}


// /approval/submit
export function approvalSubmit(data) {
    return request({
        url: '/approval/submit',
        method: 'post',
        data: data
    })
}

// /system/pricemechanismfillingmain/copyMechanism
export function copyMechanism(data) {
    return request({
        url: '/system/pricemechanismfillingmain/copyMechanism',
        method: 'post',
        data: data
    })
}

// /system/pricemechanismfillingmain/getDataNoId
export function getDataNoId(mechanismId) {
    return request({
        url: '/system/pricemechanismfillingmain/getDataNoId',
        method: 'get',
        params: {
            mechanismId
        }
    })
}

// /system/pricemechanismfillingmain/getExpertNameAndLiveName
export function getExpertNameAndLiveName(query) {
    return request({
        url: '/system/pricemechanismfillingmain/getExpertNameAndLiveName',
        method: 'get',
        params: query
    })
}

// /system/pricemechanismfillingmain/{id}
export function getMechanismById(id) {
    return request({
        url: '/system/pricemechanismfillingmain/' + id,
        method: 'get'
    })
}