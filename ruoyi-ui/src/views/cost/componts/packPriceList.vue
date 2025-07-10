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
                  <el-button link type="primary" icon="Delete"
                    @click="quotationValue.value.splice(scope.$index, 1)">删除</el-button>
                </template>
              </el-table-column>
              <el-table-column label="操作" align="center" class-name="small-padding fixed-width"
                v-if="key == quotationKeys.length">
                <template #default="scope">
                  <!-- <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                    v-hasPermi="['cost:outpackprice:edit']">修改</el-button> -->
                  <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                    v-hasPermi="['cost:inpackprice:remove']">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
      <template #footer v-if="packPriceList.title === '新增内包材报价' || packPriceList.title === '新增外包材报价'">
        <div class="dialog-footer">
          <el-popconfirm confirm-button-text="是" cancel-button-text="否" title="是否添加一次新的报价?" @confirm="confirmEvent"
            @cancel="cancelEvent">
            <template #reference>
              <el-button type="primary">提交报价</el-button>
            </template>
          </el-popconfirm>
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
      "0": { value: [], visible: true }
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
  quotationKeys.value = Object.keys(response.data)
  if (quotationKeys.value.length === 0) {
    quotationList.value = {
      "0": { value: [], visible: true }
    }
    loading.value = false;
    return
  }
  if (type !== '新增内包材报价' && type !== '新增外包材报价') {
    let res = {}
    for (let key in response.data) {
      res[key] = {
        value: response.data[key],
        visible: key == Object.keys(response.data).length ? true : false,
      }
    }
    quotationList.value = res
  }
  loading.value = false;
}
function handleQuery () {

}
function handleAddQuote () {
  quotationList.value["0"].value.push({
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

function cancel () {
  packPriceList.value.open = false
}
function delDetailsBatch (index) {
  quotationList.value["0"].value.splice(index, 1);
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
function changeClick (key, status) {
  console.log(key);
  // const table = document.getElementById(`table_${key}`)
  // table.style.display = status
  quotationList.value[key].visible = !quotationList.value[key].visible
}
function confirmEvent () {
  const isSubmit = quotationList.value["0"]?.value.every(res => !res.isClick)
  if (!isSubmit || quotationList.value["0"].value.length === 0) {
    proxy.$message.error('请添加并保存所有报价信息')
    return
  }
  let list = []
  if (quotationKeys.value.length === 0) {
    list = quotationList.value["0"].value.map(res => {
      return {
        ...res,
        def1: 1,
      }
    })
    emit('addQuote', list)
    return
  }
  currKey.value = quotationKeys.value.length + 1
  list = quotationList.value["0"].value.map(res => {
    return {
      ...res,
      def1: currKey.value,
    }
  })
  emit('addQuote', list)
}
function cancelEvent () {
  const isSubmit = quotationList.value["0"]?.value.every(res => !res.isClick)
  if (!isSubmit || quotationList.value["0"].value.length === 0) {
    proxy.$message.error('请添加并保存所有报价信息')
    return
  }
  let list = []
  if (quotationKeys.value.length === 0) {
    list = quotationList.value["0"].value.map(res => {
      return {
        ...res,
        def1: 1,
      }
    })
    emit('addQuote', list)
    return
  }
  currKey.value = quotationKeys.value.length
  list = quotationList.value["0"].value.map(res => {
    return {
      ...res,
      def1: currKey.value,
    }
  })
  emit('addQuote', list)
}
defineExpose({
  getList
})
</script>
<style></style>
