<template>
  <div>
    <el-dialog v-model="packPriceList.open" :title="packPriceList.title" width="80%" :before-close="handleClose"
      append-to-body draggable destroy-on-close :close-on-click-modal="false">
      <p v-hasPermi="['cost:packprice:submit', 'cost:packprice:sure']">
        <span style="font-weight: 600;color: #ff4b4b;text-align: right; background: #fef3b7;padding:3px 10px;">
          内外包材成本上限
          {{ (Number(packPriceList.info?.packagingCostUp || 0).toFixed(2)) }} 元
        </span>
      </p>
      <div style="max-height: 60vh;min-height: 20vh; overflow-y: auto;overflow-x: hidden;">
        <el-row :gutter="20">
          <el-col :span="1.5" v-if="packPriceList.title?.includes('新增')">
            <el-button @click="handleAddQuote" type="primary" icon="Plus"
              v-hasPermi="['cost:packprice:submit']">新增报价</el-button>
          </el-col>
          <el-col :span="1.5" v-if="packPriceList.title?.includes('新增')">
            <el-button @click="handleExportQuote" type="primary" icon="Plus"
              v-hasPermi="['cost:packprice:submit']">导入报价</el-button>
          </el-col>
          <el-col :span="1.5" v-if="packPriceList.title?.includes('新增')">
            <el-button @click="handleCopyQuote" type="primary" icon="Plus"
              v-hasPermi="['cost:packprice:submit']">复用上次报价</el-button>
          </el-col>
        </el-row>
        <p style="font-weight: 600;text-align: right;" v-if="packPriceList.title?.includes('新增')">
          报价背景填写内容：产品包材的工艺及材质等是否已最终确认？如未确认，需列明未确认的包材种类及具体事项。
        </p>

        <div v-if="packPriceList.title?.includes('查看')">
          <div v-for="item in keyList">
            <span> 第{{ quotationList[item]?.value[0]?.def1 }}次报价</span>
            <span style="margin:0 20px;"> 报价时间：{{ quotationList[item]?.value[0]?.createTime }}</span>
            <span> 报价总价合计：{{ proxy.$formatNumber(Number(quotationList[item]?.value[0]?.def5).toFixed(2)) }}</span>
          </div>
        </div>
        <div v-for="(quotationValue, key) in quotationList" :key="key">
          <div style="margin: 10px 0;display: flex;align-items: center;" v-if="packPriceList.title?.includes('查看')">
            <div>第{{ key == 0 ? '默认报价' : key }}次报价</div>
            <el-button link type="primary" @click="quotationValue.visible = !quotationValue.visible"
              style="margin-left: 20px;">
              {{ quotationValue.visible ? '隐藏' : '展开' }}
            </el-button>
          </div>
          <div v-show="quotationValue.visible">
            <el-row :gutter="20">
              <el-col :span="packPriceList.title?.includes('新增') ? 24 : 20">
                <el-table v-loading="loading" :data="quotationValue.value"
                  @selection-change="rows => handleSelectionChange(rows, key)" row-key="id" border>
                  <el-table-column type="selection" width="55" v-if="packPriceList.title?.includes('查看')" />
                  <el-table-column :label="item.label" align="center" :prop="item.prop" v-for="item in columnList"
                    :key="item.prop" show-overflow-tooltip>
                    <template #default="scope">
                      <div v-if="scope.row.isClick">
                        <el-select v-model.trim="scope.row[item.prop]" filterable remote reserve-keyword
                          :remote-method="remoteMethod" :loading="codeLoading" placeholder="请选择包材编码" clearable
                          v-if="item.prop == 'materialCode'" @change="changeCode(scope.row[item.prop], scope.$index)"
                          allow-create default-first-option>
                          <el-option v-for="dict in codeList" :key="dict.materialCode" :label="dict.materialCode"
                            :value="dict.materialCode"></el-option>
                        </el-select>
                        <el-input v-model.trim="scope.row[item.prop]" :placeholder="`请输入${item.label}`" clearable
                          v-if="item.prop !== 'def3' && item.prop !== 'materialCode'" maxlength="300" />
                        <el-select v-model.trim="scope.row[item.prop]" placeholder="请选择计量单位" clearable
                          v-if="item.prop === 'def3'">
                          <el-option v-for="dict in baseUnitList" :key="dict.value" :label="dict.label"
                            :value="dict.value"></el-option>
                        </el-select>
                      </div>
                      <span v-else>{{ item.formatter(scope.row[item.prop]) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" align="center" class-name="small-padding fixed-width"
                    v-if="packPriceList.title?.includes('新增')">
                    <template #default="scope">
                      <el-button link type="primary" icon="Edit" @click="scope.row.isClick = true">编辑</el-button>
                      <el-button link type="primary" icon="Edit" @click="copyItem(scope.row)">复制</el-button>
                      <el-button link type="primary" icon="Delete"
                        @click="quotationValue.value.splice(scope.$index, 1)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-col>
              <el-col :span="4" v-if="packPriceList.title?.includes('查看')">
                {{ "第" + key + "次报价选中包材总价合计: " + quotationValue.totalPrice?.toFixed(4) }}
              </el-col>
            </el-row>
          </div>
        </div>
      </div>
      <template #footer v-if="packPriceList.title?.includes('新增')">
        <div class="dialog-footer">
          <el-button type="primary" @click="confirmEvent(1)" v-hasPermi="['cost:packprice:submit']">提交报价</el-button>
          <el-button type="primary" @click="confirmEvent(2)" v-if="currKey != 0"
            v-hasPermi="['cost:packprice:sure']">确认报价</el-button>
          <el-button @click="cancel">取消报价</el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body draggable destroy-on-close>
      <el-upload ref="uploadRef" :limit="1" accept=".xlsx, .xls" :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport + '&approvalDetailsId=' + packPriceList.id"
        :disabled="upload.isUploading" :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess"
        :auto-upload="false" drag :on-error="handleError">
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>

            <el-link type="primary" :underline="false" style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate">下载模板</el-link>

          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm" :loading="uploadLoading">确 定</el-button>
          <el-button @click="upload.open = false" :loading="uploadLoading">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { getBipDW, getMaterialList } from '@/api/cost/index'
import { getToken } from "@/utils/auth";
const { proxy } = getCurrentInstance();
const emit = defineEmits(['selection-change', 'update', 'delete', 'addQuote'])
const packPriceList = defineModel('packPriceList', { type: Object, default: () => ({ title: '', visible: false }) });
const apiName = defineModel('apiName', { type: Function, default: () => { } });
const queryMaxApi = defineModel('queryMaxApi', { type: Function, default: () => { } });
console.log(packPriceList.value, 'info');

const loading = ref(false)
const quotationList = ref({})
const currKey = ref(null)
const queryKey = ref(null)
const regex = /^(?:\d+(?:\.\d{1,2})?)$/
const regexPrice = /^(?:\d+(?:\.\d{1,4})?)$/
const baseUnitList = ref([])
const keyList = ref([])
const codeList = ref([])
const multipleTableRef = ref(null)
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
const upload = ref({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: ''
});
const uploadLoading = ref(false)
const columnList = ref([
  { label: '包材编码', prop: 'materialCode', show: true, formatter: (v) => v },
  { label: '包材名称 *', prop: 'materialName', show: true, formatter: (v) => v },
  { label: '规格 *', prop: 'specs', show: true, formatter: (v) => v },
  { label: '计量单位 *', prop: 'def3', show: true, formatter: (v) => v },
  { label: '起订量 *', prop: 'minMum', show: true, formatter: (v) => v },
  { label: '阶梯量起 *', prop: 'purchasePrice', show: true, formatter: (v) => v },
  { label: '阶梯量止 *', prop: 'stepQuantity', show: true, formatter: (v) => v },
  { label: '报价 *', prop: 'quotePrice', show: true, formatter: (v) => Number(v || 0)?.toFixed(4) },
  { label: '报价背景 *', prop: 'quotePriceBackground', show: true, formatter: (v) => v },
  // { label: '备注', prop: 'remark', show: true }
])
watch(() => [apiName.value, packPriceList.value, queryMaxApi.value], ([newApi, newQuery, newQueryMaxApi], oldVal) => {
  console.log(packPriceList.value);

  if (newApi && newQuery.id) {
    queryParams.value.approvalDetailsId = newQuery?.id
    quotationList.value = {
      "1": { value: [], visible: true, totalPrice: 0 },
    }
    if (newQuery.title == "新增内包材报价" || newQuery.title == "新增外包材报价") {
      console.log('add');
      queryParams.value.def2 = 1
    } else {
      console.log('view');
      queryParams.value.def2 = null
    }
    if (newQueryMaxApi) {
      getQuery(newQuery.id)
    }
    getList()
    if (newQuery.title.includes('内包材')) {
      upload.value.url = import.meta.env.VITE_APP_BASE_API + "/cost/inpackprice/importData"
    } else {
      upload.value.url = import.meta.env.VITE_APP_BASE_API + "/cost/outpackprice/importData"
    }
  }
}, { deep: true, immediate: true })
function handleClose () {
  try {
    packPriceList.value.open = false
  } catch (err) {
    console.log(err);
  }
}
const validateRege = (val) => {
  return regex.test(val)
}
const validatePrice = (val) => {
  return regexPrice.test(val)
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
      "1": { value: [], visible: true, totalPrice: 0 }
    }
    loading.value = false;
    return
  }
  if (Object.keys(response.data).length == 1) {
    queryKey.value = Object.keys(response.data)[0]
  }
  keyList.value = Object.keys(response.data)?.reverse()
  let res = {}
  for (let key in response.data) {
    response.data[key].forEach(item => item.isClick = false)
    res[key] = {
      value: response.data[key],
      visible: key === Object.keys(response.data)[Object.keys(response.data).length - 1] ? true : false,
      totalPrice: 0,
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
  if (!validatePrice(row.quotePrice)) {
    proxy.$message.error('报价只能填写数字，小数保留四位')
    return false
  }
  return true
}
function confirmEvent (type) {
  try {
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
  upload.value.title = packPriceList.value.title?.includes('内包材') ? "导入内包材报价" : "导入外包材报价";
  upload.value.open = true;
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
function handleSelectionChange (selection, key) {
  quotationList.value[key].totalPrice = selection?.reduce((pre, cur) => {
    return pre + cur.quotePrice
  }, 0) || 0
}
const codeLoading = ref(false)
function remoteMethod (val) {
  if (val != '' && val.length > 3) {
    codeLoading.value = true
    getMaterialList({ materialCode: val }).then(res => {
      codeList.value = res.data
      codeLoading.value = false
    })
  }
}
function changeCode (val, index) {
  const obj = codeList.value.find(res => res.materialCode == val)
  if (obj) {
    quotationList.value[queryKey.value].value[index].materialName = obj.materialName
    quotationList.value[queryKey.value].value[index].specs = obj.materialSpec
    quotationList.value[queryKey.value].value[index].def3 = obj.materialUnit
    return
  }
  quotationList.value[queryKey.value].value[index].materialName = null
  quotationList.value[queryKey.value].value[index].specs = null
  quotationList.value[queryKey.value].value[index].def3 = null
}
async function handleCopyQuote () {
  const { data } = await apiName.value({ approvalDetailsId: queryParams.value.approvalDetailsId, def1: currKey.value })
  console.log(data[currKey.value]);
  if (!data[currKey.value]) {
    proxy.$message.error('请先新增报价')
    return
  }
  const combinedArray = quotationList.value[queryKey.value].value.concat(data[currKey.value]);
  const seen = new Map();
  const result = [];
  for (const item of combinedArray) {
    const key = `${item.quotePrice}_${item.materialCode}`;
    if (!seen.has(key)) {
      seen.set(key, true);
      result.push(item);
    }
  }
  quotationList.value[queryKey.value].value = result
}
/** 提交上传文件 */
function submitFileForm () {
  proxy.$refs["uploadRef"].submit();
};

/**文件上传中处理 */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.value.isUploading = true;
  uploadLoading.value = true;
};

/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  upload.value.open = false;
  upload.value.isUploading = false;
  uploadLoading.value = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", { dangerouslyUseHTMLString: true });
  getList();
};
function handleError (error, uploadFile, uploadFiles) {
  console.log("文件上传失败：", error, uploadFile, uploadFiles);
  upload.value.isUploading = false;
  uploadLoading.value = false;
}
/** 模版下载 */
function importTemplate () {
  proxy.download(packPriceList.value.title?.includes('内包材') ? 'cost/inpackprice/importTemplate' : 'cost/outpackprice/importTemplate', {
    ...queryParams.value
  }, `${packPriceList.value.title?.includes('内包材') ? '内包材' : '外包材'}报价信息模版_${new Date().getTime()}.xlsx`)
}
getBipDWList()
</script>
<style></style>
