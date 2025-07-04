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
          <el-form-item label="产品简称" prop="productShotName" style="width: 100%;">
            <el-input v-model="queryParams.productShotName" placeholder="请输入产品简称" clearable
              @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="规格" prop="specs" style="width: 100%;">
            <el-input v-model="queryParams.specs" placeholder="请输入规格" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="建议零售价" prop="msrp" style="width: 100%;">
            <el-input v-model="queryParams.msrp" placeholder="请输入建议零售价" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品等级" prop="productGrade" style="width: 100%;">
            <el-input v-model="queryParams.productGrade" placeholder="请输入产品等级" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="主控渠道" prop="mainControlChannel" style="width: 100%;">
            <el-input v-model="queryParams.mainControlChannel" placeholder="请输入主控渠道" clearable
              @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="预计上市时间" prop="expectedTime" style="width: 100%;">
            <el-date-picker clearable v-model="queryParams.expectedTime" type="date" value-format="YYYY-MM-DD"
              placeholder="请选择预计上市时间" style="width: 100%;">
            </el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="预估成本" prop="estimatedCost" style="width: 100%;">
            <el-input v-model="queryParams.estimatedCost" placeholder="请输入预估成本" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="主体" prop="subject" style="width: 100%;">
            <el-select v-model="queryParams.subject" placeholder="请选择主体" clearable>
              <el-option v-for="dict in subject" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="测算场景" prop="scene" style="width: 100%;">
            <el-select v-model="queryParams.scene" placeholder="请选择测算场景" clearable>
              <el-option v-for="dict in scene" :key="dict.value" :label="dict.label" :value="dict.value" />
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
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['cost:product:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['cost:product:export']">导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain @click="handleCostEstimation" :disabled="multiple">二次测算</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="productList" @selection-change="handleSelectionChange" row-key="id"
      ref="tableRef">
      <el-table-column type="selection" width="55" align="center" :reserve-selection="true" />
      <el-table-column label="产品编码" align="center" prop="productCode" fixed="left" />
      <el-table-column label="产品简称" align="center" prop="productShotName" width="180" />
      <el-table-column label="产品名称" align="center" prop="productName" width="180" />
      <el-table-column label="规格" align="center" prop="specs" width="180" />
      <el-table-column label="建议零售价" align="center" prop="msrp" width="180">
        <template #default="scope">
          <span>{{ scope.row.msrp.toFixed(3) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="产品等级" align="center" prop="productGrade" width="180" />
      <el-table-column label="主控渠道" align="center" prop="mainControlChannel" />
      <el-table-column label="预计上市时间" align="center" prop="expectedTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.expectedTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预估成本" align="center" prop="estimatedCost">
        <template #default="scope">
          <span>{{ scope.row.estimatedCost.toFixed(3) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="主体" align="center" prop="subject">
        <template #default="scope">
          <dict-tag :options="subject" :value="scope.row.subject" />
        </template>
      </el-table-column>
      <el-table-column label="测算场景" align="center" prop="scene" width="180">
        <template #default="scope">
          <dict-tag :options="scene" :value="scope.row.scene" />
        </template>
      </el-table-column>
      <el-table-column label="包装结构图" width="180" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="handleClick(scope.row)"
            v-if="scope.row.costEstimationProductFileList.length > 0">查看</el-button>
          <span v-else>/</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180" fixed="right">
        <template #default="scope">
          <div v-if="scope.row.approveStatus == 0">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
              v-hasPermi="['cost:product:edit']">修改</el-button>
            <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
              v-hasPermi="['cost:product:remove']">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <addProductVue v-model:open="open" v-model:title="title" v-model:form="form" @submitForm="submitForm"
      @handleClose="handleClose"></addProductVue>
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" width="80%" :before-close="handleClose">
      <imgLists v-model:fileList="prevList" v-model:prevType="prevType"></imgLists>
    </el-dialog>
  </div>
</template>

<script setup name="Product">
import imgLists from "../componts/imgLists.vue";
import addProductVue from "../componts/addProduct.vue";
import { listProduct, getProduct, delProduct, addProduct, updateProduct, addApprovalDetails } from "@/api/cost/product";

const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');

const productList = ref([]);
const prevList = ref([])
const prevListVisible = ref(false)
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const prevType = ref('view')
const tableRef = ref(null)

const data = reactive({
  form: {},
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

/** 查询产品基本信息列表 */
function getList () {
  loading.value = true;
  listProduct(queryParams.value).then(response => {
    productList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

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
function handleSelectionChange (selection, row) {
  ids.value = selection.map(item => {
    return {
      productId: item.id,
      productCode: item.productCode,
      subject: item.subject,
    }
  });
  ids.value = Array.from(new Set(ids.value))
  single.value = ids.value.length !== 1;
  multiple.value = ids.value.length === 0;
}

/** 新增按钮操作 */
function handleAdd () {
  reset();
  open.value = true;
  title.value = "添加产品基本信息";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value
  getProduct(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改产品基本信息";
  });
}

/** 提交按钮 */
function submitForm (form) {
  if (title === '添加产品基本信息') {
    addProduct(form).then(response => {
      proxy.$modal.msgSuccess("新增成功");
      open.value = false;
      getList();
    });
  } else {
    updateProduct(form).then(response => {
      proxy.$modal.msgSuccess("修改成功");
      open.value = false;
      getList();
    });
  }
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除产品基本信息编号为"' + _ids + '"的数据项？').then(function () {
    return delProduct(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}
/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/product/export', {
    ...queryParams.value
  }, `product_${new Date().getTime()}.xlsx`)
}

function handleClick (row) {
  prevListVisible.value = true
  prevList.value = row.costEstimationProductFileList
}
function handleClose () {
  prevListVisible.value = false
}

function handleCostEstimation () {
  console.log(ids.value.length, '二次测算');
  addApprovalDetails({ hasSecond: 1, costEstimationApprovalDetailsList: ids.value }).then(res => {
    proxy.$modal.msgSuccess('二次测算提交成功');
    getList();
  })
}
getList();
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
