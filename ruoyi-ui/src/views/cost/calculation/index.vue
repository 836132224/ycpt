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
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
          v-hasPermi="['cost:main:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['cost:main:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['cost:main:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="mainList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="审批编号" align="center" prop="approvalNo" />
      <el-table-column label="主体" align="center" prop="subject" />
      <el-table-column label="测算场景" align="center" prop="scene" />
      <el-table-column label="二次测算" align="center" prop="hasSecond" />
      <el-table-column label="审批状态" align="center" prop="approvalStatus" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['cost:main:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
            v-hasPermi="['cost:main:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改成本测算审批主对话框 -->
    <el-dialog title="选择产品信息" v-model="open" width="80%" append-to-body>
      <el-row :gutter="20">
        <el-col :span="12" style="display: flex;flex-direction: column;height:60vh;">
          <el-form ref="productRef" :model="productInfo.form" :rules="productInfo.rules" label-width="100px"
            style="flex: 1;overflow-y: auto;overflow-x: hidden;">
            <addProductVue v-model:title="productInfo.title" v-model:form="productInfo.form"></addProductVue>
          </el-form>
          <div style="align-self: end;margin-top: 10px;">
            <el-button type="primary" @click="submitForm">保存</el-button>
            <el-button @click="cancelForm">取消</el-button>
          </div>
        </el-col>
        <el-col :span="12" style="display: flex;flex-direction: column;height:60vh;">
          <div style="flex: 1;">
            <productTable @selection-change="handleSelectionProd" ref="productTableRef"
              v-model:queryParams="productInfo.queryParams" :isEdit="false">
            </productTable>
          </div>
          <div style="align-self: end;margin-top: 10px;">
            <el-button type="primary" @click="saveForm">提交</el-button>
            <el-button @click="cancelBtn">取 消</el-button>
          </div>
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script setup name="Main">
import { listMain, getMain, delMain, addMain, updateMain } from "@/api/cost/calculation/main.js";
import { listProduct, getProduct, delProduct, addProduct, updateProduct, addApprovalDetails } from "@/api/cost/product";
import addProductVue from "../componts/addProduct.vue";
import productTable from "../componts/productTable.vue";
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
const mainList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const productTotal = ref(0);
const productLoading = ref(true);
const productList = ref([]);
const productTableRef = ref(null)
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
    scene: 1,
    createTimeStart: `${year}-${month}-${day} 00:00:00`,
    // createTimeEnd: `${year}-${month}-${day} 23:59:59`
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
    // productCode: [
    //   { required: true, message: "产品编码不能为空", trigger: "blur" }
    // ],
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
  form: {},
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
  rules: {
    id: [
      { required: true, message: "审批主键ID不能为空", trigger: "blur" }
    ],
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
    createBy: [
      { required: true, message: "创建人不能为空", trigger: "blur" }
    ],
    updateBy: [
      { required: true, message: "更新人不能为空", trigger: "blur" }
    ],
    updateTime: [
      { required: true, message: "更新时间不能为空", trigger: "blur" }
    ],
    delFlag: [
      { required: true, message: "删除标识不能为空", trigger: "blur" }
    ],
    def1: [
      { required: true, message: "预留字段1不能为空", trigger: "blur" }
    ],
    def2: [
      { required: true, message: "预留字段2不能为空", trigger: "blur" }
    ],
    def3: [
      { required: true, message: "预留字段3不能为空", trigger: "blur" }
    ],
    def4: [
      { required: true, message: "预留字段4不能为空", trigger: "blur" }
    ],
    def5: [
      { required: true, message: "预留字段5不能为空", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询成本测算审批主列表 */
function getList () {
  loading.value = true;
  listMain(queryParams.value).then(response => {
    mainList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 取消按钮
function cancel () {
  open.value = false;
  reset();
}

// 表单重置
function reset () {
  form.value = {
    id: null,
    createTime: null,
    approvalId: null,
    approvalNo: null,
    subject: null,
    scene: null,
    hasSecond: null,
    approvalStatus: null,
    createBy: null,
    updateBy: null,
    updateTime: null,
    delFlag: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  };
  proxy.resetForm("mainRef");
}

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

// 多选框选中数据
function handleSelectionChange (selection) {
  ids.value = selection.map(item => item.id);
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
  reset();
  const _id = row.id || ids.value
  getMain(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改成本测算审批主";
  });
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除成本测算审批主编号为"' + _ids + '"的数据项？').then(function () {
    return delMain(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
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
        // open.value = false;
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
    productTableRef.value?.cleartable()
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

getList();
</script>
