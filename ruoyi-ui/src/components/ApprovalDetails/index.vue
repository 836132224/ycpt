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
              <el-tab-pane label="操作" name="first">
                <el-form :model="approvalForm" label-width="auto">
                  <el-form-item label="审批意见">
                    <el-input v-model="approvalForm.comment" type="textarea" :autosize="{ minRows: 5, maxRows: 5 }" />
                  </el-form-item>
                  <el-form-item label="抄送人" style="min-height: 5vh;max-height: 10vh; margin: 10px 0;overflow-y: auto;">
                    <el-button type="primary" icon="Plus" circle @click="handleOpenUser('copy')"
                      style="margin: 10px;" />
                    <el-tag :key="index" v-for="(item, index) in approvalForm.copyUser" closable
                      @close="handleClose('copy', item)" style="margin-right: 10px;margin-bottom: 10px;">
                      {{ item.nickName }}
                    </el-tag>
                  </el-form-item>
                  <el-form-item label="指定审批人" style="min-height: 5vh;max-height: 10vh; overflow-y: auto;">
                    <el-button type="primary" icon="Plus" circle @click="handleOpenUser('next')"
                      style="margin: 10px;" />
                    <el-tag :key="index" v-for="(item, index) in approvalForm.nextUser" closable
                      @close="handleClose('next', item)" style="margin-right: 10px;margin-bottom: 10px;">
                      {{ item.nickName }}
                    </el-tag>
                  </el-form-item>
                </el-form>
                <el-row :gutter="20" style="width: 100%;margin-top: 20px;">
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="success" style="margin-left: 10px;" @click="handleComplete">通过</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-tooltip class="box-item" effect="customized" content="加签人审批完需要再次审批" placement="top">
                      <el-button type="primary" style="margin-left: 10px;"
                        @click="handleOpenUser('plus')">加签</el-button>
                    </el-tooltip>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-tooltip class="box-item" effect="customized" content="转办人审批完流转到下一个审批节点" placement="top">
                      <el-button type="success" style="margin-left: 10px;"
                        @click="handleOpenUser('transfer')">转办</el-button>
                    </el-tooltip>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="warning" style="margin-left: 10px;" @click="handleReturn">退回</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="danger" style="margin-left: 10px;" @click="handleReject">拒绝</el-button>
                  </el-col>
                </el-row>
              </el-tab-pane>
              <el-tab-pane label="流程" name="second">
                测试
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
  </div>
</template>
<script setup>
import { Splitpanes, Pane } from "splitpanes"
import "splitpanes/dist/splitpanes.css"
import chooseUser from "./chooseUser.vue"
import { completeForm, rejectForm, revokeProcess, delegateForm, transferForm, returnForm, returnList } from '@/api/workflow'
import useAppStore from '@/store/modules/app'
import { watch } from "vue"
const { proxy } = getCurrentInstance()
const appStore = useAppStore()
const pageType = defineModel('pageType', { type: String, default: () => ('approval') });
const approvalInfo = defineModel('approvalInfo', { type: Object, default: () => ({}) });
const openDialog = ref(false)
const currentList = ref([])
const activeName = ref('first')
const title = ref("")
const returnTaskList = ref([])
const openReturnDialog = ref(false)
const dateType = ref("single")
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
watch(() => approvalInfo.value, (newVal) => {
  if (newVal) {
    console.log(newVal);
    approvalForm.value.procInsId = newVal.approvalId
    approvalForm.value.taskId = newVal.taskId
    // approvalForm.value = newVal
  }
}, { immediate: true, deep: true })
function handleOpenUser (type) {
  dateType.value = type
  openDialog.value = true
  title.value = "指定审批人"
}
function selectionChange (data) {
  currentList.value = data
}

function confirmBtn () {
  if (dateType.value === "next") {
    const existingIds = new Set(approvalForm.value.nextUser.map(user => user.userId));
    const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    approvalForm.value.nextUser = approvalForm.value.nextUser.concat(uniqueUsers);
  } else if (dateType.value === "copy") {
    const existingIds = new Set(approvalForm.value.copyUser.map(user => user.userId));
    const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    approvalForm.value.copyUser = approvalForm.value.copyUser.concat(uniqueUsers);
  } else if (dateType.value === "plus") {
    const existingIds = new Set(approvalForm.value.plusUser.map(user => user.userId));
    const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    approvalForm.value.plusUser = approvalForm.value.plusUser.concat(uniqueUsers);
  } else if (dateType.value === "transfer") {
    const existingIds = new Set(approvalForm.value.transferUser.map(user => user.userId));
    const uniqueUsers = currentList.value.filter(user => !existingIds.has(user.userId));
    approvalForm.value.transferUser = approvalForm.value.transferUser.concat(uniqueUsers);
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
  console.log(approvalForm.value);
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

  completeForm(queryParams).then(res => {
    if (res.code === 200) {
      proxy.$message({
        message: '通过成功',
        type: 'success'
      })
      proxy.$emit('refreshList')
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
  rejectForm(queryParams).then(res => {
    if (res.code === 200) {
      proxy.$message({
        message: '拒绝成功',
        type: 'success'
      })
    }
  })
}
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
