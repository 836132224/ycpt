<template>
  <div class="steps-demo">
    <div class="steps-container">
      <div v-for="(step, index) in steps" :key="index" class="step" :class="getStatus(step.status)">
        <div class="step-icon"></div>
        <div class="step-content">
          <div class="step-title">{{ step.title }}</div>
          <div class="step-description">{{ step.description }}</div>
        </div>
      </div>
      <div class="step-line" :style="lineStyle"></div>
    </div>
  </div>
</template>
<script setup>
import { onMounted, onUnmounted } from 'vue'
const steps = defineModel('steps', { type: Array, default: () => [] })
// const steps = ref([
//   {
//     id: 1,
//     title: '提交测算需求',
//     status: 1,
//     description: '202552233'
//   },
//   {
//     id: 2,
//     title: '配方确认',
//     status: 2,
//     description: '进行中'
//   },
//   {
//     id: 3,
//     title: '内包材报价',
//     status: 2,
//     description: '进行中'
//   },
//   {
//     id: 4,
//     title: '外包材报价',
//     status: 2,
//     description: '进行中'
//   },
//   {
//     id: 5,
//     title: '生产工时上传',
//     status: 2,
//     description: '进行中'
//   },
//   {
//     id: 6,
//     title: '测算结果反馈',
//     status: 3,
//     description: '未开始'
//   },
//   {
//     id: 7,
//     title: '知会相关人',
//     status: 3,
//     description: '未开始'
//   },
// ])
// 创建响应式变量存储窗口宽度
const windowWidth = ref(window.innerWidth)

// 更新窗口宽度的函数
const updateWidth = () => {
  windowWidth.value = window.innerWidth
}

// 组件挂载时添加事件监听
onMounted(() => {
  window.addEventListener('resize', updateWidth)
})

// 组件卸载时移除事件监听
onUnmounted(() => {
  window.removeEventListener('resize', updateWidth)
})
// 计算连接线样式
const lineStyle = computed(() => {
  const currentStep = steps.value.filter(item => item.status !== 3).length
  const percentage = (currentStep / (steps.value.length)) * 100
  return {
    width: `${percentage}%`,
    height: '2px'
  }
})

// 获取步骤状态
const getStatus = (status) => {
  if (status === 1) return 'finish'
  if (status === 2) return 'process'
  return 'wait'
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

.step:last-child {
  flex: none;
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
  background: #409eff;
  z-index: 1;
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
</style>
