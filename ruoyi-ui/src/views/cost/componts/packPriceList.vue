<template>
  <div>
    <el-dialog v-model="packPriceList.open" :title="packPriceList.title" width="80%" :before-close="handleClose"
      append-to-body draggable destroy-on-close>
      <div style="max-height: 60vh; overflow-y: auto;overflow-x: hidden;">
        <el-row :gutter="20">
          <el-col :span="1.5" v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
            <el-button @click="handleAddQuote" type="primary" icon="Plus">新增报价</el-button>
          </el-col>
          <el-col :span="1.5" v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
            <el-button @click="handleExportQuote" type="primary" icon="Plus">导入报价</el-button>
          </el-col>
        </el-row>
        <p style="font-weight: 600;text-align: right;"
          v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
          报价背景填写内容：包材工艺或材质等是否最终确认，否则哪项目前未确定</p>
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
                  <div v-if="scope.row.isClick">
                    <el-input v-model.trim="scope.row[item.prop]" :placeholder="`请输入${item.label}`" clearable
                      v-if="item.prop !== 'def3'" />
                    <el-select v-model.trim="scope.row[item.prop]" placeholder="请选择计量单位" clearable
                      v-if="item.prop === 'def3'">
                      <el-option v-for="dict in baseUnitList" :key="dict.value" :label="dict.label"
                        :value="dict.value"></el-option>
                    </el-select>
                  </div>
                  <span v-else>{{ scope.row[item.prop] }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" class-name="small-padding fixed-width"
                v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
                <template #default="scope">
                  <el-button link type="primary" icon="Edit" @click="scope.row.isClick = true">编辑</el-button>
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
          <el-button type="primary" @click="confirmEvent(1)">提交报价</el-button>
          <el-button type="primary" @click="confirmEvent(2)">确认报价</el-button>
          <el-button @click="cancel">取消报价</el-button>
        </div>
      </template>
      <template #footer v-else>
        <div class="dialog-footer">
          <el-button type="primary" @click="toadd">新增报价</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>
<script setup>
import { getBipDW } from '@/api/cost/index'
const { proxy } = getCurrentInstance();
const emit = defineEmits(['selection-change', 'update', 'delete', 'addQuote', 'export', 'toadd'])
const packPriceList = defineModel('packPriceList', { type: Object, default: () => ({}) });
const apiName = defineModel('apiName', { type: Function, default: () => { } });
const queryMaxApi = defineModel('queryMaxApi', { type: Function, default: () => { } });
const isTrue = defineModel('isTrue', { type: Boolean, default: true });

const loading = ref(false)
const quotationList = ref({})
const currKey = ref(null)
const queryKey = ref(null)
const regex = /^(?:\d+(?:\.\d{1,2})?)$/
const baseUnitList = ref([])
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
  { label: '包材编码', prop: 'materialCode', show: true },
  { label: '包材名称 *', prop: 'materialName', show: true },
  { label: '规格 *', prop: 'specs', show: true },
  { label: '计量单位 *', prop: 'def3', show: true },
  { label: '起订量 *', prop: 'minMum', show: true },
  { label: '阶梯量起 *', prop: 'purchasePrice', show: true },
  { label: '阶梯量止 *', prop: 'stepQuantity', show: true },
  { label: '报价 *', prop: 'quotePrice', show: true },
  { label: '报价背景 *', prop: 'quotePriceBackground', show: true },
  // { label: '备注', prop: 'remark', show: true }
])
watch(() => [apiName.value, packPriceList.value, queryMaxApi.value], ([newApi, newQuery, newQueryMaxApi], oldVal) => {
  if (newApi && newQuery.id && newQueryMaxApi) {
    queryParams.value.approvalDetailsId = newQuery?.id
    quotationList.value = {
      "1": { value: [], visible: true }
    }
    if (newQuery.title == "新增内包材报价" || newQuery.title == "新增外包材报价") {
      console.log('add');
      queryParams.value.def2 = 1
    } else {
      console.log('view');
      queryParams.value.def2 = null
    }
    getQuery(newQuery.id)
    getList()
  }
}, { deep: true, immediate: true })
function handleClose () {
  packPriceList.value.open = false
}
const validateRege = (val) => {
  return regex.test(val)
}
const validateVal = (val) => {
  return val === null || val === ""
}
async function getList () {
  loading.value = true;
  const response = await apiName.value(queryParams.value)
  if (Object.keys(response.data).length == 0) {
    queryKey.value = 1
    quotationList.value = {
      "1": { value: [], visible: true }
    }
    loading.value = false;
    return
  }
  if (Object.keys(response.data).length == 1) {
    queryKey.value = Object.keys(response.data)[0]
  }
  let res = {}
  for (let key in response.data) {
    response.data[key].forEach(item => item.isClick = false)
    res[key] = {
      value: response.data[key],
      visible: key === Object.keys(response.data)[Object.keys(response.data).length - 1] ? true : false,
    }
  }
  quotationList.value = res
  loading.value = false;
}

function handleAddQuote () {
  quotationList.value[queryKey.value].value.push({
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
    def3: null,
    isClick: true,
  });
}
async function getQuery (approvalDetailsId) {
  const response = await queryMaxApi.value({ approvalDetailsId, })
  currKey.value = response.data
}
function cancel () {
  packPriceList.value.open = false
}

async function saveDetailsBatch (row) {
  const res = validateRow(row)
  if (res) row.isClick = false;
}

function validateRow (row) {
  if (validateVal(row.materialName)) {
    proxy.$message.error('包材名称未填写')
    return false
  }
  if (validateVal(row.specs)) {
    proxy.$message.error('规格未填写')
    return false
  }
  if (validateVal(row.def3)) {
    proxy.$message.error('计量单位未填写')
    return false
  }
  if (validateVal(row.quotePriceBackground)) {
    proxy.$message.error('报价背景未填写')
    return false
  }
  if (!validateRege(row.minMum)) {
    proxy.$message.error('起订量只能填写数字，小数保留两位')
    return false
  }
  if (!validateRege(row.purchasePrice)) {
    proxy.$message.error('阶梯量起只能填写数字，小数保留两位')
    return false
  }
  if (!validateRege(row.stepQuantity)) {
    proxy.$message.error('阶梯量止只能填写数字，小数保留两位')
    return false
  }
  if (!validateRege(row.quotePrice)) {
    proxy.$message.error('报价只能填写数字，小数保留两位')
    return false
  }
  return true
}
function confirmEvent (type) {
  try {
    console.log(quotationList.value, currKey.value == 0 ? 1 : currKey.value);
    if (quotationList.value[queryKey.value].value.length === 0) {
      proxy.$message.error('请添加报价信息')
      return
    }
    const isSubmit = quotationList.value[queryKey.value]?.value.every(res => !res.isClick)
    if (!isSubmit) {
      const data = quotationList.value[queryKey.value]?.value.every(row => validateRow(row))
      if (!data) {
        return
      }
    }
    let list = []
    list = quotationList.value[queryKey.value].value.map(res => {
      return {
        ...res,
        def1: currKey.value + 1,
        def2: type == 1 ? 1 : null
      }
    })
    emit('addQuote', list)
  } catch (error) {
    console.log(error);
  }
}
function copyItem (row) {
  quotationList.value[queryKey.value].value.push({
    approvalDetailsId: queryParams.value.approvalDetailsId,
    materialCode: row.materialCode,
    materialName: row.materialName,
    specs: row.specs,
    def3: row.def3,
    minMum: row.minMum,
    purchasePrice: 0,
    stepQuantity: 0,
    quotePrice: 0,
    quotePriceBackground: row.quotePriceBackground,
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
function toadd () {
  emit('toadd')
}
async function getBipDWList () {
  const res = await getBipDW()
  baseUnitList.value = res.data.map(res => {
    return {
      label: res.name,
      value: res.name
    }
  })
}
getBipDWList()
</script>
<style></style>
