<template>
  <div>
    <el-dialog :title="title" v-model="stepListOpen" width="80%" append-to-body draggable destroy-on-close>
      <div class="steps-demo">
        <div class="steps-container">
          <div v-for="(step, index) in stepList" :key="index" class="step" :class="getStatus(step.status)">
            <div class="step-icon"></div>
            <div class="step-content">
              <div class="step-title">{{ step.nodeName }}</div>
              <div class="step-description">{{ step.finishTime ? step.finishTime : step.status }}</div>
            </div>
            <div class="step-line" :style="{ width: step.status === '结束' ? '100%' : 0 }"></div>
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
    stepList.value = res.data.map(item => {
      return {
        ...item,
        type: item.endTime ? 'success' : 'primary',
        icon: item.endTime ? 'Check' : 'MoreFilled'
      }
    }).reverse()
  })
}
const getStatus = (status) => {
  if (status === '结束') return 'finish'
  if (status === '进行中') return 'process'
  if (status === '撤销') return 'wait'
  if (status === '已驳回') return 'reject'
  if (status === '待审批') return 'waring'
  return 'wait'
}
const routerMpa = {
  "提交测算需求": '/cost/calculation',
  "产品创新部总监审批": '/cost/apportion',
  "配方确认": '/cost/formula',
  "内包材报价": '/cost/inpackprice',
  "外包材确认": '/cost/outpackprice',
  "生产工时上报": '/cost/productionHours',
  "测算结果反馈": '/cost/resultprice',
  "财务主管审批": '/cost/apportion',
}
function handleClick (step) {
  if (step.permissionPage == 0) {
    stepListOpen.value = false
    router.push(routerMpa[step.nodeName])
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
