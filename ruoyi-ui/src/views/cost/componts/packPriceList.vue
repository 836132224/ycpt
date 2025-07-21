<template>
  <div>
    <el-dialog v-model="packPriceList.open" :title="packPriceList.title" width="80%" :before-close="handleClose"
      append-to-body draggable destroy-on-close>
      <div style="max-height: 60vh; overflow-y: auto;overflow-x: hidden;">
        <el-row :gutter="20">
          <el-col :span="4" v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
            <el-button @click="handleAddQuote" type="primary" icon="Plus" style="margin-bottom: 10px;">新增报价</el-button>
          </el-col>
          <p style="font-weight: 600;" v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
            报价背景填写内容：包材工艺或材质等是否最终确认，否则哪项目前未确定</p>
          <el-col :span="4" v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
            <el-button @click="handleExportQuote" type="primary" icon="Plus"
              style="margin-bottom: 10px;">导入报价</el-button>
          </el-col>
        </el-row>
        <div v-for="(quotationValue, key) in quotationList" :key="key">
          <div style="margin: 10px 0;" v-if="packPriceList.title !== '新增内包材报价' && packPriceList.title !== '新增外包材报价'">
            <span> 报价次数：{{ key == 0 ? '默认报价' : key }}</span>
            <span @click="quotationValue.visible = !quotationValue.visible" style="cursor: pointer;margin-left: 20px;">
              {{ quotationValue.visible ? '隐藏' : '展开' }}
            </span>
          </div>
          <div v-show="quotationValue.visible">
            <el-table v-loading="loading" :data="quotationValue.value">
              <el-table-column :label="item.label" align="center" :prop="item.prop" v-for="item in columnList"
                :key="item.prop" show-overflow-tooltip>
                <template #default="scope">
                  <el-input v-model.trim="scope.row[item.prop]" :placeholder="`请输入${item.label}`"
                    v-if="scope.row.isClick" clearable />
                  <span v-else>{{ scope.row[item.prop] }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" class-name="small-padding fixed-width"
                v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
                <template #default="scope">
                  <div v-if="scope.row.isClick">
                    <el-button link type="primary" icon="Plus" @click="saveDetailsBatch(scope.row)">保存</el-button>
                  </div>
                  <div v-if="!scope.row.isClick">
                    <el-button link type="primary" icon="Edit" @click="scope.row.isClick = true">编辑</el-button>
                  </div>
                  <el-button link type="primary" icon="Edit" @click="copyItem(scope.row)">复制</el-button>
                  <el-button link type="primary" icon="Delete"
                    @click="quotationValue.value.splice(scope.$index, 1)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

          </div>
        </div>
      </div>
      <template #footer v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
        <div class="dialog-footer">
          <el-button type="primary" @click="confirmEvent(1)">暂存报价</el-button>
          <el-button type="primary" @click="confirmEvent(2)">提交报价</el-button>
          <el-button @click="cancel">取消报价</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>
<script setup>
const { proxy } = getCurrentInstance();
const emit = defineEmits(['selection-change', 'update', 'delete', 'addQuote', 'export'])
const packPriceList = defineModel('packPriceList', { type: Object, default: () => ({}) });
const apiName = defineModel('apiName', { type: Function, default: () => { } });
const queryMaxApi = defineModel('queryMaxApi', { type: Function, default: () => { } });
const loading = ref(false)
const quotationList = ref({})
const quotationKeys = ref([])
const currKey = ref(null)
const total = ref(0)

const queryParams = ref({
  createTime: null,
  approvalDetailsId: null,
  def2: null,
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
  { label: '包材编码 *', prop: 'materialCode', show: true },
  { label: '包材名称 *', prop: 'materialName', show: true },
  { label: '规格 *', prop: 'specs', show: true },
  { label: '起订量 *', prop: 'minMum', show: true },
  { label: '阶梯量起 *', prop: 'purchasePrice', show: true },
  { label: '阶梯量止 *', prop: 'stepQuantity', show: true },
  { label: '报价 *', prop: 'quotePrice', show: true },
  { label: '报价背景 *', prop: 'quotePriceBackground', show: true },
  { label: '备注', prop: 'remark', show: true }
])
watch(() => [apiName.value, packPriceList.value, queryMaxApi.value], ([newApi, newQuery, newQueryMaxApi], oldVal) => {
  console.log(newQuery);
  if (newApi && newQuery.id && newQueryMaxApi) {
    queryParams.value.approvalDetailsId = newQuery?.id
    quotationList.value = {
      "0": { value: [], visible: true }
    }
    if (newQuery.title == "新增内包材报价") queryParams.value.def2 = 1
    getList(newQuery.title)
    getQuery(newQuery.id)
  }
}, { deep: true, immediate: true })
function handleClose () {
  packPriceList.value.open = false
}

async function getList (type) {
  loading.value = true;
  const response = await apiName.value(queryParams.value)
  let res = {}
  for (let key in response.data) {
    res[key] = {
      value: response.data[key],
      visible: key == Object.keys(response.data).length ? true : false,
    }
  }
  quotationList.value = res
  loading.value = false;
}

function handleAddQuote () {
  quotationList.value[currKey.value == 0 ? 1 : currKey.value].value.push({
    approvalDetailsId: queryParams.value.approvalDetailsId,
    materialCode: null,
    materialName: null,
    specs: null,
    minMum: 0,
    purchasePrice: 0,
    stepQuantity: 0,
    quotePrice: 0,
    quotePriceBackground: null,
    remark: null,
    isClick: true,
  });
}
async function getQuery (approvalDetailsId) {
  const response = await queryMaxApi.value({ approvalDetailsId, })
  currKey.value = response.data
  console.log(currKey.value);
}
function cancel () {
  packPriceList.value.open = false
}

function saveDetailsBatch (row) {
  console.log(row);
  if (row.materialName == null || row.materialName == "") {
    proxy.$message.error('包材名称未填写')
    return
  }
  if (row.specs == null || row.specs == "") {
    proxy.$message.error('规格未填写')
    return
  }
  if (Number(row.minMum) === null || Number(row.minMum) === "") {
    proxy.$message.error('起订量未填写')
    return
  }
  if (Number(row.purchasePrice) === null || Number(row.purchasePrice) === "") {
    proxy.$message.error('阶梯量起未填写')
    return
  }
  if (Number(row.stepQuantity) === null || Number(row.stepQuantity) === "") {
    proxy.$message.error('阶梯量止未填写')
    return
  }
  if (Number(row.quotePrice) === null || Number(row.quotePrice) === "") {
    proxy.$message.error('报价未填写')
    return
  }
  if (row.quotePriceBackground == null || row.quotePriceBackground == "") {
    proxy.$message.error('报价背景未填写')
    return
  }
  const regex = /^(?:\d+(?:\.\d{1,3})?)?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(row.minMum) || !regex.test(row.purchasePrice) || !regex.test(row.quotePrice) || !regex.test(row.stepQuantity)) {
    proxy.$message.error('起订量、报价、阶梯量起、阶梯量止只能输入数字格式，小数保留三位')
    return
  }
  row.isClick = false;

}

function confirmEvent (type) {
  console.log(type);
  const isSubmit = quotationList.value[currKey.value == 0 ? 1 : currKey.value]?.value.every(res => !res.isClick)
  if (!isSubmit || quotationList.value[currKey.value == 0 ? 1 : currKey.value].value.length === 0) {
    proxy.$message.error('请添加并保存所有报价信息')
    return
  }
  let list = []
  list = quotationList.value[currKey.value == 0 ? 1 : currKey.value].value.map(res => {
    return {
      ...res,
      def1: currKey.value == 0 ? 1 : currKey.value,
      def2: type == 1 ? 1 : null
    }
  })
  emit('addQuote', list)
}
function copyItem (row) {
  quotationList.value[currKey.value == 0 ? 1 : currKey.value].value.push({
    approvalDetailsId: queryParams.value.approvalDetailsId,
    materialCode: row.materialCode,
    materialName: row.materialName,
    specs: row.specs,
    minMum: row.minMum,
    purchasePrice: 0,
    stepQuantity: 0,
    quotePrice: 0,
    quotePriceBackground: null,
    remark: null,
    isClick: true,
  });
}
defineExpose({
  getList
})
function handleExportQuote () {
  emit('export')
}
</script>
<style></style>
