<template>
  <div>
    <el-dialog v-model="packPriceList.open" title="查看包材报价列表" width="80%" :before-close="handleClose" append-to-body
      draggable destroy-on-close>
      <el-row :gutter="20">
        <el-col :span="4">
          <el-button @click="handleAddQuote" type="primary" icon="Plus">新增报价</el-button>
        </el-col>
        <el-col :span="6">
          <el-form :model="queryParams" :inline="true" label-width="68px">
            <el-form-item label="报价次数" prop="stepQuantity" style="width: 100%;">
              <el-select v-model="queryParams.stepQuantity" placeholder="请选择报价次数" clearable @change="handleQuery">
                <el-option v-for="dict in quotationoptions" :key="dict.value" :label="dict.label" :value="dict.value" />
              </el-select>
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
      <el-table v-loading="loading" :data="quotationList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column :label="item.label" align="center" :prop="item.prop" v-for="item in columnList"
          :key="item.prop" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
              v-hasPermi="['cost:outpackprice:edit']">修改</el-button>
            <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
              v-hasPermi="['cost:outpackprice:remove']">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">提交报价</el-button>
          <el-button @click="cancel">取消报价</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>
<script setup>
const { proxy } = getCurrentInstance();
const emit = defineEmits(['selection-change', 'update', 'delete', 'addQuote'])
const packPriceList = defineModel('packPriceList', { type: Object, default: () => ({}) });
const apiName = defineModel('apiName', { type: Function, default: () => { } });
const loading = ref(false)
const quotationList = ref([])
const total = ref(0)

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  createTime: null,
  approvalDetailsId: null,
  materialCode: null,
  materialName: null,
  specs: null,
  minMum: null,
  purchasePrice: null,
  stepQuantity: null,
  quotePrice: null,
  quotePriceBackground: null,
  remark: null,
})

const columnList = ref([
  { label: '包材编码', prop: 'materialCode', show: true },
  { label: '包材名称', prop: 'materialName', show: true },
  { label: '规格', prop: 'specs', show: true },
  { label: '起订量', prop: 'minMum', show: true },
  { label: '采购报价', prop: 'purchasePrice', show: true },
  { label: '阶梯量', prop: 'stepQuantity', show: true },
  { label: '报价', prop: 'quotePrice', show: true },
  { label: '报价背景', prop: 'quotePriceBackground', show: true },
  { label: '备注', prop: 'remark', show: true }
])
const quotationoptions = ref([
  { label: '全部', value: '0' },
  { label: '审批通过', value: '1' },
  { label: '审批拒绝', value: '2' },
  { label: '审批中', value: '3' },
])

watch(() => [apiName.value, packPriceList.value], ([newApi, newQuery], oldVal) => {
  if (newApi && newQuery.id) {
    queryParams.value.approvalDetailsId = BigInt(newQuery?.id);
    getList()
  }
}, { deep: true, immediate: true })
function handleClose () {
  packPriceList.value.open = false
}

function handleSelectionChange (selection) {

}
function handleUpdate (row) {
  emit('update', row)
}
function handleDelete (row) {
  emit('delete', row)
}
async function getList () {
  loading.value = true;
  const response = await apiName.value(queryParams.value)
  quotationList.value = response.rows;
  total.value = response.total;
  loading.value = false;
}
function handleQuery () {

}
function handleAddQuote () {
  emit('addQuote')
}
function submitForm () {
  proxy.$alert('是否提交全部报价？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    packPriceList.value.open = false
  })
}
function cancel () {
  packPriceList.value.open = false
}
defineExpose({
  getList
})
</script>
<style></style>
