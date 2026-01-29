<template>
  <div>
    <el-switch v-model="isTrue" active-text="全部展开" inactive-text="全部收起" @change="changeExpandAll" />
    <el-table v-loading="loading" v-if="refreshTable" :data="mainList" @selection-change="handleSelectionChange"
      row-key="id" ref="tableRef" :expand-row-keys="isExpandAll">
      <el-table-column type="selection" width="55" align="center" :reserve-selection="true" />
      <el-table-column type="expand">
        <template #default="props">
          <el-table
            :data="props.row.costEstimationProductList && props.row.costEstimationProductList?.length > 0 ? props.row.costEstimationProductList : props.row.costEstimationApprovalDetailsList"
            :border="true" :span-method="objectSpanMethod" border>
            <el-table-column :label="item.label" align="center" :prop="item.prop" :fixed="item.fixed"
              show-overflow-tooltip v-for="item in filteredColumns" :key="item.prop" :width="item.width">
              <template #default="scope">
                <span v-if="item.prop == 'costEstimationProductFileList'">
                  <el-button link type="primary" @click="handleClick(scope.row)"
                    v-if="scope.row.costEstimationProductFileList?.length > 0"> 查看 </el-button>
                  <span v-else>-</span>
                </span>
                <div v-else-if="item.prop == 'parentId'">
                  <el-button link type="primary" @click="handleHistory(scope.row)">查看</el-button>
                </div>
                <span v-else>
                  {{ item.formatter(scope.row[item.prop]) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="产品经理" align="center" width="120">
              <template #default="scope">
                {{ props.row?.params?.userName }}
              </template>
            </el-table-column>
            <slot name="productItem"></slot>

            <el-table-column v-if="!isApproval && (props.row.approvalStatus == 0)" label="提交状态" align="center"
              fixed="right">
              <template #default="innerScope">
                <div v-if="props.row.def2 == 1">
                  <el-button link type="primary" @click="handleSubmission(innerScope.row, props.row)"
                    v-if="innerScope.row.def3 ? JSON.parse(innerScope.row.def3)?.approvalStatus == 0 : false"
                    v-hasPermi="['approval:main:pass']">
                    提交
                  </el-button>
                  <span v-if="innerScope.row.def3 ? JSON.parse(innerScope.row.def3).approvalStatus == 1 : false">
                    {{ approvalStatusMap(innerScope.row.def3) }}
                  </span>
                </div>
                <div v-else></div>
              </template>
            </el-table-column>
            <el-table-column v-if="$slots.productColumn" label="操作" align="center" fixed="right" width="120">
              <template #default="innerScope">
                <slot name="productColumn" :outerRow="props.row" :innerRow="innerScope.row"></slot>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </el-table-column>
      <el-table-column :label="item.label" :prop="item.prop" align="center" show-overflow-tooltip
        v-for="item in tableColumn" :key="item.prop">
        <template #default="scope">
          <span :style="{ color: item.fontCol ? item.fontCol(scope.row[item.prop]) : '' }">
            {{ item.formatter(scope.row[item.prop]) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="查看流程进度" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleReport(scope.row)"
            v-if="scope.row.hasSecond != 1 && scope.row.approvalStatus != 4">查看流程</el-button>
        </template>
      </el-table-column>
      <el-table-column label="是否待办" align="center">
        <template #default="scope">
          <el-tag type="warning" v-if="scope.row.flag == 0">待办</el-tag>
          <!-- <el-tag type="warning" v-if="scope.row.flag == 1">已办</el-tag> -->
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" fixed="right">
        <template #default="scope">
          <div v-if="isEdit">
          </div>
          <slot name="tableColumn" :outerRow="scope.row" v-if="$slots.tableColumn"></slot>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" :before-close="handleClose" append-to-body draggable
      destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
    <stepItem v-model:procInsId="stepprocInsId" v-model:stepListOpen="stepListOpen" v-model:title="stepItemTitle">
    </stepItem>
    <!-- <stepItemOld v-model:procInsId="stepprocInsId" v-model:stepListOpen="stepListOpen" v-model:title="stepItemTitle">
    </stepItemOld> -->
    <stepItemOld v-model:stepList="stepNewList" v-model:stepListOpen="stepListNewOpen"></stepItemOld>
    <el-dialog title="历史测算链接" v-model="open" width="90%" append-to-body draggable destroy-on-close
      @close="open = false">
      <viewProduct ref="reportFormsRef" v-model:parentId="parentId" />
    </el-dialog>
  </div>
</template>
<script setup>
import { watch } from "vue";
import imgLists from "../componts/imgLists.vue";
import viewProduct from "./viewProduct.vue";
import stepItemOld from "../componts/stepItem.vue";
import stepItem from "@/components/StepItem/index.vue";
import { cbReport, getProcess } from "@/api/cost/index.js";
import { parseTime } from "@/utils/ruoyi.js";
import useUserStore from '@/store/modules/user'
const userStore = useUserStore();
const queryParams = defineModel('queryParams', { type: Object, default: () => ({}) });
const isEdit = defineModel('isEdit', { type: Boolean, default: false });
const isApproval = defineModel('isApproval', { type: Boolean, default: false });
const apiName = defineModel('apiName', { type: Function, default: () => { } });

const emit = defineEmits(['selection-change', 'copy', 'delete', 'revoke', 'submission']);
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');
const open = ref(false)
const stepItemTitle = ref('')
const parentId = ref('')
const prevListVisible = ref(false)
const prevList = ref([])
const prevType = ref('view')
const mainList = ref([]);
const loading = ref(true);
const isExpandAll = ref([])
const isTrue = ref(false)
const refreshTable = ref(true)
const total = ref(0)
const tableRef = ref(null)
const stepList = ref([])
const stepListOpen = ref(false)
const stepprocInsId = ref('')
const stepNewList = ref([])
const stepListNewOpen = ref(false)
// 0:已提交未审批可以撤回,1:审批中不可撤回,2:已通过3:审批驳回
const approvalStatusList = ref([
  { label: '审批中', value: '0', color: '#409EFF' },
  { label: '审批中', value: '1', color: '#409EFF' },
  { label: '已通过', value: '2', color: '#67c23a' },
  { label: '已驳回', value: '3', color: '#f56c6c' },
  { label: '已撤销', value: '4', color: '#909399' },
])
const approvalList = ref([
  { label: '待提交', value: '0' },
  { label: '已提交', value: '1' },
])
const columnList = ref([
  // { label: '测算日期', prop: 'createTime', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120 },
  { label: '生产企业', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
  { label: '产品编码', prop: 'productCode', formatter: (v) => v, width: 200 },
  { label: '产品名称', prop: 'productName', formatter: (v) => v, width: 200 },
  { label: '产品简称', prop: 'productShotName', formatter: (v) => v, width: 200 },
  { label: '规格', prop: 'specs', formatter: (v) => v },
  { label: '计量单位', prop: 'baseUnit', formatter: (v) => v },
  { label: '建议零售价', prop: 'msrp', width: 120, formatter: (v) => proxy.$formatNumber(v?.toFixed(2)) },
  { label: '建议零售价区间', prop: 'msrpRange', width: 120, formatter: (v) => v },
  { label: '产品级别', prop: 'productGrade', formatter: (v) => v },
  { label: '主控渠道', prop: 'mainControlChannel', formatter: (v) => v },
  { label: '预计C端销售折扣率', prop: 'estimatedCendSalesDiscountRate', width: 180, formatter: (v) => Number(v * 100 || 0).toFixed(2) + '%' },
  { label: '预计上市时间', prop: 'expectedTime', width: 120, formatter: (v) => parseTime(v, '{y}-{m}-{d}'), },
  { label: '预估成本总额', prop: 'estimatedCost', formatter: (v) => proxy.$formatNumber(v?.toFixed(2)), width: 120 },
  { label: '包装结构图', prop: 'costEstimationProductFileList', width: 100, formatter: (v) => v.length > 0 ? '查看' : '-' },
  { label: '需求场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label, width: 160 },
  { label: '历史测算链接', prop: 'parentId', formatter: (v) => v || '', width: 100 },
])
const tableColumn = ref([
  { label: '测算日期', prop: 'createTime', formatter: (v) => parseTime(v, '{y}-{m}-{d}') },
  { label: '审批编号', prop: 'approvalNo', formatter: (v) => v },
  { label: '是否首次测算', prop: 'hasSecond', formatter: (v) => v == 1 ? '否' : '是' },
  {
    label: '审批状态', prop: 'approvalStatus', formatter: (v) => approvalStatusList.value.find(item => item.value == v)?.label,
    fontCol: (v) => approvalStatusList.value.find(item => item.value == v)?.color
  },
])
function approvalStatusMap (val) {
  return approvalList.value.find(item => item.value == JSON.parse(val).approvalStatus)?.label
}
function changeExpandAll () {
  refreshTable.value = false
  if (isTrue.value) isExpandAll.value = mainList.value.map(res => res.id)
  else isExpandAll.value = []
  nextTick(() => {
    refreshTable.value = true;
  });
}
watch(() => queryParams.value, (newVal) => {
  if (newVal?.params && newVal?.params?.approvalNode != 5) {
    if (newVal?.params?.approvalNode == 1) {
      columnList.value = [
        // { label: '测算日期', prop: 'createTime', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120 },
        { label: '生产企业', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
        { label: '产品编码', prop: 'productCode', formatter: (v) => v, width: 200 },
        { label: '产品名称', prop: 'productName', formatter: (v) => v, width: 200 },
        { label: '产品简称', prop: 'productShotName', formatter: (v) => v, width: 200 },
        { label: '规格', prop: 'specs', formatter: (v) => v },
        { label: '计量单位', prop: 'baseUnit', formatter: (v) => v },
        { label: '产品级别', prop: 'productGrade', formatter: (v) => v },
        { label: '主控渠道', prop: 'mainControlChannel', formatter: (v) => v },
        { label: '预计C端销售折扣率', prop: 'estimatedCendSalesDiscountRate', width: 180, formatter: (v) => Number(v * 100 || 0).toFixed(2) + '%' },
        { label: '预计上市时间', prop: 'expectedTime', width: 120, formatter: (v) => parseTime(v, '{y}-{m}-{d}'), },
        { label: '需求场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label, width: 160 },
        { label: '历史测算链接', prop: 'parentId', formatter: (v) => v || '', width: 100 },
      ]
      return
    }
    columnList.value = [
      // { label: '测算日期', prop: 'createTime', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120 },
      { label: '生产企业', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
      { label: '产品编码', prop: 'productCode', formatter: (v) => v, width: 200 },
      { label: '产品名称', prop: 'productName', formatter: (v) => v, width: 200 },
      { label: '产品简称', prop: 'productShotName', formatter: (v) => v, width: 200 },
      { label: '规格', prop: 'specs', formatter: (v) => v },
      { label: '计量单位', prop: 'baseUnit', formatter: (v) => v },
      { label: '产品级别', prop: 'productGrade', formatter: (v) => v },
      { label: '主控渠道', prop: 'mainControlChannel', formatter: (v) => v },
      { label: '预计C端销售折扣率', prop: 'estimatedCendSalesDiscountRate', width: 180, formatter: (v) => Number(v * 100 || 0).toFixed(2) + '%' },
      { label: '预计上市时间', prop: 'expectedTime', width: 120, formatter: (v) => parseTime(v, '{y}-{m}-{d}'), },
      { label: '包装结构图', prop: 'costEstimationProductFileList', width: 100, formatter: (v) => v.length > 0 ? '查看' : '-' },
      { label: '需求场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label, width: 160 },
      { label: '历史测算链接', prop: 'parentId', formatter: (v) => v, width: 110 },
      { label: '产品备注', prop: 'remark', formatter: (v) => v, width: 160 },
      { label: '预估成本总额', prop: 'estimatedCost', formatter: (v) => v, width: 160 },
      // { label: '预估成本备注', prop: 'estimatedCostDevRemark', formatter: (v) => v, width: 160 },
    ]
  }
}, { immediate: true, deep: true })


const filteredColumns = computed(() => {
  return columnList.value.filter(col => {
    const hasPermission = userStore.permissions.includes(`disable:CostEstimationProduct:${col.prop}`) || userStore.permissions.includes(`disable:CostEstimationApprovalDetails:${col.prop}`);
    return !hasPermission
  })
});
async function getList () {
  loading.value = true;
  console.log(queryParams.value, 'query');
  apiName.value(queryParams.value).then(response => {
    mainList.value = response.rows;
    // if (!isEdit.value) calcSpans()
    isExpandAll.value[0] = mainList.value[0]?.id
    total.value = response.total;
    loading.value = false;
  }).catch(err => {
    console.log(err)
    loading.value = false;
  })
}
function handleSelectionChange (selection) {
  emit('selection-change', selection);
}
function handleCopy (row) {
  emit('copy', row);
}
function handleRevoke (row) {
  emit('revoke', row);
}
function handleDelete (row) {
  emit('delete', row);
}
function handleSubmission (row, outerRow) {
  emit('submission', row, outerRow)
}
function cleartable () {
  tableRef.value.clearSelection()
}
function handleClick (row) {
  prevListVisible.value = true
  prevList.value = row.costEstimationProductFileList
}
function handleClose () {
  prevListVisible.value = false
}
function handleReport (row) {
  stepListOpen.value = false
  stepListNewOpen.value = false
  if (row.version != 1) {
    stepListNewOpen.value = false
    getProcess({ instanceCode: row.approvalId }).then(res => {
      stepNewList.value = res.data
      stepListNewOpen.value = true
    })
  } else {
    stepprocInsId.value = row.approvalId
    stepListOpen.value = true
    stepItemTitle.value = '成本测算审批流程'
  }


}
function handleHistory (row) {
  open.value = true
  parentId.value = row.id
}
const objectSpanMethod = ({ row, column, rowIndex, columnIndex }) => {
  if (column.label === '提交状态') {
    if (rowIndex % row.def4 === 0) {
      return { rowspan: Number(row.def4), colspan: 1 };
    } else {
      return { rowspan: 0, colspan: 0 };
    }
  }
  // 其他列保持正常
  return { rowspan: 1, colspan: 1 };
}
getList()
defineExpose({
  getList,
  cleartable
})
</script>