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
                    <el-button type="success" style="margin-left: 10px;">通过</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="primary" style="margin-left: 10px;" @click="handleOpenUser('plus')">加签</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="success" style="margin-left: 10px;"
                      @click="handleOpenUser('transfer')">转办</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="warning" style="margin-left: 10px;">退回</el-button>
                  </el-col>
                  <el-col :span="1.5" style="margin-bottom: 10px;">
                    <el-button type="danger" style="margin-left: 10px;">拒绝</el-button>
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
  </div>
</template>
<script setup>
import useAppStore from '@/store/modules/app'
import { Splitpanes, Pane } from "splitpanes"
import "splitpanes/dist/splitpanes.css"
const appStore = useAppStore()
import chooseUser from "./chooseUser.vue"
const openDialog = ref(false)
const currentList = ref([])
const activeName = ref('first')
const isExpanded = ref(false)
const title = ref("")
const dateType = ref("single")
const approvalForm = ref({
  nextUser: [],
  copyUser: [],
  plusUser: [],
  transferUser: [],
  comment: ''
})


const togglePanel = () => {
  isExpanded.value = !isExpanded.value
}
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
