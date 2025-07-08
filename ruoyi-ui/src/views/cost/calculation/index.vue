<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="审批单号" prop="approvalNo" style="width: 100%;">
            <el-input v-model="queryParams.approvalNo" placeholder="请输入审批单号" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="主体" prop="subject" style="width: 100%;">
            <el-input v-model="queryParams.subject" placeholder="请输入主体" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="测算场景" prop="scene" style="width: 100%;">
            <el-input v-model="queryParams.scene" placeholder="请输入测算场景" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['cost:main:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="multiple" @click="handleRevoke"
          v-hasPermi="['cost:main:edit']">批量撤销</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['cost:main:remove']">批量删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['cost:main:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>
    <calculationTable v-model:queryParams="queryParams" v-model:isEdit="isEdit" v-model:apiName="apiNameTable"
      @selection-change="handleSelectionChange" @update="handleUpdate" @revoke="handleRevoke" @delete="handleDelete"
      ref="tableRef">
    </calculationTable>
    <!-- 添加或修改成本测算审批主对话框 -->
    <el-dialog title="选择产品信息" v-model="open" width="80%" append-to-body>
      <el-row :gutter="20">
        <el-col :span="12" style="display: flex;flex-direction: column;height:60vh;">
          <el-form ref="productRef" :model="productInfo.form" :rules="productInfo.rules" label-width="100px"
            style="flex: 1;overflow-y: auto;overflow-x: hidden;">
            <addProductVue v-model:title="productInfo.title" v-model:form="productInfo.form">
            </addProductVue>
          </el-form>
          <div style="align-self: end;margin-top: 10px;">
            <el-button type="primary" @click="submitForm">保存</el-button>
            <el-button @click="cancelForm">取消</el-button>
          </div>
        </el-col>
        <el-col :span="12" style="display: flex;flex-direction: column;height:60vh;">
          <div style="flex: 1;">
            <productTable @selection-change="handleSelectionProd" ref="productTableRef"
              v-model:queryParams="productInfo.queryParams" :isDelete="false" v-model:apiName="apiName">
            </productTable>
          </div>
          <div style="align-self: end;margin-top: 10px;">
            <el-button type="primary" @click="saveForm">提交</el-button>
            <el-button @click="cancelBtn">取 消</el-button>
          </div>
        </el-col>
      </el-row>
    </el-dialog>
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" width="80%" :before-close="handleClose">
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
  </div>
</template>

<script setup name="Main">
import { listMain, getMain, delMain, addMain, updateMain, updateMainBatch, listDetails } from "@/api/cost/calculation/main.js";
import { listProduct, getProduct, delProduct, addProduct, updateProduct, addApprovalDetails } from "@/api/cost/product";
import addProductVue from "../componts/addProduct.vue";
import productTable from "../componts/productTable.vue";
import calculationTable from "../componts/calculationTable.vue";
import imgLists from "../componts/imgLists.vue";
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');
const validateRoi = (rule, value, callback) => {
  const regex = /^(?:\d+(?:\.\d{1,3})?)?$/; // 正则表达式，匹配整数或两位小数
  if (value) {
    if (!regex.test(value)) {
      callback(new Error('只能输入数字格式，小数保留三位'));
    } else {
      callback()
    }
  } else {
    callback()
  }
}
const apiName = ref(listProduct)
const apiNameTable = ref(listMain)
const mainList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const isEdit = ref(true)
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const prevListVisible = ref(false)
const prevList = ref([])
const prevType = ref('view')
const productTableRef = ref(null)
const tableRef = ref(null)
const prodList = ref([])
const toDay = new Date()
const year = toDay.getFullYear();
const month = String(toDay.getMonth() + 1).padStart(2, '0');
const day = String(toDay.getDate()).padStart(2, '0');
const isExpandAll = ref(true)
const refreshTable = ref(true)
const productInfo = ref({
  open: false,
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    scene: 1,
    createTimeStart: `${year}-${month}-${day} 00:00:00`,
    approvalId: null,
  },
  title: "添加产品基本信息",
  form: {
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
    costEstimationProductFileList: []
  },
  rules: ref({
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
    productShotName: [
      { required: true, message: "产品简称不能为空", trigger: "blur" }
    ],
    productName: [
      { required: true, message: "产品名称不能为空", trigger: "blur" }
    ],
    specs: [
      { required: true, message: "规格不能为空", trigger: "blur" }
    ],
    mainControlChannel: [
      { required: true, message: "主控渠道不能为空", trigger: "blur" }
    ],
    subject: [
      { required: true, message: "主体不能为空", trigger: "change" }
    ],
    msrp: [
      { validator: validateRoi, trigger: 'blur' }
    ],
    estimatedCost: [
      { validator: validateRoi, trigger: 'blur' }
    ],
    costEstimationProductFileList: [
      { required: true, message: "包装结构图不能为空", trigger: "change" }
    ]
  })
});

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    approvalId: null,
    approvalNo: null,
    subject: null,
    scene: null,
    hasSecond: null,
    approvalStatus: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  },
});

const { queryParams } = toRefs(data);

/** 查询成本测算审批主列表 */
function getList () {
  loading.value = true;
  listMain(queryParams.value).then(response => {
    mainList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}
const columnList = ref([
  { label: '产品名称', prop: 'productName', fixed: 'left', formatter: (v) => v },
  { label: '产品简称', prop: 'productShotName', formatter: (v) => v },
  { label: '产品编码', prop: 'productCode', formatter: (v) => v },
  { label: '规格', prop: 'specs', formatter: (v) => v },
  { label: '建议零售价', prop: 'msrp', width: 180, formatter: (v) => v?.toFixed(3) },
  { label: '产品等级', prop: 'productGrade', formatter: (v) => v },
  { label: '主控渠道', prop: 'mainControlChannel', formatter: (v) => v },
  { label: '预计上市时间', prop: 'expectedTime', width: 180, formatter: (v) => v },
  { label: '预估成本', prop: 'estimatedCost', formatter: (v) => v?.toFixed(3) },
  { label: '主体', prop: 'subject', formatter: (v) => subject.value.find(item => item.value == v)?.label },
  { label: '测算场景', prop: 'scene', formatter: (v) => scene.value.find(item => item.value == v)?.label },
  { label: '包装结构图', prop: 'costEstimationProductFileList', width: 180, formatter: (v) => v.length > 0 ? '有' : '无' }
])

/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery () {
  proxy.resetForm("queryRef");
  handleQuery();
}
const approvalStatusList = ref([
  { label: '审批中', value: '0' },
  { label: '已通过', value: '1' },
  { label: '已驳回', value: '2' },
  { label: '已撤销', value: '3' },
  { label: '已失效', value: '4' },
])
// 多选框选中数据
function handleSelectionChange (selection) {
  ids.value = selection.map(item => {
    return {
      approvalNo: item.approvalNo,
      approvalStatus: item.approvalStatus
    }
  });
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd () {
  cancelBtn()
  open.value = true;
  title.value = "添加成本测算审批主";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  // reset();
  // const _id = row.id || ids.value
  // getMain(_id).then(response => {
  //   form.value = response.data;
  open.value = true;
  title.value = "修改成本测算审批主";
  apiName.value = listDetails
  productInfo.value.queryParams.approvalId = row.id
  // });
}

/** 删除按钮操作 */
function handleDelete (row) {
  const isAll = ids.value.every(res => res.approvalStatus == 3)
  if (!isAll) {
    proxy.$modal.msgError('只有撤销状态的数据项才能被删除');
    tableRef.value.cleartable();
    return;
  }
  if (row.id && row.approvalStatus != 3) {
    proxy.$modal.msgError('只有撤销状态的数据项才能被删除');
    tableRef.value.cleartable();
    return;
  }
  let _ids = []
  if (ids.value.length > 0) {
    _ids = ids.value.map(res => {
      return {
        approvalNo: res.approvalNo,
        delFlag: 1
      }
    })
  } else {
    _ids = [{
      approvalNo: row.approvalNo,
      delFlag: 1
    }]
  }
  proxy.$modal.confirm('是否确认删除选中数据项？').then(function () {
    return updateMainBatch(_ids);
  }).then(() => {
    getList();
    tableRef.value.cleartable();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { tableRef.value.cleartable(); });
}

function handleRevoke (row) {
  const isAll = ids.value.every(res => res.approvalStatus == 0)
  if (!isAll) {
    proxy.$modal.msgError('只有审批中状态的数据项才能被撤销');
    tableRef.value.cleartable();
    return;
  }
  if (row.id && row.approvalStatus != 0) {
    proxy.$modal.msgError('只有审批中状态的数据项才能被撤销');
    tableRef.value.cleartable();
    return;
  }
  let _ids = []
  if (ids.value.length > 0) {
    _ids = ids.value.map(res => {
      return {
        approvalNo: res.approvalNo,
        approvalStatus: 3
      }
    })
  } else {
    _ids = [{
      approvalNo: row.approvalNo,
      approvalStatus: 3
    }]
  }
  proxy.$modal.confirm('是否确认撤销选中的数据项？').then(function () {
    return updateMainBatch(_ids)
  }).then(() => {
    getList();
    tableRef.value.cleartable();
    proxy.$modal.msgSuccess("撤销成功");
  }).catch(() => { tableRef.value.cleartable(); });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/main/export', {
    ...queryParams.value
  }, `main_${new Date().getTime()}.xlsx`)
}

function submitForm () {
  proxy.$refs["productRef"].validate(valid => {
    if (valid) {
      productInfo.value.form.scene = '1';
      addProduct(productInfo.value.form).then(response => {
        proxy.$modal.msgSuccess("新增成功");
        cancelForm()
        productTableRef.value.getProductList();
      });
    }
  });
}
function cancelForm () {
  productInfo.value.form = {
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
    costEstimationProductFileList: []
  };
  proxy.resetForm("productRef");
}
function saveForm () {
  addApprovalDetails({ hasSecond: 0, costEstimationApprovalDetailsList: prodList.value }).then(res => {
    proxy.$modal.msgSuccess('测算提交成功');

    productTableRef.value.getProductList();
    tableRef.value.getList()
    cancelBtn()
  })
}
function cancelBtn () {
  cancelForm()
  prodList.value = []
  productTableRef.value?.cleartable()
  open.value = false;
}
function handleSelectionProd (selection) {
  prodList.value = selection.map(item => {
    return {
      productId: item.id,
      productCode: item.productCode,
      subject: item.subject,
    }
  });
  prodList.value = Array.from(new Set(prodList.value))
}
function handleClick (row) {
  prevListVisible.value = true
  prevList.value = row.costEstimationProductFileList
}
function handleClose () {
  prevListVisible.value = false
}
function changeExpandAll () {
  refreshTable.value = false
  nextTick(() => {
    refreshTable.value = true;
  });
}
getList();
</script>
