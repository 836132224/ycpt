<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="108px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品编码" prop="productCode" style="width: 100%;">
            <el-input v-model="queryParams.productCode" placeholder="请输入产品编码" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品名称" prop="productName" style="width: 100%;">
            <el-input v-model="queryParams.productName" placeholder="请输入产品名称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="测算时间" prop="expectedTime" style="width: 100%;">
            <el-date-picker v-model="queryParams.expectedTime" type="daterange" range-separator="-"
              start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="主体" prop="subject" style="width: 100%;">
            <el-select v-model="queryParams.subject" placeholder="请选择主体" clearable>
              <el-option v-for="dict in subject" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <el-table v-loading="loading" :data="productList" row-key="id" ref="tableRef">
      <el-table-column :label="item.label" align="center" :prop="item.prop" :fixed="item.fixed"
        v-for="item in columnList" :key="item.prop" :width="item.width">
        <template #default="scope">
          <span v-if="item.prop !== 'costEstimationProductFileList'">{{ item.formatter(scope.row[item.prop]) }}</span>
          <span v-else>
            <el-button link type="primary" @click="handleClick(scope.row)"
              v-if="scope.row.costEstimationProductFileList?.length > 0"> 查看 </el-button>
            <span v-else>-</span>
          </span>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog title="查看流程状态" v-model="stepListOpen" width="90%" append-to-body draggable destroy-on-close>
      <stepItem v-model:stepList="stepList"></stepItem>
    </el-dialog>
  </div>
</template>

<script setup name="ProcessStatus">
import stepItem from "../componts/stepItem.vue";
import productTable from "../componts/productTable.vue";
import addProductVue from "../componts/addProduct.vue";
import { getProduct, delProduct, addProduct, updateProduct, addApprovalDetails, listProduct } from "@/api/cost/product";
import { getProcess, listOfProduct } from "@/api/cost/index.js";
import { parseTime } from "@/utils/ruoyi.js";

const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');

const stepList = ref([])
const productList = ref([])
const stepListOpen = ref(false)
const loading = ref(false)
const total = ref(0)
const tableRef = ref(null)
const columnList = ref([
  { label: '主体', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
  { label: '测算时间', prop: 'update_time', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120, },
  { label: '测算场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label },
  { label: '产品简称', prop: 'product_shot_name', formatter: (v) => v, width: 180, },
  { label: '产品PM', prop: 'createBy', formatter: (v) => v, width: 120, },
  { label: '产品编码', prop: 'product_code', formatter: (v) => v, width: 180, },
  { label: '产品名称', prop: 'product_name', fixed: 'left', formatter: (v) => v, width: 180, },
  { label: '规格', prop: 'specs', formatter: (v) => v },
  { label: '计量单位', prop: 'specs', formatter: (v) => v },
  { label: '建议零售价', prop: 'msrp', width: 120, formatter: (v) => proxy.$formatNumber(v?.toFixed(2)) },
  { label: '产品等级', prop: 'product_grade', formatter: (v) => v },
  { label: '主控渠道', prop: 'main_control_channel', formatter: (v) => v },
  { label: '预计上市时间', prop: 'expected_time', width: 120, formatter: (v) => parseTime(v, '{y}-{m}-{d}'), },
  { label: '预估成本', prop: 'estimated_cost', formatter: (v) => proxy.$formatNumber(v?.toFixed(2)) },
  { label: '包装结构图', prop: 'costEstimationProductFileList', width: 180, formatter: (v) => v.length > 0 ? '查看' : '-' }
])
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  expectedTime: []
})
function handleReport (row) {
  stepListOpen.value = false
  getProcess({ instanceCode: row.approvalId }).then(res => {
    stepList.value = res.data
    stepListOpen.value = true
  })
}

function getList () {

  const params = { ...queryParams.value }
  if (queryParams.value.expectedTime.length > 0) {
    params.startTime = queryParams.value.expectedTime[0]
    params.endTime = queryParams.value.expectedTime[1]
  }
  listOfProduct(params).then(res => {
    productList.value = res.rows
    total.value = res.total
  })
}

/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  getList()
}

/** 重置按钮操作 */
function resetQuery () {
  proxy.resetForm("queryRef");
  handleQuery();
}

getList()
</script>
