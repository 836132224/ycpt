<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="流程标识" prop="processKey">
        <el-input v-model="queryParams.processKey" placeholder="请输入流程标识" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="流程名称" prop="processName">
        <el-input v-model="queryParams.processName" placeholder="请输入流程名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="流程分类" prop="category">
        <el-select v-model="queryParams.category" clearable placeholder="请选择">
          <el-option v-for="item in categoryOptions" :key="item.categoryId" :label="item.categoryName"
            :value="item.code">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="提交时间">
        <el-date-picker v-model="dateRange" style="width: 240px" value-format="yyyy-MM-dd HH:mm:ss" type="daterange"
          range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"
          :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" :disabled="multiple" @click="handleDelete">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" v-hasPermi="['workflow:process:ownExport']"
          @click="handleExport">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="ownProcessList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="流程编号" align="center" prop="procInsId" :show-overflow-tooltip="true" />
      <el-table-column label="流程名称" align="center" prop="procDefName" :show-overflow-tooltip="true" />
      <el-table-column label="流程类别" align="center" prop="category" :formatter="categoryFormat" />
      <el-table-column label="流程版本" align="center" width="80px">
        <template #default="scope">
          <el-tag>v{{ scope.row.procDefVersion }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前节点" align="center" prop="taskName" />
      <el-table-column label="提交时间" align="center" prop="createTime" width="180" />
      <el-table-column label="流程状态" align="center" width="100">
        <template #default="scope">
          <dict-tag :options="wf_process_status" :value="scope.row.processStatus" />
        </template>
      </el-table-column>
      <el-table-column label="耗时" align="center" prop="duration" width="180" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button type="text" icon="el-icon-tickets" @click="handleFlowRecord(scope.row)"
            v-hasPermi="['workflow:process:query']">详情</el-button>
          <el-button type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-if="scope.row.finishTime"
            v-hasPermi="['workflow:process:remove']">删除</el-button>
          <el-button type="text" icon="el-icon-circle-close" @click="handleStop(scope.row)"
            v-hasPermi="['workflow:process:cancel']">取消</el-button>
          <el-button type="text" icon="el-icon-refresh-right" v-hasPermi="['workflow:process:start']"
            @click="handleAgain(scope.row)">重新发起</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

  </div>
</template>

<script setup name="workOwn">
import { listOwnProcess, stopProcess, delProcess } from '@/api/workflow/process';
import { listAllCategory } from '@/api/workflow/category';
const { proxy } = getCurrentInstance();
const { wf_process_status } = proxy.useDict("wf_process_status")
const router = useRouter();

const loading = ref(true)
const processLoading = ref(true)
// 选中数组
const ids = ref([])
// 非单个禁用
const single = ref(true)
// 非多个禁用
const multiple = ref(true)
// 显示搜索条件
const showSearch = ref(true)
// 总条数
const total = ref(0)
// 流程分类列表
const categoryOptions = ref([])
// 流程定义列表
const processTotal = ref(0)
// 我发起的流程列表数据
const ownProcessList = ref([])
// 弹出层标题
const title = ref("")
// 是否显示弹出层
const open = ref(false)
// 弹出层内容
const src = ref("")
// 流程定义列表
const definitionList = ref([])
// 日期范围
const dateRange = ref([])
// 查询参数
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  processKey: undefined,
  processName: undefined,
  category: undefined
})
// 表单参数
const form = ref({})
// 表单校验
const rules = ref({
})
// beforeRouteEnter(() => {
//   getList();
// })
getCategoryList();
getList()
/** 查询流程分类列表 */
function getCategoryList () {
  listAllCategory().then(response => categoryOptions.value = response.data)
}
/** 查询流程定义列表 */
function getList () {
  processLoading.value = true;
  listOwnProcess(proxy.addDateRange(queryParams.value, dateRange.value)).then(response => {
    ownProcessList.value = response.rows;
    processTotal.value = response.total;
    processLoading.value = false;
  });
}
// 取消按钮
function cancel () {
  open.value = false;
  reset();
}
// 表单重置
function reset () {
  form.value = {
    id: null,
    name: null,
    category: null,
    key: null,
    tenantId: null,
    deployTime: null,
    derivedFrom: null,
    derivedFromRoot: null,
    parentDeploymentId: null,
    engineVersion: null
  };
  proxy.$refs["form"].resetFields();
}
/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  getList();
}
/** 重置按钮操作 */
function resetQuery () {
  dateRange.value = [];
  proxy.$refs["queryForm"].resetFields();
  handleQuery();
}
// 多选框选中数据
function handleSelectionChange (selection) {
  ids.value = selection.map(item => item.procInsId);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
}
/** 重新发起按钮操作 */
function handleAgain (row) {
  router.push({
    path: '/workflow/process/start/' + row.deployId,
    query: {
      definitionId: row.procDefId,
      procInsId: row.procInsId
    }
  })
  console.log(row);
}
/**  取消流程申请 */
function handleStop (row) {
  const params = {
    procInsId: row.procInsId
  }
  stopProcess(params).then(res => {
    proxy.$modal.msgSuccess(res.msg);
    getList();
  });
}
/** 流程流转记录 */
function handleFlowRecord (row) {
  router.push({
    path: '/workflow/process/detail/' + row.procInsId,
    query: {
      processed: false
    }
  })
}
/** 删除按钮操作 */
function handleDelete (row) {
  const ids = row.procInsId || ids.value;
  proxy.$confirm('是否确认删除流程定义编号为"' + ids + '"的数据项?', "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(function () {
    return delProcess(ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  })
}
/** 导出按钮操作 */
function handleExport () {
  download('workflow/process/ownExport', {
    ...queryParams.value
  }, `wf_own_process_${new Date().getTime()}.xlsx`)
}
function categoryFormat (row, column) {
  return categoryOptions.value.find(k => k.code === row.category)?.categoryName ?? '';
}

</script>
