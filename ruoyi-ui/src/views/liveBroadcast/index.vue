<template>
  <div>
    <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
      <el-tab-pane label="达播" name="1"></el-tab-pane>
      <el-tab-pane label="自播" name="2"></el-tab-pane>
    </el-tabs>
    <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="100px" label-position="left">
      <el-row :gutter="20">
        <el-col :span="6" v-if="activeName == '1'">
          <el-form-item label="达人名称" prop="userName" style="width: 100%" label-width="80px">
            <el-input v-model="queryParams.userName" placeholder="请输入达人名称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="审批创建日期" prop="phonenumber" style="width: 100%">
            <el-date-picker v-model="queryParams.phonenumber" type="daterange" range-separator="-" start-placeholder=""
              end-placeholder="" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item>
            <el-button type="primary" plain icon="Search" @click="handleQuery">搜索</el-button>
            <el-button type="primary" plain icon="Refresh" @click="resetQuery">重置</el-button>
            <el-button type="primary" plain icon="Download" @click="handleExport">导出</el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <el-table :data="tableData" style="width: 100%">
      <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps" show-overflow-tooltip
        :width="item.width">
        <template #default="scope" v-if="item.props == item.slots">测试 </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="150">
        <template #default="scope">
          <el-link :underline="false" type="primary" @click="toWatch">查看</el-link>
          <el-link :underline="false" type="primary">复用</el-link>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />
    <dialogInfo v-model:dialogVisible="dialogVisible" />
  </div>
</template>

<script setup>
import dialogInfo from "./components/dialogInfo.vue";
const total = ref(10);
/** 搜索条件 */
const queryParams = ref({
  pageNum: 1, // 当前页码
  pageSize: 10, // 每页显示条数
  userName: '', // 用户名称
  phonenumber: '' // 手机号码 
});
const activeName = ref('1');
const handleClick = (tab, event) => {
  activeName.value = tab.props.name
  queryParams.value.pageNum = 1;
  if (activeName.value == 1) {

  } else {

  }
};
const value = ref('')
const tableData = ref([
  { date: '2023-01-01', name: '张三', address: '北京市海淀区' },
  { date: '2023-01-01', name: '李四', address: '北京市海淀区' },
  { date: '2023-01-01', name: '王五', address: '北京市海淀区' }
]);
const tableProps = [
  { props: 'date', label: '审批创建日期', width: 120 },
  { props: 'name', label: '审批状态' },
  { props: 'address', label: '审批结果', slots: 'address' },
  { props: 'address', label: '达人名称', slots: 'address' },
  { props: 'address', label: '平台', slots: 'address' },
  { props: 'address', label: '大促等级', slots: 'address' },
  { props: 'address', label: '达人等级', slots: 'address' },
  { props: 'address', label: '合作频次', slots: 'address' },
  { props: 'address', label: '优惠方式', slots: 'address' },
  { props: 'address', label: '坑位费', slots: 'address' },
  { props: 'address', label: '直播日期', slots: 'address' },
  { props: 'address', label: '直播间名称', slots: 'address', width: 120 },
  { props: 'address', label: '佣金比例', slots: 'address' },
  { props: 'address', label: '坑产预估', slots: 'address' },
  { props: 'address', label: 'Roi', slots: 'address' },
  { props: 'address', label: '手机号', slots: 'address' },
  { props: 'address', label: '填报人', slots: 'address' },
  { props: 'address', label: '备注', slots: 'address' },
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
/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  getList();
}
function getList () {

}
const resetQuery = () => { };
const handleExport = () => { };
const dialogVisible = ref(false);
function toWatch () {
  dialogVisible.value = true;
}
</script>

<style scoped lang="scss">
.el-link {
  margin-right: 8px;
}
</style>
