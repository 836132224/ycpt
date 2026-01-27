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
          <el-form-item label="测算提交时间" prop="expectedTime" style="width: 100%;">
            <el-date-picker v-model="queryParams.expectedTime" type="datetimerange" range-separator="-"
              start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="生产企业" prop="subject" style="width: 100%;">
            <el-select v-model="queryParams.subject" placeholder="请选择生产企业" clearable>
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
    <el-button type="warning" plain icon="Download" @click="handleExport">导出</el-button>
    <el-table v-loading="loading" :data="productList" row-key="id" ref="tableRef" max-height="65vh"
      style="margin-top: 10px;">
      <el-table-column :label="item.label" align="center" :prop="item.prop" :fixed="item.fixed"
        v-for="item in visibleTableProps" :key="item.prop" :width="item.width" :show-overflow-tooltip="true">
        <template #default="scope">
          <span v-if="item.prop !== 'fileList'">{{ item.formatter(scope.row[item.prop]) }}</span>
          <span v-else>
            <el-button link type="primary" @click="handleClick(scope.row)" v-if="scope.row.fileList?.length > 0"> 查看
            </el-button>
            <span v-else>-</span>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="handleStep(scope.row)">查看流程</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" style="float: right;" />

    <!-- <stepItem v-model:stepList="stepList" v-model:stepListOpen="stepListOpen"></stepItem> -->
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" :before-close="handleClose" append-to-body draggable
      destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
    <stepNewItem v-model:procInsId="stepprocInsId" v-model:stepListOpen="stepListOpen" v-model:title="stepItemTitle">
    </stepNewItem>
  </div>
</template>

<script setup name="MaterialReport">
import stepItem from "../componts/stepItem.vue";
import imgLists from "../componts/imgLists.vue";
import stepNewItem from "@/components/StepItem/index.vue";
import { getProcess, listOfProduct } from "@/api/cost/index.js";
import { parseTime } from "@/utils/ruoyi.js";
import useUserStore from '@/store/modules/user'
const userStore = useUserStore()

const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');

const stepList = ref([])
const prevListVisible = ref(false)
const prevList = ref([])
const prevType = ref('view')
const productList = ref([])
const stepListOpen = ref(false)
const stepprocInsId = ref('')
const stepItemTitle = ref('')
const loading = ref(false)
const total = ref(0)
const tableRef = ref(null)
const priceRoles = ['pm', 'pm_leader', 'product_leader', 'yumi', 'sj_cost_result', 'cost_result', 'admin', 'systemManager']
const columnList = ref([
  { label: '审批编号', prop: 'mainApprovalNo', formatter: (v) => v, width: 120, fixed: 'left', visible: true },
  { label: '测算提交时间', prop: 'createTimeMain', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120, visible: true },
  { label: '生产企业', prop: 'SUBJECT', formatter: (v) => subject.value.find(item => item.value == v)?.label, visible: true },
  { label: '产品编码', prop: 'productCode', formatter: (v) => v, width: 180, visible: true },
  { label: '产品名称', prop: 'productName', formatter: (v) => v, width: 180, visible: true },
  { label: '产品简称', prop: 'productShotName', formatter: (v) => v, width: 180, visible: true },
  { label: '规格', prop: 'specs', formatter: (v) => v, visible: true },
  { label: '计量单位', prop: 'baseUnit', formatter: (v) => v, visible: true },
  {
    label: '建议零售价', prop: 'msrp', width: 120, formatter: (v) => proxy.$formatNumber(v?.toFixed(2)),
    visible: priceRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '建议零售价区间', prop: 'msrpRange', width: 120, formatter: (v) => v,
    visible: priceRoles.some(role => userStore.roles.includes(role))
  },
  { label: '产品级别', prop: 'productGrade', width: 150, formatter: (v) => v, visible: true },
  { label: '主控渠道', prop: 'mainControlChannel', width: 150, formatter: (v) => v, visible: true },
  { label: '预计上市时间', prop: 'expectedTime', width: 120, formatter: (v) => parseTime(v, '{y}-{m}-{d}'), visible: true },
  { label: '包装结构图', prop: 'fileList', width: 100, formatter: (v) => v.length > 0 ? '查看' : '-', visible: true },
  { label: '测算场景', prop: 'scene', width: 150, formatter: (v) => scene.value.find(item => item.value == v)?.label, visible: true },
  { label: '产品经理', prop: 'createByMainName', width: 150, formatter: (v) => v, visible: true },
  { label: '包材分类', prop: 'type', formatter: (v) => v, visible: true },
  { label: '包材编码', prop: 'materialCode', width: 120, formatter: (v) => v, visible: true },
  { label: '包材名称', prop: 'materialName', width: 200, formatter: (v) => v, visible: true },
  { label: '包材规格', prop: 'materialSpecs', formatter: (v) => v, visible: true },
  { label: '包材计量单位', prop: 'def3', width: 120, formatter: (v) => v, visible: true },
  { label: '起订量', prop: 'minMum', width: 120, formatter: (v) => v, visible: true },
  { label: '阶梯量起', prop: 'purchasePrice', width: 120, formatter: (v) => v, visible: true },
  { label: '阶梯量止', prop: 'stepQuantity', width: 120, formatter: (v) => v, visible: true },
  { label: '报价', prop: 'quotePrice', formatter: (v) => proxy.$formatNumber(v?.toFixed(2)), visible: true },
  { label: '报价背景', prop: 'quotePriceBackground', formatter: (v) => v, width: 120, visible: true },
  { label: '报价时间', prop: 'flowUpdateTime', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120, visible: true },
])
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  version: '1',
  expectedTime: []
})
const visibleTableProps = computed(() => {
  return columnList.value.filter(prop => prop.visible);
});
function handleStep (row) {
  stepprocInsId.value = row.approvalId
  stepListOpen.value = true
  stepItemTitle.value = '成本测算审批流程'
}

function getList () {
  loading.value = true
  const params = { ...queryParams.value }
  if (queryParams.value.expectedTime.length > 0) {
    params.startTime = queryParams.value.expectedTime[0]
    params.endTime = queryParams.value.expectedTime[1]
  }
  listOfProduct(params).then(res => {
    productList.value = res.rows
    total.value = res.total
    loading.value = false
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
function handleClick (row) {
  prevListVisible.value = true
  prevList.value = row.fileList
}
function handleClose () {
  prevListVisible.value = false
}
/** 导出按钮操作 */
function handleExport () {
  proxy.download("approval/main/listOfProductDown", {
    ...queryParams.value
  }, `包材报价统计报表_${new Date().getTime()}.xlsx`);
}
getList()
</script>
<style lang="scss" scoped>
.pagination {
  width: calc(100vw - 60px);
  margin: 0 30px;
  padding: 0 30px;
  padding-bottom: 20px;
  position: fixed;
  left: 0;
  bottom: 0;
  background-color: #fff;
  z-index: 999;
}
</style>
