<template>
  <div>
    <el-table v-loading="loading" :data="productList" @selection-change="handleSelectionChange" row-key="id"
      ref="tableRef" height="54vh">
      <el-table-column type="selection" width="55" align="center" :reserve-selection="true" />
      <el-table-column :label="item.label" align="center" :prop="item.prop" :fixed="item.fixed" show-overflow-tooltip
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
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="110" fixed="right">
        <template #default="scope">
          <div v-if="scope.row.approveStatus == 0">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
              v-hasPermi="['cost:product:edit']">修改</el-button>
            <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
              v-hasPermi="['cost:product:remove']">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getProductList" />
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" width="80%" :before-close="handleClose" append-to-body
      draggable destroy-on-close>
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
  </div>
</template>
<script setup>
import { delProduct } from "@/api/cost/product";
import imgLists from "./imgLists.vue";
const ids = ref([])
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');
const queryParams = defineModel('queryParams', { type: Object, default: () => ({}) });
const isDelete = defineModel('isDelete', { type: Boolean, default: true });
const apiName = defineModel('apiName', { type: Function, default: () => { } });

const loading = ref(true)
const productList = ref([])
const prevListVisible = ref(false)
const prevList = ref([])
const prevType = ref('view')
const total = ref(0)
const tableRef = ref(null)
const columnList = ref([
  { label: '产品名称', prop: 'productName', fixed: 'left', formatter: (v) => v },
  { label: '主体', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
  { label: '产品简称', prop: 'productShotName', formatter: (v) => v },
  { label: '产品编码', prop: 'productCode', formatter: (v) => v },
  { label: '规格', prop: 'specs', formatter: (v) => v },
  { label: '建议零售价', prop: 'msrp', width: 180, formatter: (v) => v?.toFixed(3) },
  { label: '产品等级', prop: 'productGrade', formatter: (v) => v },
  { label: '主控渠道', prop: 'mainControlChannel', formatter: (v) => v },
  { label: '预计上市时间', prop: 'expectedTime', width: 180, formatter: (v) => v },
  { label: '预估成本', prop: 'estimatedCost', formatter: (v) => v?.toFixed(3) },
  { label: '测算场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label },
  { label: '包装结构图', prop: 'costEstimationProductFileList', width: 180, formatter: (v) => v.length > 0 ? '有' : '无' }
])
watch(() => [queryParams.value, apiName.value], ([newVal, newApi], oldVal) => {
  console.log(newVal, 'sss');
  if (newVal || newApi) {
    getProductList()
  }
}, { deep: true, immediate: true })
async function getProductList () {
  loading.value = true;
  const response = await apiName.value(queryParams.value)
  productList.value = response.rows || response.data;
  total.value = response.total || 0;
  loading.value = false;
}
const emit = defineEmits(['selection-change', 'handleUpdate']);
function handleSelectionChange (selection) {
  emit('selection-change', selection);
}
function handleClick (row) {
  prevListVisible.value = true
  prevList.value = row.costEstimationProductFileList
}
function handleClose () {
  prevListVisible.value = false
}
function handleUpdate (row) {
  emit('handleUpdate', row)
}
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除此条产品的数据项？').then(function () {
    return delProduct(_ids);
  }).then(() => {
    getProductList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}
// getProductList()
function cleartable () {
  tableRef.value.clearSelection()
}
defineExpose({
  getProductList,
  cleartable
})
</script>
<style></style>
