<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="108px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品简称" prop="def6" style="width: 100%;">
            <el-input v-model.trim="queryParams.def6" placeholder="请输入产品简称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品名称" prop="productName" style="width: 100%;">
            <el-input v-model.trim="queryParams.productName" placeholder="请输入产品名称" clearable
              @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="审批编号" prop="def3" style="width: 100%;">
            <el-input v-model.trim="queryParams.def3" placeholder="请输入审批编号" clearable @keyup.enter="handleQuery" />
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
    <el-table v-loading="loading" :data="productList" row-key="id" ref="tableRef" max-height="60vh"
      @current-change="handleCurrentChange" highlight-current-row border>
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
                v-if="!userStore.permissions.includes('cost:reportForms:packprice')">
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
    <viewPackPrice v-model:packPriceList="packPriceList" v-model:apiName="packPriceList.apiName" ref="packPriceListRef">
    </viewPackPrice>
    <stepItem v-model:stepList="stepList" v-model:stepListOpen="stepListOpen"></stepItem>
    <stepNewItem v-model:procInsId="stepprocInsId" v-model:stepListOpen="stepListOpenNew" v-model:title="stepItemTitle">
    </stepNewItem>
  </div>
</template>

<script setup>
import viewPackPrice from "../componts/viewPackPrice.vue";
import stepNewItem from "@/components/StepItem/index.vue";
import stepItem from "../componts/stepItem.vue";
import imgLists from "../componts/imgLists.vue";
import { cbReport, getProcess } from "@/api/cost/index.js";
import { parseTime } from "@/utils/ruoyi.js";
import { listNoPageInpackprice } from "@/api/cost/inpackprice";
import { listNoPageOutpackprice } from "@/api/cost/outpackprice";
import useUserStore from '@/store/modules/user'
import { watch } from "vue";
const userStore = useUserStore()
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');
const emit = defineEmits(['current-change'])
const parentId = defineModel('parentId', { type: String, default: null });
const prevListVisible = ref(false)
const prevList = ref([])
const prevType = ref('view')
const productList = ref([])
const loading = ref(false)
const total = ref(0)
const tableRef = ref(null)
const stepListOpen = ref(false)
const stepListOpenNew = ref(false)
const stepprocInsId = ref(null)
const stepItemTitle = ref('成本测算审批流程')
const stepList = ref([])
const packPriceList = ref({
  apiName: null,
  open: false,
  id: null,
  title: null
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
  { label: '审批编号', props: 'def3', formatter: (v) => v, width: 120, visible: true },
  { label: '测算提交时间', props: 'def1', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120, visible: true },
  // {  label: '生产企业', props: 'def2', formatter: (v) => subject.value.find(item => item.value == v)?.label, visible: true },
  // { label: '产品编码', props: 'def4', formatter: (v) => v, width: 180, visible: true },
  { label: '产品名称', props: 'def5', formatter: (v) => v, width: 180, visible: true },
  { label: '产品简称', props: 'def6', formatter: (v) => v, width: 180, visible: true },
  { label: '规格', props: 'def7', formatter: (v) => v, visible: true },
  { label: '计量单位', props: 'def8', formatter: (v) => v, visible: true },
  {
    label: '建议零售价', props: 'def9', width: 120, formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: priceRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '建议零售价区间', props: 'def40', width: 120, formatter: (v) => v,
    visible: priceRoles.some(role => userStore.roles.includes(role))
  },
  { label: '产品级别', props: 'def10', formatter: (v) => v, visible: true },
  { label: '预计上市时间', props: 'def12', width: 120, formatter: (v) => parseTime(v, '{y}-{m}-{d}'), visible: true },
  { label: '主控渠道', props: 'def11', formatter: (v) => v, visible: true },
  {
    label: '预估成本(开发阶段)', props: 'estimatedCostDev', width: 120, formatter: (v) => v,
    visible: costRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '预估成本备注', props: 'estimatedCostDevRemark', width: 120, formatter: (v) => v,
    visible: costRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '预估成本', props: 'def13', width: 120, formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: costRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '原材料成本占比', props: 'expensenRatio', formatter: (v) => Number(v * 100)?.toFixed(2) + '%',
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '包材成本占比', props: 'packagingRatio', formatter: (v) => Number(v * 100)?.toFixed(2) + '%',
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '工费成本占比', props: 'laborRatio', formatter: (v) => Number(v * 100)?.toFixed(2) + '%',
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '原材料成本上限', props: 'expensenValue', formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '包材成本上限', props: 'packagingValue', formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  {
    label: '工费成本上限', props: 'laborValue', formatter: (v) => proxy.$formatNumber(Number(v)?.toFixed(2)),
    visible: resultRoles.some(role => userStore.roles.includes(role))
  },
  // {
  //   label: '包装结构图', props: 'def14', width: 100, formatter: (v) => v.length > 0 ? '查看' : '-',
  //   visible: !formulaRoles.some(role => userStore.roles.includes(role))
  // },
  // {  label: '测算场景', props: 'def15', formatter: (v) => scene.value.find(item => item.value == v)?.label, visible: true },
  // {  label: '产品PM', props: 'def16', formatter: (v) => v, visible: true },
  {
    label: '配方确认结果', props: 'def17', width: 150, formatter: (v) => v,
    visible: formulaUsers.some(role => userStore.roles.includes(role))
  },
  {
    label: '配方维护员', props: 'def18', width: 150, formatter: (v) => v,
    visible: formulaUsers.some(role => userStore.roles.includes(role))
  },
  {
    label: '内包材是否报价', props: 'def19', width: 150, formatter: (v) => v,
    visible: inpackUsers.some(role => userStore.roles.includes(role))
  },
  {
    label: '内包材采购员', props: 'def20', width: 150, formatter: (v) => v,
    visible: inpackUsers.some(role => userStore.roles.includes(role))
  },
  {
    label: '外包材是否报价', props: 'def21', width: 150, formatter: (v) => v,
    visible: outpackUsers.some(role => userStore.roles.includes(role))
  },
  {
    label: '外包材采购员', props: 'def22', width: 150, formatter: (v) => v,
    visible: outpackUsers.some(role => userStore.roles.includes(role))
  },
  {
    label: '生产工时是否上报', props: 'def23', width: 150, formatter: (v) => v,
    visible: hoursUsers.some(role => userStore.roles.includes(role))
  },
  {
    label: '工时上报员', props: 'def24', width: 150, formatter: (v) => v,
    visible: hoursUsers.some(role => userStore.roles.includes(role))
  },
  { label: '原料成本', props: 'def25', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '包材成本', props: 'def26', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '内包材成本', props: 'def27', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '外包材成本', props: 'def28', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '直接人工', props: 'def29', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '制造费用', props: 'def30', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '成本合计', props: 'def31', width: 150, formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '原料占比', props: 'def32', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '包材成本占比', props: 'def33', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '直接人工占比', props: 'def34', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '制造费用占比', props: 'def35', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '原料占零售价比例', props: 'def36', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '包材占零售价比例', props: 'def37', width: 150, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '直接材料占零售价比例', props: 'def38', width: 160, formatter: (v) => v ? (v?.toFixed(2)) + '%' : '', visible: resultRoles.some(role => userStore.roles.includes(role)) },
  { label: '备注', props: 'def39', formatter: (v) => v, visible: resultRoles.some(role => userStore.roles.includes(role)) },
])
const visibleTableProps = computed(() => {
  return columnList.value.filter(prop => prop.visible);
});

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
})
watch(() => parentId.value, (newVal, oldVal) => {
  if (newVal || oldVal) {
    console.log(newVal, oldVal);

    queryParams.value.productIdLink = newVal
    loading.value = false
    return
    getList()
  }
}, { deep: true, immediate: true })
function getList () {
  loading.value = true
  cbReport(queryParams.value).then(res => {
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
    packPriceList.value.open = true
    packPriceList.value.id = prop == 'def19' ? row.def19_id : row.def21_id
    packPriceList.value.title = '查看包材报价'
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
function handleCurrentChange (val) {
  emit('current-change', val)
}
function handleReport (row) {
  console.log(row);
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