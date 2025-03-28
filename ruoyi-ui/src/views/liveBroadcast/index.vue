<template>
  <div>
    <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
      <el-tab-pane label="单品机制" name="first"></el-tab-pane>
      <el-tab-pane label="多品机制" name="second"></el-tab-pane>
    </el-tabs>
    <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="审批创建日期" prop="phonenumber" style="width: 100%">
            <el-date-picker v-model="queryParams.phonenumber" type="daterange" range-separator="-" start-placeholder=""
              end-placeholder="" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="平台" prop="userName" style="width: 100%">
            <el-select v-model="value" class="m-2" placeholder="请选择平台">
              <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value"
                @change="handleQuery" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="申请店铺" prop="userName" style="width: 100%">
            <el-select v-model="value" class="m-2" placeholder="请选择申请店铺">
              <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value"
                @change="handleQuery" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="活动等级" prop="userName" style="width: 100%">
            <el-select v-model="value" class="m-2" placeholder="请选择活动等级">
              <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value"
                @change="handleQuery" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="活动名称" prop="userName" style="width: 100%">
            <el-input v-model="queryParams.userName" placeholder="请输入活动名称" clearable @input="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item>
            <el-button type="primary" plain icon="Refresh" @click="resetQuery">重置</el-button>
            <el-button type="primary" plain icon="Download" @click="handleExport">导出</el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <el-table :data="tableData" style="width: 100%">
      <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps">
        <template #default="scope" v-if="item.props == item.slots">测试 </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="150">
        <template #default="scope">
          <el-button type="text" @click="toWatch">查看</el-button>
          <el-button type="text">复用</el-button>
        </template>
      </el-table-column>

    </el-table>
    <dialogInfo v-model:dialogVisible="dialogVisible" />
  </div>
</template>

<script setup>
import dialogInfo from "./components/dialogInfo.vue";
const queryParams = ref({
  userName: '', // 用户名称
  phonenumber: '' // 手机号码 
});
const activeName = ref('first');
const handleClick = (tab, event) => {
  console.log(tab.props, 'tab');

};
const value = ref('')
const tableData = ref([
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' }
]);
const tableProps = [
  { props: 'date', label: '日期' },
  { props: 'name', label: '姓名' },
  { props: 'address', label: '地址', slots: 'address' }
]
const options = [
  {
    value: 'Option1',
    label: 'Option1',
  },
  {
    value: 'Option2',
    label: 'Option2',
  },
  {
    value: 'Option3',
    label: 'Option3',
  },
  {
    value: 'Option4',
    label: 'Option4',
  },
  {
    value: 'Option5',
    label: 'Option5',
  },
]
const handleQuery = () => { };
const resetQuery = () => { };
const handleExport = () => { };
const dialogVisible = ref(false);
function toWatch () {
  dialogVisible.value = true;
}
</script>

<style scoped lang="scss"></style>
