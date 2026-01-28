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
          <el-form-item label="测算日期" prop="expectedTime" style="width: 100%;">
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
    <el-table v-loading="loading" :data="productList" row-key="id" ref="tableRef" height="60vh">
      <el-table-column :label="item.label" align="center" :props="item.props" :fixed="item.fixed"
        v-for="item in visibleTableProps" :key="item.id" :width="item.width" :show-overflow-tooltip="true">
        <template #default="scope">
          <span v-if="item.props === 'def3'">
            <el-button link type="primary" @click="handleReport(scope.row)">
              {{ item.formatter(scope.row[item.props]) }}
            </el-button>
          </span>
          <span v-else-if="item.props === 'def14'">
            <el-button link type="primary" @click="handleClick(scope.row, item.props)"
              v-if="scope.row.def14?.length > 0"> 查看
            </el-button>
            <span v-else>-</span>
          </span>
          <span v-else-if="item.props === 'def19'">
            <div v-if="scope.row.def19 == '是'">
              <el-button link type="primary" @click="handleClick(scope.row, item.props)"
                v-if="userStore.permissions.includes('cost:reportForms:packprice')">
                是
              </el-button>
              <span v-else>是</span>
            </div>
            <span v-else>否</span>
          </span>
          <span v-else-if="item.props === 'def21'">
            <div v-if="scope.row.def21 == '是'">
              <el-button link type="primary" @click="handleClick(scope.row, item.props)"
                v-if="userStore.permissions.includes('cost:reportForms:packprice')">
                是
              </el-button>
              <span v-else>是</span>
            </div>
            <span v-else>否</span>
          </span>
          <span v-else :style="{ color: fixNanhai(scope.row[item.props], item.props) }">
            {{ item.formatter(scope.row[item.props]) }}
          </span>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" :before-close="handleClose" append-to-body draggable
      destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
    <packPriceListVue v-model:packPriceList="packPriceList" v-model:apiName="packPriceList.apiName"
      v-model:queryMaxApi="packPriceList.maxdef1" ref="packPriceListRef">
    </packPriceListVue>
    <stepItem v-model:stepList="stepList" v-model:stepListOpen="stepListOpen"></stepItem>
    <stepNewItem v-model:procInsId="stepprocInsId" v-model:stepListOpen="stepListOpenNew" v-model:title="stepItemTitle">
    </stepNewItem>
  </div>
</template>

<script setup name="EstimationReport">
import viewPackPrice from "../componts/viewPackPrice.vue";
import packPriceListVue from "../componts/packPriceList.vue";
import imgLists from "../componts/imgLists.vue";
import stepItem from "../componts/stepItem.vue";
import stepNewItem from "@/components/StepItem/index.vue";
import { cbReport, getProcess } from "@/api/cost/index.js";
import { parseTime } from "@/utils/ruoyi.js";
import { getMaxdef1, listNoPageInpackprice } from "@/api/cost/inpackprice";
import { getOutMaxdef1, listNoPageOutpackprice } from "@/api/cost/outpackprice";
import useUserStore from '@/store/modules/user'
const userStore = useUserStore()
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');
const stepListOpen = ref(false)
const stepListOpenNew = ref(false)
const stepList = ref([])
const prevListVisible = ref(false)
const prevList = ref([])
const stepprocInsId = ref(null)
const stepItemTitle = ref('成本测算审批流程')
const prevType = ref('view')
const productList = ref([])
const loading = ref(false)
const total = ref(0)
const tableRef = ref(null)
const packPriceList = ref({
  apiName: null,
  open: false,
  id: null,
  title: null,
  maxdef1: null,
})
const costRoles = ['pm_leader', 'product_leader', 'yumi', 'sj_cost_result', 'cost_result', 'admin', 'systemManager'] // 预估成本
const priceRoles = ['pm', 'pm_leader', 'product_leader', 'yumi', 'sj_cost_result', 'cost_result', 'admin', 'systemManager'] // 零售价
const resultRoles = ['product_leader', 'yumi', 'sj_cost_result', 'cost_result', 'admin', 'systemManager'] // 测算结果
const formulaRoles = ['sj_cost_formula', 'cost_formula']  // 配方确认不需要包材图
const formulaUsers = ['pm', 'pm_leader', 'sj_cost_result', 'cost_result', 'sj_cost_formula', 'cost_formula', 'admin', 'systemManager'] // 配方确认
const inpackUsers = ['pm', 'pm_leader', 'sj_cost_result', 'cost_result', 'sj_in_pack_quotation', 'in_pack_quotation', 'admin', 'systemManager'] // 内包材
const outpackUsers = ['pm', 'pm_leader', 'sj_cost_result', 'cost_result', 'cost_out_pack_quotation', 'sj_cost_out_pack_quotation', 'admin', 'systemManager'] //外包材
const hoursUsers = ['pm', 'pm_leader', 'sj_cost_result', 'cost_result', 'sj_cost_production_hours', 'cost_production_hours', 'admin', 'systemManager'] // 工时

const columnList = ref([
  { id: 1, label: '测算日期', props: 'def1', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120, fixed: 'left', visible: true },
  { id: 2, label: '生产企业', props: 'def2', formatter: (v) => subject.value.find(item => item.value == v)?.label, visible: true },
  { id: 3, label: '审批编号', props: 'def3', formatter: (v) => v, width: 120, visible: true },
  { id: 4, label: '产品编码', props: 'def4', formatter: (v) => v, width: 180, visible: true },
  { id: 5, label: '产品名称', props: 'def5', formatter: (v) => v, width: 180, visible: true },
  { id: 6, label: '产品简称', props: 'def6', formatter: (v) => v, width: 180, visible: true },
  { id: 7, label: '规格', props: 'def7', formatter: (v) => v, visible: true },
  { id: 8, label: '计量单位', props: 'def8', formatter: (v) => v, visible: true },
  {
    id: 9, label: '建议零售价', props: 'def9', width: 120, formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: priceRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 40, label: '建议零售价区间', props: 'def40', width: 120, formatter: (v) => v,
    visible: priceRoles.some(role => userStore.roles.includes(role))
  },
  { id: 10, label: '产品级别', props: 'def10', formatter: (v) => v, visible: true },
  { id: 11, label: '主控渠道', props: 'def11', formatter: (v) => v, visible: true },
  { id: 12, label: '预计上市时间', props: 'def12', width: 120, formatter: (v) => parseTime(v, '{y}-{m}-{d}'), visible: true },
  // 新增字段
  {
    id: 46, label: '预估成本总额', props: 'estimatedCostDev', width: 120, formatter: (v) => v,
    visible: costRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 47, label: '预估成本备注', props: 'estimatedCostDevRemark', width: 120, formatter: (v) => v,
    visible: costRoles.some(role => userStore.roles.includes(role))
  },
  // {
  //   id: 13, label: '预估成本', props: 'def13', width: 120, formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
  //   visible: costRoles.some(role => userStore.roles.includes(role))
  // },
  {
    id: 43, label: '预估原料成本占比', props: 'materialCostUpRatio', formatter: (v) => Number(v * 100)?.toFixed(2) + '%',
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 44, label: '预估包材成本占比', props: 'packagingRatio', formatter: (v) => Number(v * 100)?.toFixed(2) + '%',
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 45, label: '预估工费成本占比', props: 'packagingCostUpRatio', formatter: (v) => Number(v * 100)?.toFixed(2) + '%',
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 40, label: '预估原料成本上限', props: 'materialCostUp', formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 41, label: '预估包材成本上限', props: 'packagingCostUp', formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 42, label: '预估工费成本上限', props: 'laborCostUp', formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 14, label: '包装结构图', props: 'def14', width: 100, formatter: (v) => v.length > 0 ? '查看' : '-',
    visible: !formulaRoles.some(role => userStore.roles.includes(role))
  },
  { id: 15, label: '测算场景', props: 'def15', formatter: (v) => scene.value.find(item => item.value == v)?.label, visible: true },
  { id: 16, label: '产品经理', props: 'def16', formatter: (v) => v, visible: true },
  {
    id: 17, label: '配方确认结果', props: 'def17', width: 150, formatter: (v) => v,
    visible: formulaUsers.some(role => userStore.roles.includes(role))
  },
  {
    id: 18, label: '配方维护员', props: 'def18', width: 150, formatter: (v) => v,
    visible: formulaUsers.some(role => userStore.roles.includes(role))
  },
  {
    id: 19, label: '内包材是否报价', props: 'def19', width: 150, formatter: (v) => v,
    visible: inpackUsers.some(role => userStore.roles.includes(role))
  },
  {
    id: 20, label: '内包材采购员', props: 'def20', width: 150, formatter: (v) => v,
    visible: inpackUsers.some(role => userStore.roles.includes(role))
  },
  {
    id: 21, label: '外包材是否报价', props: 'def21', width: 150, formatter: (v) => v,
    visible: outpackUsers.some(role => userStore.roles.includes(role))
  },
  {
    id: 22, label: '外包材采购员', props: 'def22', width: 150, formatter: (v) => v,
    visible: outpackUsers.some(role => userStore.roles.includes(role))
  },
  {
    id: 23, label: '生产工时是否上报', props: 'def23', width: 150, formatter: (v) => v,
    visible: hoursUsers.some(role => userStore.roles.includes(role))
  },
  {
    id: 24, label: '工时上报员', props: 'def24', width: 150, formatter: (v) => v,
    visible: hoursUsers.some(role => userStore.roles.includes(role))
  },
  { id: 25, label: '原料成本', props: 'def25', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 26, label: '包材成本', props: 'def26', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 27, label: '内包材成本', props: 'def27', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 28, label: '外包材成本', props: 'def28', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 29, label: '直接人工', props: 'def29', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 30, label: '制造费用', props: 'def30', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 31, label: '成本合计', props: 'def31', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 32, label: '原料占比', props: 'def32', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 33, label: '包材成本占比', props: 'def33', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 34, label: '直接人工占比', props: 'def34', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 35, label: '制造费用占比', props: 'def35', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 36, label: '原料占零售价比例', props: 'def36', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 37, label: '包材占零售价比例', props: 'def37', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 38, label: '直接材料占零售价比例', props: 'def38', width: 160, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { id: 39, label: '备注', props: 'def39', formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
])
const visibleTableProps = computed(() => {
  return columnList.value.filter(prop => prop.visible);
});

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  version: '1',
  scene: '1',
  expectedTime: []
})

function getList () {
  loading.value = true
  const params = { ...queryParams.value }
  if (queryParams.value.expectedTime.length > 0) {
    params.startTime = queryParams.value.expectedTime[0]
    params.endTime = queryParams.value.expectedTime[1]
  }
  cbReport(params).then(res => {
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
function handleClick (row, prop) {
  if (prop === 'def14') {
    prevListVisible.value = true
    prevList.value = row.def14
  } else {
    packPriceList.value.apiName = prop == 'def19' ? listNoPageInpackprice : listNoPageOutpackprice
    packPriceList.value.maxdef1 = prop == 'def19' ? getMaxdef1 : getOutMaxdef1
    packPriceList.value.open = true;
    packPriceList.value.id = prop == 'def19' ? row.def19_id : row.def21_id
    packPriceList.value.title = prop == 'def19' ? '查看内包材报价' : '查看外包材报价'
    packPriceList.value.info = row
  }
}
function handleClose () {
  prevListVisible.value = false
}
function fixNanhai (val, props) {
  if (props === 'def38') {
    return val ? (val > 5 ? '#f56c6c' : '') : ''
  }
}
const tableHeight = ref(null)
onMounted(() => {
  console.log(tableRef.value.clientHeight);
  tableHeight.value = tableRef.value.clientHeight + 'px'
})
/** 导出按钮操作 */
function handleExport () {
  proxy.download("approval/main/cbReportDown", {
    ...queryParams.value
  }, `成本测算统计报表_${new Date().getTime()}.xlsx`);
}
function handleReport (row) {
  if (row.version != 1) {
    stepListOpen.value = false
    getProcess({ instanceCode: row.approvalId }).then(res => {
      stepList.value = res.data
      stepListOpen.value = true
    })
  } else {
    stepprocInsId.value = row.approvalId
    stepListOpenNew.value = true
    stepItemTitle.value = '成本测算审批流程'
  }
}
getList()
</script>
<style lang="scss" scoped>
.app-container {
  height: 100%;
}
</style>