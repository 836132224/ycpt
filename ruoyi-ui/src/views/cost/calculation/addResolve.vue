<template>
  <div class="app-container">
    <div
      :style="{ display: 'flex', flexDirection: 'column', maxHeight: (route.query.type != 'addproduct' && route.query.type != 'editproduct' && route.query.type != 'copyproduct') ? '30vh' : '70vh' }">
      <el-form ref="productRef" :model="form" :rules="rules" label-width="145px"
        style="flex: 1;overflow-y: auto;overflow-x: hidden;">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="测算场景" prop="scene">
              <el-select v-model.trim="form.scene" placeholder="请选择测算场景" clearable>
                <el-option v-for="dict in scene" :key="dict.value" :label="dict.label" :value="dict.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="产品名称" prop="productName">
              <el-tooltip class="box-item" effect="customized" content="请填写产品注册或备案标准名称" placement="top">
                <el-input v-model.trim="form.productName" placeholder="请输入产品名称" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="产品简称" prop="productShotName">
              <el-tooltip class="box-item" effect="customized" content="填写内部约定俗成或市场推广使用的产品简称（例如：胶原棒2.0，大水膜）,非必填"
                placement="top">
                <el-input v-model.trim="form.productShotName" placeholder="请输入产品简称" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="产品编码" prop="productCode">
              <el-input v-model.trim="form.productCode" placeholder="请输入产品的标准69码" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="规格" prop="specs">
              <el-tooltip class="box-item" effect="customized"
                content="请清晰、准确地描述产品规格。<strong>一个产品仅限填写一种规格，如需填写多种规格，请继续添加产品。</strong>格式范例：50g/瓶/盒，25g*5片/盒，（650mg+20ml）*7片/盒"
                placement="top" raw-content>
                <el-input v-model.trim="form.specs" placeholder="请输入规格" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="计量单位" prop="baseUnit">
              <el-tooltip class="box-item" effect="customized" content="请按产品的最终包装形态选择，如：盒/片/杯/瓶/支/套/桶等" placement="top">
                <el-select v-model="form.baseUnit" filterable remote allow-create default-first-option
                  :reserve-keyword="false" placeholder="请选择计量单位" :remote-method="getBipDWList" clearable>
                  <el-option v-for="item in baseUnitList" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
                <!-- <el-select v-model.trim="form.baseUnit" placeholder="请选择计量单位" clearable>
                  <el-option v-for="dict in baseUnitList" :key="dict.value" :label="dict.label"
                    :value="dict.value"></el-option>
                </el-select> -->
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="6" v-if="form.scene != '2'">
            <el-form-item label="建议零售价" prop="msrp">
              <el-tooltip class="box-item" effect="customized" content="如有确定的官方零售价，请填写该价格；如无，则填写最接近的预估零售价。"
                placement="top">
                <el-input v-model.trim="form.msrp" type="number" placeholder="请输入建议零售价" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="6" v-if="form.scene == '2'">
            <el-form-item label="零售价区间" prop="msrpRange">
              <el-tooltip class="box-item" effect="customized" content="仅在无法确定建议零售价时填写。格式范例：650-700元" placement="top">
                <el-input v-model.trim="form.msrpRange" placeholder="请输入建议零售价区间" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="产品等级" prop="productGrade">
              <el-tooltip class="box-item" effect="customized" content="根据内部评定标准，选择产品等级：S/A/B" placement="top">
                <el-input v-model.trim="form.productGrade" placeholder="请输入产品等级" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="主控渠道" prop="mainControlChannel">
              <el-tooltip class="box-item" effect="customized"
                content="填写该产品核心销售的渠道名称（例如：电商/CSKA/OTC/院线/问壹声/新零售/启原/巨悠/境外）" placement="top">
                <el-input v-model.trim="form.mainControlChannel" placeholder="请输入主控渠道" clearable />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="6" v-if="form.scene == '2'">
            <el-form-item label="预计C端销售折扣率" prop="def2">
              <el-input v-model.trim="form.def2" placeholder="请输入预计C端销售折扣率" clearable type="number" :min="0" :max="100"
                @input="form.def2 = form.def2 > 100 ? 100 : form.def2 < 0 ? 0 : form.def2">
                <template #append>
                  <span>%</span>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="预计上市时间" prop="expectedTime">
              <el-date-picker clearable v-model="form.expectedTime" type="date" value-format="YYYY-MM-DD"
                placeholder="请选择最为可行的产品上市销售日期" style="width: 100%">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="生产企业" prop="subject">
              <el-select v-model.trim="form.subject" placeholder="请选择生产企业" clearable>
                <el-option v-for="dict in subject" :key="dict.value" :label="dict.label"
                  :value="dict.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>


          <el-col :span="6">
            <el-form-item label="历史测算链接" prop="parentId">
              <div style="display: flex;align-items: center;">
                <el-input v-model.trim="form.parentId" clearable style="width: 240px;margin-right: 20px;" disabled />
                <el-tooltip class="box-item" effect="customized" content="请仔细选择同SKU测算链接，若选错，影响后续成本测算，存在测算流程被退回风险，须谨慎选择！"
                  placement="top">
                  <el-button type="primary" @click="openLink">历史测算链接</el-button>
                </el-tooltip>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="产品备注" prop="remark">
              <el-input v-model.trim="form.remark" type="textarea" placeholder="请输入产品备注" clearable maxlength="280"
                show-word-limit :autosize="{ minRows: 3 }" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="包装结构图" prop="costEstimationProductFileList">
          <div style="display: flex;flex-direction: column;">
            <el-upload :action="upload.url" accept=".doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf" :auto-upload="true"
              :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" ref="uploadRef"
              :on-error="handleFileError" :headers="upload.headers" :show-file-list="false">
              <el-button type="primary" :loading="upload.isUploading">请上传产品包装设计图</el-button>
              <template #tip>
                <div class="el-upload__tip text-red">
                  仅支持上传文件后缀为.doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf格式文件
                </div>
              </template>
            </el-upload>
            <imgLists v-model:fileList="form.costEstimationProductFileList"
              v-if="form.costEstimationProductFileList.length > 0">
            </imgLists>
          </div>
        </el-form-item>
      </el-form>
      <div style="align-self: end;margin-top: 10px;">
        <el-button type="primary" @click="submitForm" :loading="saveLoading">保存</el-button>
        <el-button @click="cancelForm">清空</el-button>
      </div>
    </div>
    <div
      v-if="route.query.type != 'addproduct' && route.query.type != 'editproduct' && route.query.type != 'copyproduct'">
      <el-divider content-position="center">产品列表</el-divider>
      <div>
        <productTable @selection-change="handleSelectionProd" ref="productTableRef"
          v-model:queryParamsInfo="productInfo.queryParams" :isDelete="false" v-model:apiName="apiName"
          @handleUpdate="handleUpdateProduct" @handleCopy="handleCopyProduct" v-model:height="height">
        </productTable>
        <div style="margin-top: 1vh;float: right;">
          <el-button type="primary" @click="saveForm" :loading="submitLoading">提 交</el-button>
          <el-button @click="cancelBtn">取 消</el-button>
        </div>
      </div>
    </div>
    <el-dialog title="历史测算链接关联列表" v-model="open" width="90%" append-to-body draggable destroy-on-close>
      <reportFormsCompents ref="reportFormsRef" @current-change="handleCurrentChange">
      </reportFormsCompents>
      <div style="margin-top: 10px;text-align: right;">
        <el-button type="primary" @click="confirmBtn">确认</el-button>
        <el-button @click="open = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup name="AddResolve">
import imgLists from "../componts/imgLists.vue";
import productTable from "../componts/productTable.vue";
import reportFormsCompents from "../componts/reportForm.vue";
import { parseTime } from "@/utils/ruoyi.js";
import useUserStore from '@/store/modules/user'
const userStore = useUserStore();
import { getBipDW } from "@/api/cost/index";
import { getToken } from "@/utils/auth";
import { listDetails } from "@/api/cost/calculation/main.js";
import { cbReport } from "@/api/cost/index.js";
import { listProduct, getProduct, addProduct, updateProduct, addApprovalDetails } from "@/api/cost/product";
import { ref, watch } from "vue";
const route = useRoute();
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');

const apiName = ref(listProduct)
const submitLoading = ref(false)
const saveLoading = ref(false)
const height = ref('40vh')
const title = ref("");
const productTableRef = ref(null)
const tableRef = ref(null)
const prodList = ref([])
const toDay = new Date()
const year = toDay.getFullYear();
const month = String(toDay.getMonth() + 1).padStart(2, '0');
const day = String(toDay.getDate()).padStart(2, '0');
const uploadLoading = ref(false)
const open = ref(false)
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
})
const total = ref(0)
const productList = ref([])
const loading = ref(false)
const baseUnitList = ref([])

const form = ref({
  id: null,
  createTime: null,
  productCode: null,
  productShotName: null,
  productName: null,
  specs: null,
  msrp: null,
  productGrade: null,
  mainControlChannel: null,
  expectedTime: null,
  estimatedCost: null,
  subject: null,
  scene: null,
  approveStatus: null,
  parentId: null,
  remark: null,
  def2: 0,
  costEstimationProductFileList: []
})
const productInfo = ref({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    scene: null,
    createTimeStart: `${year}-${month}-${day} 00:00:00`,
    approvalId: null,
    orderByColumn: 'cost_estimation_product.create_time',
    isAsc: 'desc'
  }
})
const validateRoi = (rule, value, callback) => {
  const regex = /^(?:\d+(?:\.\d{1,2})?)?$/; // 正则表达式，匹配整数或两位小数
  if (value) {
    if (!regex.test(value)) {
      callback(new Error('只能输入数字格式，小数保留2位'));
    } else {
      callback()
    }
  } else {
    callback()
  }
}
const validateSalesRate = (rule, value, callback) => {
  const regex = /^[0-9]+(?:\.[0-9]{1,2})?$/; // 正则表达式，匹配整数或两位小数
  if (value > 0) {
    callback()
  } else {
    callback(new Error('预计C端销售折扣率必须大于0'));
  }
}
const validateMsrpVal = (rule, value, callback) => {
  console.log(value, form.value.msrpRange);
  if (!form.value.msrpRange && !value) {
    callback(new Error('建议零售价和零售价区间任填一项'))
  } else {
    const regex = /^(?:\d+(?:\.\d{1,2})?)?$/
    if (!regex.test(value)) {
      if (form.value.msrpRange) {
        callback()
      } else {
        callback(new Error('只能输入数字格式，小数保留2位'));
      }
    } else {
      callback()
    }
  }
}
const validateVal = (rule, value, callback) => {
  console.log(value, form.value.msrp);
  if (!form.value.msrp && !value) {
    callback(new Error('建议零售价和零售价区间任填一项'));
  } else {
    callback()
  }
}
const rules = ref({
  createTime: [
    { required: true, message: "创建时间不能为空", trigger: "blur" }
  ],
  productName: [
    { required: true, message: "产品名称不能为空", trigger: "blur" }
  ],
  specs: [
    { required: true, message: "规格不能为空", trigger: "blur" }
  ],
  baseUnit: [
    { required: true, message: "计量单位不能为空", trigger: "blur" }
  ],
  mainControlChannel: [
    { required: true, message: "主控渠道不能为空", trigger: "blur" }
  ],
  subject: [
    { required: true, message: "生产企业不能为空", trigger: "change" }
  ],
  msrp: [
    { required: true, message: "建议零售价不能为空", trigger: "change" },
    { validator: validateMsrpVal, trigger: 'blur' }
  ],
  msrpRange: [
    { required: true, message: "建议零售价区间不能为空", trigger: "change" },
    { validator: validateVal, trigger: 'blur' }
  ],
  estimatedCost: [
    { validator: validateRoi, trigger: 'blur' }
  ],
  def2: [
    { required: true, message: "预计C端销售折扣率不能为空", trigger: "blur" },
    { validator: validateSalesRate, trigger: 'blur' }
  ],
  // costEstimationProductFileList: [
  //   { required: true, message: "包装结构图不能为空", trigger: "change" }
  // ],
  scene: [
    { required: true, message: "测算场景不能为空", trigger: "change" }
  ]
})

watch(() => route.query, (newVal, oldVal) => {
  if (newVal) {
    if (newVal.type == 'copyresolve') {
      apiName.value = listDetails
      productInfo.value.queryParams.approvalId = newVal.id || null
    } else {
      apiName.value = listProduct
    }
    if (newVal.type == 'editproduct' || newVal.type == 'copyproduct') {
      handleInfo(newVal.id)
    }
    console.log(apiName.value);
  }
}, { deep: true, immediate: true })
const upload = reactive({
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
  url: import.meta.env.VITE_APP_BASE_API + "/common/upload"
});

const priceRoles = ['pm', 'pm_leader', 'product_leader', 'yumi', 'sj_cost_result', 'cost_result', 'admin', 'systemManager'] // 零售价
const columnList = ref([
  { id: 3, label: '审批编号', props: 'def3', formatter: (v) => v, width: 120, visible: true },
  { id: 1, label: '测算日期', props: 'def1', formatter: (v) => parseTime(v, '{y}-{m}-{d}'), width: 120, visible: true },
  { id: 5, label: '产品名称', props: 'def5', formatter: (v) => v, width: 180, visible: true },
  { id: 6, label: '产品简称', props: 'def6', formatter: (v) => v, width: 180, visible: true },
  { id: 7, label: '规格', props: 'def7', formatter: (v) => v, visible: true },
  { id: 8, label: '计量单位', props: 'def8', formatter: (v) => v, visible: true },
  {
    id: 9, label: '建议零售价', props: 'def9', width: 120, formatter: (v) => proxy.$formatNumber(v?.toFixed(2)),
    visible: priceRoles.some(role => userStore.roles.includes(role))
  },
  {
    id: 40, label: '建议零售价区间', props: 'def40', width: 120, formatter: (v) => v,
    visible: priceRoles.some(role => userStore.roles.includes(role))
  },
  { id: 10, label: '产品级别', props: 'def10', formatter: (v) => v, visible: true },
  { id: 12, label: '预计上市时间', props: 'def12', width: 120, formatter: (v) => parseTime(v, '{y}-{m}-{d}'), visible: true },
  { id: 11, label: '主控渠道', props: 'def11', formatter: (v) => v, visible: true, width: 120 },
])
const visibleTableProps = computed(() => {
  return columnList.value.filter(prop => prop.visible);
});
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
  uploadLoading.value = true;
};
function handleFileError (error, uploadFile, uploadFiles) {
  proxy.$modal.msgError(error.msg);
  upload.isUploading = false;
  uploadLoading.value = false;
}
/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  if (response.code == 200) {
    let obj = {}
    obj.fileSuffix = response.fileSuffix;
    obj.fileType = response.fileType;
    obj.filePath = response.url;
    form.value.costEstimationProductFileList.push(obj);
    upload.isUploading = false;
    uploadLoading.value = false;
  } else {
    proxy.$modal.msgError('暂不支持此文件格式');
  }
};
function getProductList () {
  loading.value = true
  listProduct(queryParams.value).then(res => {
    if (res.code == 200) {
      productList.value = res.rows
      total.value = res.total
    }
  }).finally(() => {
    loading.value = false
  })
}
function getList () {
  loading.value = true
  cbReport(queryParams.value).then(res => {
    productList.value = res.rows
    total.value = res.total
  }).finally(() => {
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

async function getBipDWList (query) {
  if (query) {
    getBipDW({ name: query, }).then(result => {
      console.log(result.data);
      baseUnitList.value = result.data.map(res => {
        return {
          label: res.name,
          value: res.name
        }
      })
    })
  } else {
    baseUnitList.value = []
  }
}
function fixNanhai (val, props) {
  if (props === 'def38') {
    return val ? (val > 5 ? '#f56c6c' : '') : ''
  }
}
function submitForm () {
  console.log(productInfo.value.queryParams.approvalId);
  proxy.$refs["productRef"].validate(valid => {
    if (valid) {
      saveLoading.value = true
      form.value.def2 = Number(form.value.def2 / 100 || 0).toFixed(2)
      if (form.value.id == null) {
        if (title.value == '添加产品信息') form.value.def1 = 0
        else form.value.def1 = productInfo.value.queryParams.approvalId
        addProduct(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          cancelForm()
          productTableRef.value?.getProductList();
          if (route.query.type == 'addproduct' || route.query.type == 'copyproduct') {
            const obj = { path: "/cost/product" };
            proxy.$tab.closeOpenPage(obj);
          }
        }).finally(() => {
          saveLoading.value = false
        })
      } else {
        updateProduct(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          cancelForm()
          productTableRef.value?.getProductList();
          if (route.query.type == 'editproduct') {
            const obj = { path: "/cost/product" };
            proxy.$tab.closeOpenPage(obj);
          }
        }).finally(() => {
          saveLoading.value = false
        })
      }
    }
  });
}
function cancelForm () {
  const obj = {
    id: null,
    createTime: null,
    productCode: null,
    productShotName: null,
    productName: null,
    specs: null,
    msrp: null,
    productGrade: null,
    mainControlChannel: null,
    expectedTime: null,
    estimatedCost: null,
    subject: null,
    scene: null,
    approveStatus: null,
    parentId: null,
    remark: null,
    costEstimationProductFileList: []
  }
  Object.assign(form.value, obj)
  proxy.resetForm("productRef");
}
function saveForm () {
  console.log(productInfo.value.queryParams.approvalId);
  if (prodList.value.length == 0) {
    productTableRef.value?.cleartable()
    proxy.$message.error('请选择产品');
    return
  }
  let def1 = null
  if (title.value == '添加产品信息') def1 = 0
  else def1 = productInfo.value.queryParams.approvalId
  const isStatusTrue = prodList.value.some(res => res.approveStatus == 1)
  if (isStatusTrue) {
    productTableRef.value?.cleartable()
    proxy.$message.error('数据已提交审批,请勿重复提交');
    return
  }
  const firstSubject = prodList.value[0]?.subject
  const result = prodList.value.every(item => item.subject == firstSubject);
  if (!result) {
    productTableRef.value?.cleartable()
    proxy.$message.error('生产企业不一致,请重新选择');
    return
  }
  submitLoading.value = true
  addApprovalDetails({ hasSecond: 0, def1, costEstimationApprovalDetailsList: prodList.value }).then(res => {
    proxy.$modal.msgSuccess('测算提交成功');
    productTableRef.value?.getProductList();
    tableRef.value?.getList()
    submitLoading.value = false
    cancelBtn()

  })
    .finally(() => {
      // 无论成功或失败都重置loading状态
      submitLoading.value = false
    })
}
function cancelBtn () {
  cancelForm()
  prodList.value = []
  productTableRef.value?.cleartable()
  // const obj = { path: "/cost/calculation" };
  const obj = { path: "/cost/costApprovalList" };
  proxy.$tab.closeOpenPage(obj);
}
function handleSelectionProd (selection) {
  prodList.value = selection.map(item => {
    return {
      productId: item.id,
      productCode: item.productCode,
      subject: item.subject,
      approveStatus: item.approveStatus
    }
  });
  prodList.value = Array.from(new Set(prodList.value))
}
function handleInfo (id) {
  cancelForm();
  getProduct(id).then(response => {
    form.value = response.data;
    if (route.query.type == 'copyproduct') {
      form.value.createTime = null
      form.value.updateTime = null
      form.value.updateBy = null
      form.value.id = null
      form.value.createBy = null
      form.value.specs = null
      form.value.msrp = null
      form.value.msrpRange = null
      form.value.parentId = null
      form.value.costEstimationProductFileList = []
    }
    form.value.def2 = Number(form.value.def2 * 100 || 0).toFixed(0)
  });
}
function handleUpdateProduct (row) {
  cancelForm();
  getProduct(row.id).then(response => {
    form.value = response.data;
    form.value.def2 = Number(form.value.def2 * 100 || 0).toFixed(0)
  });
}
function handleCopyProduct (row) {
  cancelForm();
  getProduct(row.id).then(response => {
    form.value = response.data;
    form.value.createTime = null
    form.value.updateTime = null
    form.value.updateBy = null
    form.value.id = null
    form.value.createBy = null
    form.value.specs = null
    form.value.msrp = null
    form.value.msrpRange = null
    form.value.parentId = null
    form.value.def2 = Number(form.value.def2 * 100 || 0).toFixed(0)
    form.value.costEstimationProductFileList = []
  });
}
const parentId = ref(null)
function openLink () {
  open.value = true
}
function confirmBtn () {
  open.value = false
  form.value.parentId = parentId.value
}
function handleCurrentChange (val) {
  parentId.value = val.productId
  console.log(parentId.value, 'parentId');
}
getBipDWList()
</script>
<style>
.el-popper.is-customized {
  padding: 6px 12px;
  max-width: 35vw;
  color: #ff4b4b;
  background: linear-gradient(90deg, rgb(252, 241, 182), rgb(254, 243, 183));
}

.el-popper.is-customized .el-popper__arrow::before {
  background: linear-gradient(45deg, rgb(241, 230, 166), rgb(254, 243, 183));
  right: 0;
}
</style>
