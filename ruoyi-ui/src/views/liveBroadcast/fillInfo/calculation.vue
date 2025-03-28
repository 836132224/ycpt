<template>
  <div>
    <el-drawer v-model="calculation" :title="title" direction="rtl" size="60%">
      <div style="max-height: 60vh;overflow-y: scroll;margin-bottom: 20px;">
        <div class="shopbox" v-for="item in 8"></div>
      </div>
      <div style="float: right;">
        <el-button type="primary" plain icon="Tickets">保存</el-button>
        <el-button type="primary" plain icon="Tickets">提交审批</el-button>
        <el-button type="primary" plain icon="Tickets">测算</el-button>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>

const calculation = defineModel('calculation', { default: false, type: Boolean })
const title = '达播测算'
</script>

<style scoped lang="scss">
.shopbox {
  width: 100%;
  height: 200px;
  background-color: aquamarine;
  margin: 15px 0;
}
</style>
