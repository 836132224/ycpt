<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="108px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品编码" prop="productCode" style="width: 100%;">
            <el-input v-model="queryParams.productCode" placeholder="请输入产品编码" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品名称" prop="productName" style="width: 100%;">
            <el-input v-model="queryParams.productName" placeholder="请输入产品名称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="规格" prop="specs" style="width: 100%;">
            <el-input v-model="queryParams.specs" placeholder="请输入规格" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="生产企业" prop="subject" style="width: 100%;">
            <el-select v-model="queryParams.subject" placeholder="请选择生产企业" clearable>
              <el-option v-for="dict in subject" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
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
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['cost:product:add']">新增</el-button>
      </el-col>
      <!-- <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['cost:product:remove']">删除</el-button>
      </el-col> -->
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['cost:product:export']">导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain @click="handleCostEstimation" :disabled="multiple"
          v-hasPermi="['approval:main:add2']">二次测算</el-button>
      </el-col>
    </el-row>
    <productTable @selection-change="handleSelectionChange" ref="productTableRef" v-model:queryParams="queryParams"
      @handleUpdate="handleUpdate" @delete="handleDelete" @handleCopy="handleCopy" v-model:apiName="apiName">
    </productTable>
    <el-dialog :title="title" v-model="open" width="90%" append-to-body draggable destroy-on-close>
      <el-form ref="productRef" :model="form" :rules="rules" label-width="100px"
        style="max-height: 70vh;overflow-y: auto;overflow-x: hidden;">
        <addProductVue v-model:form="form" v-model:title="title"></addProductVue>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm" :loading="submitLoad">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Product">
import productTable from "../componts/productTable.vue";
import { getProduct, delProduct, addProduct, updateProduct, addApprovalDetails, listProduct } from "@/api/cost/product";
// import router from "../../../router";
import { watch, watchEffect } from "vue";
import { id } from "element-plus/es/locales.mjs";
const route = useRoute();
const router = useRouter();
const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');

const productTableRef = ref(null)
const open = ref(false);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const apiName = ref(listProduct)
const submitLoad = ref(false)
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
  // productCode: [
  //   { required: true, message: "产品编码不能为空", trigger: "blur" }
  // ],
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
const data = reactive({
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
  queryParams: {
    pageNum: 1,
    pageSize: 10,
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
    orderByColumn: 'cost_estimation_product.create_time',
    isAsc: 'desc'
  },
});
const { queryParams, form } = toRefs(data);
// 表单重置
function reset () {
  form.value = {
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
watchEffect(() => {
  if (route.path) {
    productTableRef.value?.getProductList();
  }
})
/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  productTableRef.value.getProductList();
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
      productId: item.id,
      productCode: item.productCode,
      subject: item.subject,
      approveStatus: item.approveStatus,
    }
  });
  ids.value = Array.from(new Set(ids.value))
  single.value = ids.value.length !== 1;
  multiple.value = ids.value.length === 0;
}

/** 新增按钮操作 */
function handleAdd () {
  // reset();
  // open.value = true;
  // title.value = "添加产品基本信息";
  router.push({
    path: '/cost/addResolve',
    query: {
      type: 'addproduct'
    }
  })
}

/** 修改按钮操作 */
function handleUpdate (row) {
  // const _id = row.id || ids.value
  // getProduct(_id).then(response => {
  //   form.value = response.data;
  //   // open.value = true;
  //   // title.value = "修改产品基本信息";
  // });
  router.push({
    path: '/cost/addResolve',
    query: {
      type: 'editproduct',
      id: row.id
    }
  })
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["productRef"].validate(valid => {
    if (valid) {
      submitLoad.value = true
      if (form.value.id != null) {
        updateProduct(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          productTableRef.value.getProductList();
        }).finally(() => {
          submitLoad.value = false
        })
      } else {
        addProduct(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          productTableRef.value.getProductList();
        }).finally(() => {
          submitLoad.value = false
        })
      }
    }
  });
}
function handleCopy (row) {
  // reset();
  // getProduct(row.id).then(response => {
  //   form.value = response.data;
  //   form.value.createTime = null
  //   form.value.updateTime = null
  //   form.value.updateBy = null
  //   form.value.id = null
  //   form.value.createBy = null
  //   form.value.specs = null
  //   form.value.msrp = null
  //   form.value.msrpRange = null
  //   form.value.costEstimationProductFileList = []
  //   open.value = true;
  //   title.value = "添加产品基本信息";
  // });
  router.push({
    path: '/cost/addResolve',
    query: {
      type: 'copyproduct',
      id: row.id
    }
  })
}
/** 删除按钮操作 */
function handleDelete (row) {
  const isDel = ids.value.some(res => res.approveStatus == 1)
  if (isDel) {
    proxy.$message.error('数据已提交审批,请勿删除');
    return
  }
  const productId = ids.value?.map(item => item.productId)
  console.log(ids.value);
  const _ids = row.id || productId;
  proxy.$modal.confirm('是否确认删除此条产品的数据项？').then(function () {
    return delProduct(_ids);
  }).then(() => {
    ids.value = []
    productTableRef.value.getProductList();
    productTableRef.value?.cleartable();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}
/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/product/export', {
    ...queryParams.value
  }, `product_${new Date().getTime()}.xlsx`)
}
function handleCostEstimation () {
  const isStatusTrue = ids.value.some(res => res.approveStatus == 1)
  if (isStatusTrue) {
    proxy.$message.error('数据已提交审批,请勿重复提交');
    return
  }
  const firstSubject = ids.value[0].subject
  const result = ids.value.every(item => item.subject == firstSubject);
  if (!result) {
    proxy.$message.error('生产企业不一致,请重新选择');
    return
  }
  addApprovalDetails({ hasSecond: 1, costEstimationApprovalDetailsList: ids.value }).then(res => {
    proxy.$modal.msgSuccess('二次测算提交成功');
    productTableRef.value.getProductList();
    productTableRef.value?.cleartable();
  }).catch(() => {
    productTableRef.value?.cleartable();
  })
}
function cancel () {
  open.value = false;
  reset();
}

</script>

<style lang="scss" scoped>
.imgbox {
  position: relative;

  &:hover {
    .delimg {
      display: block;
    }
  }
}

.delimg {
  display: none;
  position: absolute;
  top: 10px;
  right: 20px;
  cursor: pointer;
  transition: all 0.3s;
}
</style>
