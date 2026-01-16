<template>
  <div>
    <el-table v-loading="loading" :data="productList" @selection-change="handleSelectionChange" row-key="id"
      ref="tableRef" :height="height" border>
      <el-table-column type="selection" width="55" align="center" :reserve-selection="true" />
      <el-table-column :label="item.label" align="center" :prop="item.prop" :fixed="item.fixed"
        v-for="item in filteredColumns" :key="item.prop" :width="item.width">
        <template #default="scope">
          <span v-if="item.prop == 'costEstimationProductFileList'">
            <el-button link type="primary" @click="handleClick(scope.row)"
              v-if="scope.row.costEstimationProductFileList?.length > 0"> 查看 </el-button>
            <span v-else>-</span>
          </span>
          <div v-else-if="item.prop == 'parentId'">
            <el-button link type="primary" @click="handleHistory(scope.row)">查看</el-button>
            <!-- <span v-if="scope.row[item.prop] == 0 || scope.row[item.prop] == null">-</span> -->
          </div>
          <span v-else>{{ item.formatter(scope.row[item.prop]) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="110" fixed="right">
        <template #default="scope">
          <div v-if="scope.row.approveStatus == 0">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
              v-hasPermi="['cost:product:edit']">修改</el-button>
            <el-button link type="primary" icon="Plus" @click="handleCopy(scope.row)"
              v-hasPermi="['cost:product:edit']">复用</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getProductList" />
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" :before-close="handleClose" append-to-body draggable
      destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
    <el-dialog title="历史测算链接关联列表" v-model="open" width="90%" append-to-body draggable destroy-on-close
      @close="open = false">
      <viewProduct ref="reportFormsRef" v-model:parentId="parentId" />
    </el-dialog>
  </div>
</template>
<script setup>
import imgLists from "./imgLists.vue";
import viewProduct from "./viewProduct.vue";
import useUserStore from '@/store/modules/user'
const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');
const isDelete = defineModel('isDelete', { type: Boolean, default: true });
const apiName = defineModel('apiName', { type: Function, default: () => { } });
const height = defineModel('height', { type: String, default: '50vh' });
const queryParamsInfo = defineModel('queryParamsInfo', { type: Object, default: () => { } });
const loading = ref(true)
const productList = ref([])
const prevListVisible = ref(false)
const prevList = ref([])
const prevType = ref('view')
const total = ref(0)
const open = ref(false)
const parentId = ref(null)
const tableRef = ref(null)
const year = new Date().getFullYear();
const month = String(new Date().getMonth() + 1).padStart(2, '0');
const day = String(new Date().getDate()).padStart(2, '0');
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  createTimeStart: `${year}-${month}-${day} 00:00:00`,
  approvalId: null,
  orderByColumn: 'cost_estimation_product.create_time',
  isAsc: 'desc'
})
const columnList = ref([
  { label: '产品名称', prop: 'productName', fixed: 'left', formatter: (v) => v, width: 180, },
  { label: '生产企业', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
  { label: '产品编码', prop: 'productCode', formatter: (v) => v },
  { label: '产品简称', prop: 'productShotName', formatter: (v) => v },
  { label: '规格', prop: 'specs', formatter: (v) => v },
  { label: '计量单位', prop: 'baseUnit', formatter: (v) => v },
  { label: '建议零售价', prop: 'msrp', width: 180, formatter: (v) => proxy.$formatNumber(v?.toFixed(2)) },
  { label: '建议零售价区间', prop: 'msrpRange', width: 120, formatter: (v) => v },
  { label: '产品等级', prop: 'productGrade', formatter: (v) => v },
  { label: '主控渠道', prop: 'mainControlChannel', formatter: (v) => v },
  { label: '预计C端销售折扣率', prop: 'estimatedCendSalesDiscountRate', width: 180, formatter: (v) => Number(v || 0).toFixed(2) + '%' },
  { label: '预计上市时间', prop: 'expectedTime', width: 180, formatter: (v) => v },
  { label: '预估成本', prop: 'estimatedCost', formatter: (v) => proxy.$formatNumber(v?.toFixed(2)) },
  { label: '包装结构图', prop: 'costEstimationProductFileList', width: 180, formatter: (v) => v?.length > 0 ? '有' : '无' },
  { label: '需求场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label, width: 160 },
  { label: '历史测算链接', prop: 'parentId', formatter: (v) => v || '', width: 160 },
  // { label: '预估成本(开发阶段)', prop: 'estimatedCostDev', formatter: (v) => v || '-', width: 160 },
  { label: '备注', prop: 'remark', formatter: (v) => v || '-', width: 160 },
  { label: '创建时间', prop: 'createTime', width: 150, formatter: (v) => v },
])

const filteredColumns = computed(() => {
  return columnList.value.filter(col => {
    const hasPermission = userStore.permissions.includes(`disable:CostEstimationProduct:${col.prop}`) || userStore.permissions.includes(`disable:CostEstimationApprovalDetails:${col.prop}`);
    return !hasPermission
  })
});
watch(() => apiName.value, (newApi, oldVal) => {
  if (newApi) {
    console.log(newApi, queryParamsInfo.value, 'sss');
    if (queryParamsInfo.value) {
      queryParams.value = queryParamsInfo.value
    }
    getProductList()
  }
}, { deep: true, immediate: true })
function getQueryParams (val) {
  queryParams.value = val
  getProductList()
}
async function getProductList () {
  loading.value = true;
  const response = await apiName.value(queryParams.value)
  productList.value = response.rows || response.data;
  total.value = response.total || 0;
  loading.value = false;
}
const emit = defineEmits(['selection-change', 'handleUpdate', 'handleCopy']);
function handleSelectionChange (selection) {
  emit('selection-change', selection);
}
function handleClick (row) {
  prevListVisible.value = true
  prevList.value = row.costEstimationProductFileList
}
function handleHistory (row) {
  open.value = true
  parentId.value = row.id
}
function handleClose () {
  prevListVisible.value = false
}
function handleUpdate (row) {
  emit('handleUpdate', row)
}

function handleCopy (row) {
  emit('handleCopy', row)
}
// getProductList()
function cleartable () {
  tableRef.value.clearSelection()
}
defineExpose({
  getProductList,
  cleartable,
  getQueryParams
})
</script>
<style></style>
