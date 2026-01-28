import request from '@/utils/request'

// 查询流程列表
export function listProcess(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/list',
    method: 'get',
    params: query
  })
}

// 查询流程列表
export function getProcessForm(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/getProcessForm',
    method: 'get',
    params: query
  })
}

// 部署流程实例
export function startProcess(processDefId, data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/start/' + processDefId,
    method: 'post',
    data: data
  })
}

// 删除流程实例
export function delProcess(ids) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/instance/' + ids,
    method: 'delete'
  })
}

// 获取流程图
export function getBpmnXml(processDefId) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/bpmnXml/' + processDefId,
    method: 'get'
  })
}

export function detailProcess(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/detail',
    method: 'get',
    params: query
  })
}

// 我的发起的流程
export function listOwnProcess(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/ownList',
    method: 'get',
    params: query
  })
}

// 我待办的流程
export function listTodoProcess(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/todoList',
    method: 'get',
    params: query
  })
}

// 我待签的流程
export function listClaimProcess(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/claimList',
    method: 'get',
    params: query
  })
}

// 我已办的流程
export function listFinishedProcess(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/finishedList',
    method: 'get',
    params: query
  })
}

// 查询流程抄送列表
export function listCopyProcess(query) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/process/copyList',
    method: 'get',
    params: query
  })
}

// 取消申请
export function stopProcess(data) {
  return request({
    url: 'http://172.16.13.9:8080/workflow/task/stopProcess',
    method: 'post',
    data: data
  })
}