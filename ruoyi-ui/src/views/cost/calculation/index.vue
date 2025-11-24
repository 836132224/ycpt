<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="审批编号" prop="approvalNo" style="width: 100%;">
            <el-input v-model="queryParams.approvalNo" placeholder="请输入审批编号" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <!-- <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="主体" prop="subject" style="width: 100%;">
            <el-input v-model="queryParams.subject" placeholder="请输入主体" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="测算场景" prop="scene" style="width: 100%;">
            <el-input v-model="queryParams.scene" placeholder="请输入测算场景" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col> -->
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
    </el-row>
    <calculationTable v-model:queryParams="queryParams" v-model:isEdit="isEdit" v-model:isApproval="isEdit"
      v-model:apiName="apiNameTable" @selection-change="handleSelectionChange" @update="handleUpdate"
      @revoke="handleRevoke" @delete="handleDelete" ref="tableRef">
    </calculationTable>
    <!-- 添加或修改成本测算审批主对话框 -->
    <el-dialog :title="title" v-model="open" width="90%" append-to-body draggable destroy-on-close>
      <div style="display: flex;flex-direction: column;max-height: 30vh;">
        <el-form ref="productRef" :model="productInfo.form" :rules="productInfo.rules" label-width="100px"
          style="flex: 1;overflow-y: auto;overflow-x: hidden;">
          <addProductVue v-model:title="productInfo.title" v-model:form="productInfo.form">
          </addProductVue>
        </el-form>
        <div style="align-self: end;margin-top: 10px;">
          <el-button type="primary" @click="submitForm" :loading="saveLoading">保存</el-button>
          <el-button @click="cancelForm">清空</el-button>
        </div>
      </div>
      <el-divider content-position="center">产品列表</el-divider>
      <div style="display: flex;flex-direction: column;">
        <productTable @selection-change="handleSelectionProd" ref="productTableRef"
          v-model:queryParams="productInfo.queryParams" :isDelete="false" v-model:apiName="apiName"
          @handleUpdate="handleUpdateProduct" @delete="handleDeleteProduct" @handleCopy="handleCopyProduct"
          v-model:height="height">
        </productTable>
        <div style="align-self: end;margin-top: 10px;">
          <el-button type="primary" @click="saveForm" :loading="submitLoading">提 交</el-button>
          <el-button @click="cancelBtn">取 消</el-button>
        </div>
      </div>
    </el-dialog>

  </div>
</template>

<script setup name="Calculation">
import { listMain, updateMainBatch, listDetails, delDetailsBatch } from "@/api/cost/calculation/main.js";
import { listProduct, getProduct, delProduct, addProduct, updateProduct, addApprovalDetails } from "@/api/cost/product";
import addProductVue from "../componts/addProduct.vue";
import productTable from "../componts/productTable.vue";
import calculationTable from "../componts/calculationTable.vue";
import { ref, onMounted, watch } from "vue";
const route = useRoute();
const { proxy } = getCurrentInstance();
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
const validateMsrpVal = (rule, value, callback) => {
  console.log(value, productInfo.value.form.msrpRange);
  if (!productInfo.value.form.msrpRange && !value) {
    callback(new Error('建议零售价和零售价区间任填一项'))
  } else {
    const regex = /^(?:\d+(?:\.\d{1,2})?)?$/
    if (!regex.test(value)) {
      if (productInfo.value.form.msrpRange) {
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
  console.log(value, productInfo.value.form.msrp);
  if (!productInfo.value.form.msrp && !value) {
    callback(new Error('建议零售价和零售价区间任填一项'));
  } else {
    callback()
  }
}
const apiName = ref(listProduct)
const apiNameTable = ref(listMain)
const submitLoading = ref(false)
const saveLoading = ref(false)
const open = ref(false);
const height = ref('30vh')
const showSearch = ref(true);
const ids = ref([]);
const isEdit = ref(true)
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const productTableRef = ref(null)
const tableRef = ref(null)
const prodList = ref([])
const toDay = new Date()
const year = toDay.getFullYear();
const month = String(toDay.getMonth() + 1).padStart(2, '0');
const day = String(toDay.getDate()).padStart(2, '0');
const productInfo = ref({
  open: false,
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    scene: null,
    createTimeStart: `${year}-${month}-${day} 00:00:00`,
    approvalId: null,
    orderByColumn: 'cost_estimation_product.create_time',
    isAsc: 'desc'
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
    // productShotName: [
    //   { required: true, message: "产品简称不能为空", trigger: "blur" }
    // ],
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
      { validator: validateMsrpVal, trigger: 'blur' }
    ],
    msrpRange: [
      { validator: validateVal, trigger: 'blur' }
    ],
    estimatedCost: [
      { validator: validateRoi, trigger: 'blur' }
    ],
    costEstimationProductFileList: [
      { required: true, message: "包装结构图不能为空", trigger: "change" }
    ],
    scene: [
      { required: true, message: "测算场景不能为空", trigger: "change" }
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
    params: {
      approvalNode: null
    },
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  },
});

const { queryParams } = toRefs(data);
watch(() => route.query.approvalNo, (newVal, oldVal) => {
  console.log(route, route.query.approvalNo, 'watch');
  if (newVal) {
    queryParams.value.pageNum = 1;
    queryParams.value.approvalNo = newVal;
    queryParams.value.params.approvalNode = '1,2,3,4,5'
    tableRef.value?.getList();
  }
}, { deep: true, immediate: true })
/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  tableRef.value?.getList();
}

/** 重置按钮操作 */
function resetQuery () {
  proxy.resetForm("queryRef");
  handleQuery();
}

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
  cancelForm()
  open.value = true;
  productInfo.value.queryParams.approvalId = null
  apiName.value = listProduct
  title.value = "添加产品信息";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  open.value = true;
  title.value = "修改产品信息";
  apiName.value = listDetails
  productInfo.value.queryParams.approvalId = row.id
}

/** 删除按钮操作 */
function handleDelete (row) {
  const isAll = ids.value.every(res => res.approvalStatus == 3)
  if (!isAll) {
    proxy.$modal.msgError('只有撤销状态的数据项才能被删除');
    tableRef.value?.cleartable();
    return;
  }
  if (row.id && row.approvalStatus != 3) {
    proxy.$modal.msgError('只有撤销状态的数据项才能被删除');
    tableRef.value?.cleartable();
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
    tableRef.value?.getList();
    tableRef.value?.cleartable();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { tableRef.value?.cleartable(); });
}

function handleRevoke (row) {
  const isAll = ids.value.every(res => res.approvalStatus == 0)
  if (!isAll) {
    proxy.$modal.msgError('只有审批中状态的数据项才能被撤销');
    tableRef.value?.cleartable();
    return;
  }
  if (row.id && row.approvalStatus != 0) {
    proxy.$modal.msgError('只有审批中状态的数据项才能被撤销');
    tableRef.value?.cleartable();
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
    tableRef.value?.getList();
    tableRef.value?.cleartable();
    proxy.$modal.msgSuccess("撤销成功");
  }).catch(() => { tableRef.value?.cleartable(); });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/main/export', {
    ...queryParams.value
  }, `main_${new Date().getTime()}.xlsx`)
}

function submitForm () {
  console.log(productInfo.value.queryParams.approvalId);
  proxy.$refs["productRef"].validate(valid => {
    if (valid) {
      saveLoading.value = true
      if (productInfo.value.form.id == null) {
        if (title.value == '添加产品信息') productInfo.value.form.def1 = 0
        else productInfo.value.form.def1 = productInfo.value.queryParams.approvalId
        addProduct(productInfo.value.form).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          cancelForm()
          productTableRef.value?.getProductList();
        }).finally(() => {
          saveLoading.value = false
        })
      } else {
        updateProduct(productInfo.value.form).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          cancelForm()
          productTableRef.value?.getProductList();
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
    costEstimationProductFileList: []
  }
  Object.assign(productInfo.value.form, obj)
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
  open.value = false;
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
function handleDeleteProduct (row, length) {
  console.log(row);
  console.log(length);

  if (length === 1) {
    proxy.$modal.msgError('请至少选择一条数据项');
    return
  }
  proxy.$modal.confirm('是否确认删除此条产品的数据项？').then(function () {
    if (title.value = '添加产品信息') return delProduct(row.id);
    else return delDetailsBatch(row.def2);
  }).then(() => {
    productTableRef.value?.getProductList();
    prodList.value = []
    productTableRef.value?.cleartable()
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

function handleUpdateProduct (row) {
  cancelForm();
  getProduct(row.id).then(response => {
    productInfo.value.form = response.data;
  });
}
function handleCopyProduct (row) {
  cancelForm();
  getProduct(row.id).then(response => {
    productInfo.value.form = response.data;
    productInfo.value.form.createTime = null
    productInfo.value.form.updateTime = null
    productInfo.value.form.updateBy = null
    productInfo.value.form.id = null
    productInfo.value.form.createBy = null
    productInfo.value.form.specs = null
    productInfo.value.form.msrp = null
    productInfo.value.form.msrpRange = null
    productInfo.value.form.costEstimationProductFileList = []
  });
}

</script>
