<template>
  <div class="openDialog">
    <el-row :gutter="20">
      <splitpanes :horizontal="appStore.device === 'mobile'" class="default-theme">
        <pane size="75">
          <el-col style="max-height: calc(100vh - 15vh);overflow-y: auto;overflow-x: hidden;">
            <slot name="approvalDetails"></slot>
          </el-col>
        </pane>
        <pane size="25">
          <el-col>
            <el-tabs v-model="activeName" type="card" class="demo-tabs">
              <el-tab-pane label="操作" name="first" v-if="approvalInfo.flag == '0'">
                <el-form :model="approvalForm" label-width="auto" ref="approvalFormRef">
                  <el-form-item label="审批意见">
                    <el-input v-model="approvalForm.comment" type="textarea" :autosize="{ minRows: 5, maxRows: 5 }" />
                  </el-form-item>
                  <el-form-item label="抄送人" style="min-height: 5vh;max-height: 10vh; margin: 10px 0;overflow-y: auto;">
                    <el-button type="primary" icon="Plus" circle @click="handleOpenUser('copy')" style="margin: 10px;"
                      :loading="submitloading" />
                    <el-tag :key="index" v-for="(item, index) in approvalForm.copyUser" closable
                      @close="handleClose('copy', item)" style="margin-right: 10px;margin-bottom: 10px;">
                      {{ item.nickName }}
                    </el-tag>
                  </el-form-item>
                  <!-- <el-form-item label="指定审批人" style="min-height: 5vh;max-height: 10vh; overflow-y: auto;">
                    <el-button type="primary" icon="Plus" circle @click="handleOpenUser('next')" style="margin: 10px;"
                      :loading="submitloading" />
                    <el-tag :key="index" v-for="(item, index) in approvalForm.nextUser" closable
                      @close="handleClose('next', item)" style="margin-right: 10px;margin-bottom: 10px;">
                      {{ item.nickName }}
                    </el-tag>
                  </el-form-item> -->
                </el-form>
                <el-row :gutter="20" style="width: 100%;margin-top: 20px;">
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="success" plain style="margin-left: 10px;" @click="handleTransmit('pass')"
                      :loading="submitloading">通过</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-tooltip class="box-item" effect="customized" content="加签人审批完需要再次审批" placement="top">
                      <el-button type="primary" plain style="margin-left: 10px;" @click="handleOpenUser('plus')"
                        :loading="submitloading">加签</el-button>
                    </el-tooltip>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-tooltip class="box-item" effect="customized" content="转办人审批完流转到下一个审批节点" placement="top">
                      <el-button type="success" plain style="margin-left: 10px;" @click="handleOpenUser('transfer')"
                        :loading="submitloading">转办</el-button>
                    </el-tooltip>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="warning" plain style="margin-left: 10px;" @click="handleReturn('return')"
                      :loading="submitloading">退回</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="danger" plain style="margin-left: 10px;" @click="handleReject('reject')"
                      :loading="submitloading">拒绝</el-button>
                  </el-col>
                </el-row>
              </el-tab-pane>
              <el-tab-pane label="流程" name="second">
                <div style="max-height: 70vh;overflow-y: auto;overflow-x: hidden;">
                  <el-timeline :key="timelineKey">
                    <el-timeline-item v-for="(activity, index) in detailList" :key="`${activity.activityId}-${index}`"
                      :icon="activity.icon" :type="activity.type">
                      <div style="font-size: 14px;font-weight: bold;">
                        {{ activity.activityType == 'endEvent' ? '结束' : activity.activityName }}
                      </div>
                      <el-card style="margin-top: 10px;">
                        <div v-if="!(activity.activityType == 'endEvent')"
                          style="margin-bottom: 10px;font-size: 14px;font-weight: bold;">
                          {{ activity.assigneeName }}
                        </div>
                        <div v-if="activity.activityType != 'startEvent' && activity.activityType != 'endEvent'">
                          <div v-if="activity.commentList && activity.commentList.length > 0">
                            <div v-for="(comment, index) in activity.commentList" :key="index">
                              <div style="margin-bottom: 10px;">
                                <el-tag :type="approveTypeTag(comment.type)">
                                  {{ commentType(comment.type) }}
                                </el-tag>
                                <span style="margin-left: 10px;">
                                  {{ parseTime(comment.time, '{y}-{m}-{d} {h}:{i}:{s}') }}
                                </span>
                              </div>
                              <div> {{ comment.fullMessage }} </div>
                            </div>
                          </div>
                          <div v-else>{{ activity.endTime }}</div>
                        </div>
                        <div v-if="activity.activityType == 'startEvent'">
                          {{ activity.createTime }}
                        </div>
                        <div v-if="activity.activityType == 'endEvent'">
                          {{ activity.endTime }}
                        </div>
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
      <el-form ref="taskFormRef" :model="approvalForm" label-width="155px">
        <el-form-item label="退回节点" prop="targetKey">
          <el-radio-group v-model="approvalForm.targetKey">
            <el-radio v-for="item in returnTaskList" :key="item.id" :value="item.id">
              {{ item.name }}-{{ item.attributes.text[0].value }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否跳过中间审批节点" prop="returnType">
          <el-radio-group v-model="approvalForm.returnType">
            <el-radio value="1">
              是
            </el-radio>
            <el-radio value="0">
              否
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
          <el-button type="primary" @click="handleRejectBtn" :loading="loadingSubmit">确认</el-button>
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
import { listUser } from "@/api/system/user";
import useAppStore from '@/store/modules/app'
import { watch } from "vue"
const { proxy } = getCurrentInstance()
const appStore = useAppStore()
// const pageType = defineModel('pageType', { type: String, default: () => ('approval') });
// const approvalInfo = defineModel('approvalInfo', { type: Object, default: () => ({}) });
const emit = defineEmits(['transmit', 'reLoad'])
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
const submitloading = ref(false)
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
const timelineKey = ref(1)
const timelineLoading = ref(false)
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
// 在 ApprovalDetails 组件中添加
let isComponentMounted = false

onMounted(() => {
  isComponentMounted = true
})

onUnmounted(() => {
  isComponentMounted = false
  // 清理所有引用
  proxy = null
})
async function getApprovalList (formVal) {
  console.log(formVal, 'approvalInfo.value');
  if (!isComponentMounted) return
  approvalInfo.value = formVal
  approvalForm.value.procInsId = formVal.approvalId
  approvalForm.value.taskId = formVal.taskId || ''
  timelineLoading.value = true
  try {
    const res = await getdetail({ procInsId: approvalForm.value.procInsId })
    if (!isComponentMounted) return
    if (res.code === 200) {
      const arr = res.data.map(item => {
        return {
          ...item,
          type: item.endTime ? 'success' : 'primary',
          icon: item.endTime ? 'Check' : 'MoreFilled'
        }
      })
      await nextTick()
      // 第三次检查组件是否已挂载
      if (!isComponentMounted) return
      detailList.value = arr.reverse()
      timelineKey.value += 1
    }
  } catch (err) {
    console.log(err, '获取审批详情失败');
  }
}
function reset () {
  approvalForm.value = {
    nextUser: [],
    copyUser: [],
    plusUser: [],
    transferUser: [],
    comment: '',
    targetKey: "",
    vars: "",
  };
  proxy.resetForm("approvalFormRef");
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
  // const existingIds = new Set(approvalForm.value.nextUser.map(user => user.userId));
  // const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
  // approvalForm.value.nextUser = approvalForm.value.nextUser.concat(uniqueUsers);
  if (dateType.value === "next") {
    approvalForm.value.nextUser = currentList.value
    openDialog.value = false
  } else if (dateType.value === "copy") {
    const existingIds = new Set(approvalForm.value.copyUser.map(user => user.userId));
    const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    approvalForm.value.copyUser = approvalForm.value.copyUser.concat(uniqueUsers);
    openDialog.value = false
  } else if (dateType.value === "plus") {
    approvalForm.value.plusUser = currentList.value
    const queryParams = {
      comment: approvalForm.value.comment,
      copyUserIds: approvalForm.value.copyUser.length ? approvalForm.value.copyUser.map(user => user.userId).join(',') : '',
      nextUserIds: approvalForm.value.nextUser.length ? approvalForm.value.nextUser.map(user => user.userId).join(',') : '',
      procInsId: approvalForm.value.procInsId,
      targetKey: "",
      userId: approvalForm.value.plusUser.length ? approvalForm.value.plusUser.map(user => user.userId).join(',') : '',
      taskId: approvalForm.value.taskId,
      vars: approvalForm.value.vars
    }
    delegateForm(queryParams).then(res => {
      proxy.$message.success(res.msg);
      openDialog.value = false;
      reset()
      emit('reLoad')
    })
  } else if (dateType.value === "transfer") {
    approvalForm.value.transferUser = currentList.value
    const queryParams = {
      comment: approvalForm.value.comment,
      copyUserIds: approvalForm.value.copyUser.length ? approvalForm.value.copyUser.map(user => user.userId).join(',') : '',
      nextUserIds: approvalForm.value.nextUser.length ? approvalForm.value.nextUser.map(user => user.userId).join(',') : '',
      procInsId: approvalForm.value.procInsId,
      targetKey: "",
      userId: approvalForm.value.transferUser.length ? approvalForm.value.transferUser.map(user => user.userId).join(',') : '',
      taskId: approvalForm.value.taskId,
      vars: approvalForm.value.vars
    }
    transferForm(queryParams).then(res => {
      proxy.$message.success(res.msg);
      openDialog.value = false;
      reset()
      emit('reLoad')
    })
  }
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
    vars: approvalForm.value.vars,
    returnType: approvalForm.value.returnType
  }
  console.log(queryParams);

  returnForm(queryParams).then(res => {
    proxy.$message.success(res.msg);
    reset()
    emit('reLoad')
  }).finally(() => {
    openReturnDialog.value = false;
  })
}
function handleComplete () {
  submitloading.value = true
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
      await updateStatus({ approvalId: approvalForm.value.procInsId, approvalStatus: 1 })
      setTimeout(() => {
        proxy.$message({
          message: '通过成功',
          type: 'success'
        })
        reset()
        emit('reLoad')
      }, 500)
    }
  }).finally(() => {
    submitloading.value = false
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
    // .filter(item => item.name != '表单提交');
    returnTaskList.value = res.data
    console.log(returnTaskList.value);
    approvalForm.value.returnType = '1'
    // taskForm.values = null;
    if (returnTaskList.value.length > 0) openReturnDialog.value = true;
    else proxy.$message.warning('当前节点无退回节点')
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
      await updateStatus({ approvalId: approvalForm.value.procInsId, approvalStatus: 3 })
      setTimeout(() => {
        proxy.$message({
          message: '拒绝成功',
          type: 'success'
        })
        reset()
        rejectVisible.value = false
        emit('reLoad')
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
    default:
      break;
  }
}


defineExpose({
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
