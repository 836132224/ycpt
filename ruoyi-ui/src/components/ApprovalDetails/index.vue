<template>
  <div class="openDialog">
    <el-row :gutter="20">
      <splitpanes :horizontal="appStore.device === 'mobile'" class="default-theme">
        <pane :size="pageType == 'approval' ? 75 : 100">
          <el-col style="max-height: calc(100vh - 15vh);overflow-y: auto;overflow-x: hidden;">
            <slot name="approvalDetails"></slot>
          </el-col>
        </pane>
        <pane :size="pageType == 'approval' ? 25 : 0">
          <el-col>
            <el-tabs v-model="activeName" type="card" class="demo-tabs">
              <el-tab-pane label="操作" name="first" v-if="approvalInfo.flag == 0">
                <el-form :model="approvalForm" label-width="auto">
                  <el-form-item label="审批意见">
                    <el-input v-model="approvalForm.comment" type="textarea" :autosize="{ minRows: 5, maxRows: 5 }" />
                  </el-form-item>
                  <el-form-item label="抄送人" style="min-height: 5vh;max-height: 10vh; margin: 10px 0;overflow-y: auto;">
                    <el-button type="primary" icon="Plus" circle @click="handleTransmit('copy')"
                      style="margin: 10px;" />
                    <el-tag :key="index" v-for="(item, index) in approvalForm.copyUser" closable
                      @close="handleClose('copy', item)" style="margin-right: 10px;margin-bottom: 10px;">
                      {{ item.nickName }}
                    </el-tag>
                  </el-form-item>
                  <el-form-item label="指定审批人" style="min-height: 5vh;max-height: 10vh; overflow-y: auto;">
                    <el-button type="primary" icon="Plus" circle @click="handleTransmit('next')"
                      style="margin: 10px;" />
                    <el-tag :key="index" v-for="(item, index) in approvalForm.nextUser" closable
                      @close="handleClose('next', item)" style="margin-right: 10px;margin-bottom: 10px;">
                      {{ item.nickName }}
                    </el-tag>
                  </el-form-item>
                </el-form>
                <el-row :gutter="20" style="width: 100%;margin-top: 20px;">
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="success" style="margin-left: 10px;" @click="handleTransmit('pass')">通过</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-tooltip class="box-item" effect="customized" content="加签人审批完需要再次审批" placement="top">
                      <el-button type="primary" style="margin-left: 10px;"
                        @click="handleTransmit('plus')">加签</el-button>
                    </el-tooltip>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-tooltip class="box-item" effect="customized" content="转办人审批完流转到下一个审批节点" placement="top">
                      <el-button type="success" style="margin-left: 10px;"
                        @click="handleTransmit('transfer')">转办</el-button>
                    </el-tooltip>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="warning" style="margin-left: 10px;"
                      @click="handleTransmit('return')">退回</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="danger" style="margin-left: 10px;" @click="handleTransmit('reject')">拒绝</el-button>
                  </el-col>
                </el-row>
              </el-tab-pane>
              <el-tab-pane label="流程" name="second">
                <div style="max-height: 70vh;overflow-y: auto;overflow-x: hidden;">
                  <el-timeline>
                    <el-timeline-item v-for="(activity, index) in detailList" :key="activity.activityId"
                      :icon="activity.icon" :type="activity.type">
                      <div style="font-size: 14px;font-weight: bold;">
                        {{ activity.activityType == 'endEvent' ? '结束' : activity.activityName }}
                      </div>
                      <el-card style="margin-top: 10px;">
                        <el-form>
                          <el-form-item :label="activity.activityType == 'startEvent' ? '发起人' : '实际办理'"
                            v-if="!(activity.activityType == 'endEvent')">
                            {{ activity.assigneeName }}
                          </el-form-item>
                          <el-form-item label="接收时间" v-if="!(activity.activityType == 'endEvent')">
                            {{ activity.createTime }}
                          </el-form-item>
                          <el-form-item label="办结时间" v-if="!(activity.activityType == 'startEvent')">
                            {{ activity.endTime }}
                          </el-form-item>
                          <el-form-item label="耗时"
                            v-if="!(activity.activityType == 'endEvent' || activity.activityType == 'startEvent')">
                            {{ activity.duration }}
                          </el-form-item>
                          <div v-if="activity.commentList && activity.commentList.length > 0">
                            <div v-for="(comment, index) in activity.commentList" :key="index">
                              <div style="margin-bottom: 10px;">
                                <el-tag :type="approveTypeTag(comment.type)">
                                  {{ commentType(comment.type) }}
                                </el-tag>
                                <el-tag type="info" effect="plain" style="margin-left: 10px;">
                                  {{ parseTime(comment.time, '{y}-{m}-{d} {h}:{i}:{s}') }}
                                </el-tag>
                              </div>
                              <div style="margin-bottom: 10px;"> 审批意见：{{ comment.fullMessage }}</div>
                            </div>
                          </div>
                        </el-form>
                      </el-card>
                    </el-timeline-item>
                  </el-timeline>
                </div>
              </el-tab-pane>
            </el-tabs>
          </el-col>
        </pane>
      </splitpanes>
    </el-row>
    <el-dialog :title="title" v-model="openDialog" width="80%" append-to-body draggable destroy-on-close>
      <chooseUser ref="chooseUserRef" v-model:dateType="dateType" @selectionChange="selectionChange" />
      <div style="margin-top: 10px;text-align: right;">
        <el-button type="primary" @click="confirmBtn">确认</el-button>
        <el-button @click="openDialog = false">取 消</el-button>
      </div>
    </el-dialog>
    <el-dialog title="退回节点" v-model="openReturnDialog" width="80%" append-to-body draggable destroy-on-close>
      <el-form ref="taskFormRef" :model="approvalForm" label-width="80px">
        <el-form-item label="退回节点" prop="targetKey">
          <el-radio-group v-model="approvalForm.targetKey">
            <el-radio v-for="item in returnTaskList" :key="item.id" :value="item.id">
              {{ item.name }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div style="margin-top: 10px;text-align: right;">
        <el-button type="primary" @click="confirmReturnBtn">确认</el-button>
        <el-button @click="openReturnDialog = false">取 消</el-button>
      </div>
    </el-dialog>
    <el-dialog v-model="rejectVisible" title="拒绝" append-to-body draggable destroy-on-close>
      <span>提交后无法修改，流程将终止，请确认是否拒绝？</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="rejectVisible = false">取消</el-button>
          <el-button type="primary" @click="handleRejectBtn" :loading="loadingSubmit"
            v-hasPermi="['cost:managerment:mainItemInfo']">确认</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { parseTime } from "@/utils/ruoyi.js";
import { Splitpanes, Pane } from "splitpanes"
import "splitpanes/dist/splitpanes.css"
import chooseUser from "./chooseUser.vue"
import { completeForm, rejectForm, revokeProcess, delegateForm, transferForm, returnForm, returnList, getdetail, updateStatus } from '@/api/workflow'
import useAppStore from '@/store/modules/app'
import { watch } from "vue"
const { proxy } = getCurrentInstance()
const appStore = useAppStore()
const pageType = defineModel('pageType', { type: String, default: () => ('approval') });
// const approvalInfo = defineModel('approvalInfo', { type: Object, default: () => ({}) });
const emit = defineEmits(['transmit'])
const openDialog = ref(false)
const currentList = ref([])
// const activeName = ref('first')
const title = ref("")
const returnTaskList = ref([])
const openReturnDialog = ref(false)
const rejectVisible = ref(false)
const loadingSubmit = ref(false)
const dateType = ref("single")
const approvalInfo = ref({})
const approvalForm = ref({
  nextUser: [],
  copyUser: [],
  plusUser: [],
  transferUser: [],
  comment: '',
  procInsId: "",
  targetKey: "",
  taskId: "",
  vars: "",
})
const detailList = ref([])
const activeName = computed(() => approvalInfo.value.flag == 0 ? 'first' : 'second')
// watch(() => approvalInfo.value, (newVal) => {
//   if (newVal) {

//     // if (newVal.approvalId) {
//     //   getApprovalDetail(newVal.approvalId)
//     // }
//   }
// }, { immediate: true, deep: true })

const approveTypeTag = (val) => {
  switch (val) {
    case '1': return 'success'
    case '2': return 'warning'
    case '3': return 'danger'
    case '4': return 'primary'
    case '5': return 'success'
    case '6': return 'danger'
    case '7': return 'info'
  }
}
const commentType = (val) => {
  switch (val) {
    case '1': return '通过'
    case '2': return '退回'
    case '3': return '驳回'
    case '4': return '加签'
    case '5': return '转办'
    case '6': return '终止'
    case '7': return '撤回'
  }
}
function handleOpenUser (type) {
  dateType.value = type
  openDialog.value = true
  title.value = "选择用户"
}
function getApprovalList (formVal) {
  console.log(formVal, 'approvalInfo.value');
  approvalInfo.value = formVal
  approvalForm.value.procInsId = formVal.approvalId
  approvalForm.value.taskId = formVal.taskId
  getdetail({ procInsId: approvalForm.value.procInsId }).then(res => {
    if (res.code === 200) {
      detailList.value = res.data.map(item => {
        return {
          ...item,
          type: item.endTime ? 'success' : 'primary',
          icon: item.endTime ? 'Check' : 'MoreFilled'
        }
      }).reverse()
    }
  })
}
function selectionChange (data) {
  if (dateType.value === "copy") {
    currentList.value = data
  } else {
    currentList.value = data
    console.log(dateType.value, data);
  }
}
function confirmBtn () {
  if (dateType.value === "next") {
    // const existingIds = new Set(approvalForm.value.nextUser.map(user => user.userId));
    // const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    // approvalForm.value.nextUser = approvalForm.value.nextUser.concat(uniqueUsers);
    approvalForm.value.nextUser = currentList.value
  } else if (dateType.value === "copy") {
    const existingIds = new Set(approvalForm.value.copyUser.map(user => user.userId));
    const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    approvalForm.value.copyUser = approvalForm.value.copyUser.concat(uniqueUsers);
  } else if (dateType.value === "plus") {
    // const existingIds = new Set(approvalForm.value.plusUser.map(user => user.userId));
    // const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    // approvalForm.value.plusUser = approvalForm.value.plusUser.concat(uniqueUsers);
    approvalForm.value.plusUser = currentList.value
  } else if (dateType.value === "transfer") {
    // const existingIds = new Set(approvalForm.value.transferUser.map(user => user.userId));
    // const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    // approvalForm.value.transferUser = approvalForm.value.transferUser.concat(uniqueUsers);
    approvalForm.value.transferUser = currentList.value
  }
  if (dateType.value === "plus") {
    const queryParams = {
      comment: approvalForm.value.comment,
      copyUserIds: approvalForm.value.copyUser.length ? approvalForm.value.copyUser.map(user => user.userId).join(',') : '',
      nextUserIds: approvalForm.value.nextUser.length ? approvalForm.value.nextUser.map(user => user.userId).join(',') : '',
      procInsId: approvalForm.value.procInsId,
      targetKey: "",
      usersId: approvalForm.value.plusUser.length ? approvalForm.value.plusUser.map(user => user.userId).join(',') : '',
      taskId: approvalForm.value.taskId,
      vars: approvalForm.value.vars
    }
    delegateForm(queryParams).then(res => {
      proxy.$message.success(res.msg);
      openDialog.value = false;
    })
  } else if (dateType.value === "transfer") {
    const queryParams = {
      comment: approvalForm.value.comment,
      copyUserIds: approvalForm.value.copyUser.length ? approvalForm.value.copyUser.map(user => user.userId).join(',') : '',
      nextUserIds: approvalForm.value.nextUser.length ? approvalForm.value.nextUser.map(user => user.userId).join(',') : '',
      procInsId: approvalForm.value.procInsId,
      targetKey: "",
      usersId: approvalForm.value.transferUser.length ? approvalForm.value.transferUser.map(user => user.userId).join(',') : '',
      taskId: approvalForm.value.taskId,
      vars: approvalForm.value.vars
    }
    transferForm(queryParams).then(res => {
      proxy.$message.success(res.msg);
      openDialog.value = false;
    })
  }
  openDialog.value = false
}
function handleClose (type, item) {
  if (type === 'next') {
    approvalForm.value.nextUser = approvalForm.value.nextUser.filter(user => user.userId !== item.userId)
  } else if (type === 'copy') {
    approvalForm.value.copyUser = approvalForm.value.copyUser.filter(user => user.userId !== item.userId)
  } else if (type === 'plus') {
    approvalForm.value.plusUser = approvalForm.value.plusUser.filter(user => user.userId !== item.userId)
  } else if (type === 'transfer') {
    approvalForm.value.transferUser = approvalForm.value.transferUser.filter(user => user.userId !== item.userId)
  }
}
function confirmReturnBtn () {
  if (!approvalForm.value.targetKey) {
    proxy.$message.warning('请先选择退回节点')
    return
  }
  const queryParams = {
    comment: approvalForm.value.comment,
    procInsId: approvalForm.value.procInsId,
    targetKey: approvalForm.value.targetKey,
    taskId: approvalForm.value.taskId,
    vars: approvalForm.value.vars
  }
  returnForm(queryParams).then(res => {
    proxy.$message.success(res.msg);
  }).finally(() => {
    openReturnDialog.value = false;
  })
}
function handleComplete () {
  const queryParams = {
    comment: approvalForm.value.comment,
    copyUserIds: approvalForm.value.copyUser.length ? approvalForm.value.copyUser.map(user => user.userId).join(',') : '',
    nextUserIds: approvalForm.value.nextUser.length ? approvalForm.value.nextUser.map(user => user.userId).join(',') : '',
    procInsId: approvalForm.value.procInsId,
    targetKey: "",
    taskId: approvalForm.value.taskId,
    vars: approvalForm.value.vars
  }
  console.log(queryParams);
  completeForm(queryParams).then(async res => {
    if (res.code === 200) {
      await updateStatus({ approvalId: approvalForm.value.procInsId, status: 0 })
      setTimeout(() => {
        proxy.$message({
          message: '通过成功',
          type: 'success'
        })
      }, 500)
    }
  })
}
function handleReturn () {
  const queryParams = {
    comment: approvalForm.value.comment,
    copyUserIds: approvalForm.value.copyUser.length ? approvalForm.value.copyUser.map(user => user.userId).join(',') : '',
    nextUserIds: approvalForm.value.nextUser.length ? approvalForm.value.nextUser.map(user => user.userId).join(',') : '',
    procInsId: approvalForm.value.procInsId,
    targetKey: "",
    taskId: approvalForm.value.taskId,
    vars: approvalForm.value.vars
  }
  console.log(queryParams);
  returnList(queryParams).then(res => {
    returnTaskList.value = res.data;
    taskForm.values = null;
    openReturnDialog.value = true;
  })
}
function handleReject () {
  rejectVisible.value = true
}
function handleRejectBtn () {
  loadingSubmit.value = true
  const queryParams = {
    comment: approvalForm.value.comment,
    copyUserIds: approvalForm.value.copyUser.length ? approvalForm.value.copyUser.map(user => user.userId).join(',') : '',
    nextUserIds: approvalForm.value.nextUser.length ? approvalForm.value.nextUser.map(user => user.userId).join(',') : '',
    procInsId: approvalForm.value.procInsId,
    targetKey: "",
    taskId: approvalForm.value.taskId,
    vars: approvalForm.value.vars,
    values: null
  }
  rejectForm(queryParams).then(async res => {
    if (res.code === 200) {
      await updateStatus({ approvalId: approvalForm.value.procInsId, status: 0 })
      setTimeout(() => {
        proxy.$message({
          message: '拒绝成功',
          type: 'success'
        })
      }, 500)
    }
  }).finally(() => {
    loadingSubmit.value = false
  })
}

function handleTransmit (type) {
  emit('transmit', type)
}

function handleSubmit (type) {
  switch (type) {
    case 'pass':
      handleComplete(type)
      break;
    case 'return':
      handleReturn(type)
      break;
    case 'reject':
      handleReject(type)
      break;
    case 'transfer':
      handleOpenUser(type)
      break;
    case 'plus':
      handleOpenUser(type)
      break;
    case 'copy':
      handleOpenUser(type)
      break;
    case 'next':
      handleOpenUser(type)
      break;
    default:
      break;
  }
}


defineExpose({
  handleComplete,
  handleSubmit,
  getApprovalList
})
</script>

<style lang='scss' scoped>
.openDialog {
  max-height: calc(100vh - 15vh);
  overflow-y: auto;
  overflow-x: hidden;

}

.toggle-btn {
  margin-bottom: 20px;
  border-radius: 10px;
}
</style>
<style>
.el-popper.is-customized {
  padding: 6px 12px;
  max-width: 35vw;
  color: #ff4b4b;
  background: linear-gradient(90deg, rgb(252, 241, 182), rgb(254, 243, 183));
}

.el-popper.is-customized .el-popper__arrow::before {
  background: linear-gradient(45deg, rgb(241, 230, 166), rgb(254, 243, 183));
  right: 0;
}
</style>
