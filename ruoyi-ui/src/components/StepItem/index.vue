<template>
  <div>
    <el-dialog :title="title" v-model="stepListOpen" width="80%" append-to-body draggable destroy-on-close>
      <div class="steps-demo">
        <div class="steps-container">
          <div style="display: flex;width: 100%;overflow-x: auto;">
            <div v-for="(step, index) in stepList" :key="index" class="step" :class="getStatus(step.status)">
              <div class="step-icon"></div>
              <div class="step-content">
                <div class="step-title">{{ step.activityName }}</div>
                <div class="step-description"
                  v-if="step.activityType != 'startEvent' || step.activityType == 'endEvent'">
                  {{ step.assigneeName }}
                </div>
                <div class="step-description" v-if="step.status == 7"> 流程被发起人撤回</div>
                <div class="step-description" v-if="step.status != 7"> {{ commentType(step.status) }}</div>
                <div class="step-description">{{ step.endTime ? step.endTime : commentType(step.status) }}</div>
              </div>
            </div>

          </div>
        </div>
      </div>
    </el-dialog>
  </div>

</template>
<script setup>
import { getdetail } from '@/api/workflow'
import { watch } from 'vue';
const route = useRoute();
const router = useRouter();
const procInsId = defineModel('procInsId', { type: String, default: () => '' })
const stepListOpen = defineModel('stepListOpen', { type: Boolean, default: () => false })
const title = defineModel('title', { type: String, default: () => '' })
const stepList = ref([])
watch(() => procInsId.value, (newVal) => {
  if (newVal) {
    getApprovalDetail()
  }
}, { immediate: true })

function getApprovalDetail () {
  getdetail({ procInsId: procInsId.value }).then(res => {
    stepList.value = res.data.map((item, index) => {
      console.log(item.commentList && item.commentList[0] ? item.commentList[0].type : (item.activityType == 'endEvent' || item.activityType == 'startEvent') ? '1' : '', index);
      return {
        ...item,
        activityName: item.activityType == 'endEvent' ? '结束' : item.activityName,
        status: item.commentList && item.commentList[0] ? item.commentList[0].type : (item.activityType == 'endEvent' || item.activityType == 'startEvent') ? '1' : ''
      }
    }).reverse()
    console.log(stepList.value)
  })
}
const getStatus = (val) => {
  switch (val) {
    case '1': return 'finish'
    case '2': return 'warning'
    case '3': return 'reject'
    case '4': return 'wait'
    case '5': return 'finish'
    case '6': return 'reject'
    case '7': return 'wait'
  }
}
function commentType (val) {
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
</script>
<style scoped lang="scss">
.steps-demo {
  padding: 20px 0;
  width: 100%;
}

.steps-container {
  display: flex;
  justify-content: space-between;
  position: relative;
  margin-bottom: 40px;
  overflow: hidden;
}

.steps-container::before {
  content: '';
  position: absolute;
  top: 6px;
  left: 0;
  right: 0;
  height: 2px;
  background-color: #e4e7ed;
  z-index: 1;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 2;
  flex: 1;
}

.step-icon {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #d3d4d6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  position: relative;
  margin-bottom: 10px;
  transition: all 0.3s ease;
}

.step-content {
  text-align: center;
}

.step-title {
  font-weight: 600;
  margin-bottom: 5px;
  color: #606266;
}

.step-description {
  font-size: 0.85rem;
  color: #909399;
  max-width: 150px;
  line-height: 1.4;
}

.step-line {
  position: absolute;
  top: 6px;
  height: 2px;
  background: #67c23a;
  z-index: -1;
  transition: all 0.4s ease;
}

/* 步骤状态 */
.step.process .step-icon {
  border-color: #409eff;
  background: #409eff;
}

.step.finish .step-icon {
  border-color: #67c23a;
  background: #67c23a;
}

.step.process .step-title,
.step.process .step-description {
  color: #409eff;
  font-weight: 700;
}

.step.finish .step-title,
.step.finish .step-description {
  color: #67c23a;
}

.step.reject .step-icon {
  border-color: #f56c6c;
  background: #f56c6c;
}

.step.reject .step-title,
.step.reject .step-description {
  color: #f56c6c;
}

.step.waring .step-icon {
  border-color: #e6a23c;
  background: #e6a23c;
}

.step.waring .step-title,
.step.waring .step-description {
  color: #e6a23c;
}
</style>
