<template>
  <div>
    <el-dialog v-model="packPriceList.open" :title="packPriceList.title" width="80%" :before-close="handleClose"
      append-to-body draggable destroy-on-close>
      <div style="max-height: 60vh; overflow-y: auto;overflow-x: hidden;">
        <el-row :gutter="20">
          <el-col :span="4" v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
            <el-button @click="handleAddQuote" type="primary" icon="Plus">新增报价</el-button>
          </el-col>
        </el-row>
        <div v-for="(quotationValue, key) in quotationList" :key="key">
          <div style="margin: 10px 0;" v-if="packPriceList.title !== '新增内包材报价' && packPriceList.title !== '新增外包材报价'">
            <span> 报价次数：{{ key == 0 ? '默认报价' : key }}</span>
            <span @click="changeClick(key)">
            </span>
          </div>
          <!-- @selection-change="handleSelectionChange" -->
          <el-table v-loading="loading" :data="quotationValue">
            <!-- <el-table-column type="selection" width="55" align="center" /> -->
            <el-table-column :label="item.label" align="center" :prop="item.prop" v-for="item in columnList"
              :key="item.prop" show-overflow-tooltip>
              <template #default="scope">
                <el-input v-model.trim="scope.row[item.prop]" :placeholder="`请输入${item.label}`" v-if="scope.row.isClick"
                  clearable />
                <span v-else>{{ scope.row[item.prop] }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
              <template #default="scope">
                <div
                  v-if="scope.row.isClick && (packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价')">
                  <el-button link type="primary" icon="Plus" @click="saveDetailsBatch(scope.row)">保存</el-button>
                </div>
                <div
                  v-if="!scope.row.isClick && (packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价')">
                  <el-button link type="primary" icon="Edit" @click="scope.row.isClick = true">编辑</el-button>

                  <!-- <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                v-hasPermi="['cost:outpackprice:edit']">修改</el-button> -->
                  <!-- <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                v-hasPermi="['cost:outpackprice:remove']">删除</el-button> -->
                </div>
                <el-button link type="primary" icon="Delete" @click="delDetailsBatch(scope.$index)"
                  v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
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
const quotationList = ref({})
const quotationKeys = ref([])
const currKey = ref(null)
const total = ref(0)

const queryParams = ref({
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
  console.log(newQuery, 'sssssssssss');
  if (newApi && newQuery.id) {
    queryParams.value.approvalDetailsId = newQuery?.id
    quotationList.value = {
      "0": []
    }
    getList(newQuery.title)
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
async function getList (type) {
  loading.value = true;
  const response = await apiName.value(queryParams.value)
  quotationKeys.value = Object.keys(response.data).filter(res => res != 0)
  if (type !== '新增内包材报价' && type !== '新增外包材报价') quotationList.value = response.data
  loading.value = false;
}
function handleQuery () {

}
function handleAddQuote () {
  quotationList.value["0"].push({
    approvalDetailsId: queryParams.value.approvalDetailsId,
    materialCode: null,
    materialName: null,
    specs: null,
    minMum: null,
    purchasePrice: null,
    stepQuantity: null,
    quotePrice: null,
    quotePriceBackground: null,
    remark: null,
    isClick: true,
  });
}
function submitForm () {
  const isSubmit = quotationList.value["0"]?.every(res => !res.isClick)
  if (!isSubmit || quotationList.value["0"].length === 0) {
    proxy.$message.error('请添加并保存所有报价信息')
    return
  }
  let list = []
  proxy.$alert('是否开启新的报价', '提示', {
    confirmButtonText: '是',
    cancelButtonText: '否',
    type: 'warning',
    showCancelButton: true,
  }).then(async (res) => {
    currKey.value = quotationKeys.value.length + 1
    list = quotationList.value["0"].map(res => {
      return {
        ...res,
        def1: currKey.value,
      }
    })
    emit('addQuote', list)
  }).catch((err) => {
    console.log(err, 'sss');
    currKey.value = quotationKeys.value.length
    list = quotationList.value["0"].map(res => {
      return {
        ...res,
        def1: currKey.value,
      }
    })
    emit('addQuote', list)
  })
}
function cancel () {
  packPriceList.value.open = false
}
function delDetailsBatch (index) {
  console.log(index);
  quotationList.value.splice(index, 1);
}
function saveDetailsBatch (row) {
  if (row.materialName && row.specs && row.minMum && row.purchasePrice && row.quotePriceBackground) {
    const regex = /^(?:\d+(?:\.\d{1,3})?)?$/; // 正则表达式，匹配整数或两位小数
    if (!regex.test(row.minMum) || !regex.test(row.purchasePrice) || !regex.test(row.quotePrice) || !regex.test(row.stepQuantity)) {
      proxy.$message.error('起订量、采购报价、报价、阶梯量只能输入数字格式，小数保留三位')
      return
    }
    row.isClick = false;
  } else {
    proxy.$message.error('请完善报价信息')
  }
}
defineExpose({
  getList
})
</script>
<style></style>
