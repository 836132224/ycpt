<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="客户编码" prop="customerCode" style="width: 100%;">
            <el-input v-model="queryParams.customerCode" placeholder="请输入客户编码" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="客户名称" prop="customerName" style="width: 100%;">
            <el-input v-model="queryParams.customerName" placeholder="请输入客户名称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品分类" prop="productCategory" style="width: 100%;">
            <el-select v-model="queryParams.productCategory" placeholder="请选择产品分类" clearable>
              <el-option label="妆" value="妆" />
              <el-option label="械" value="械" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品69码" prop="productBarcode" style="width: 100%;">
            <el-input v-model="queryParams.productBarcode" placeholder="请输入产品69码" clearable
              @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品名称" prop="productName" style="width: 100%;">
            <el-input v-model="queryParams.productName" placeholder="请输入产品名称" clearable @keyup.enter="handleQuery" />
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

    <el-row :gutter="12" class="mb8 ">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:gift:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['system:gift:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['system:gift:export']">导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="Upload" @click="handleImport"
          v-hasPermi="['system:gift:import']">导入</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" class="right-toolbar"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="giftList" @selection-change="handleSelectionChange" stripe>
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column v-for="value in tableColumns" :key="value.prop" :label="value.label" :align="value.align"
        :prop="value.prop" show-overflow-tooltip :width="value.width || 'auto'" />
      <!-- <el-table-column label="客户名称" align="center" prop="customerName" class-name="customer-name-column" />
      <el-table-column label="产品分类" align="center" prop="productCategory" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.productCategory === '妆' ? 'primary' : 'success'">
            {{ scope.row.productCategory }}
          </el-tag>
        </template>
</el-table-column>
<el-table-column label="产品69码" align="center" prop="productBarcode" class-name="barcode-column" />
<el-table-column label="产品名称" align="center" prop="productName" class-name="product-name-column" />
<el-table-column label="产品规格" align="center" prop="productSpec" class-name="spec-column" />
<el-table-column label="零售价" align="center" prop="retailPrice" width="120">
  <template #default="scope">
          <span>
            {{ scope.row.retailPrice ? '¥' + scope.row.retailPrice : '-' }}
          </span>
        </template>
</el-table-column>
<el-table-column label="赠品价值" align="center" prop="price" width="120">
  <template #default="scope">
          <span>
            {{ scope.row.price ? '¥' + scope.row.price : '-' }}
          </span>
        </template>
</el-table-column>
<el-table-column label="折扣率" align="center" prop="discountRate" width="120">
  <template #default="scope">
          <span>
            {{ scope.row.discountRate ? (scope.row.discountRate * 100).toFixed(2) + '%' : '-' }}
          </span>
        </template>
</el-table-column> -->
      <el-table-column label="操作" align="center" width="180">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['system:gift:edit']">修改</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)"
            v-hasPermi="['system:gift:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改赠品价值清单对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="giftRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="客户编码" prop="customerCode">
          <el-input v-model="form.customerCode" placeholder="请输入客户编码" />
        </el-form-item>
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="form.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="产品分类" prop="productCategory">
          <el-select v-model="form.productCategory" placeholder="请选择产品分类">
            <el-option label="妆" value="妆" />
            <el-option label="械" value="械" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品69码" prop="productBarcode">
          <el-input v-model="form.productBarcode" placeholder="请输入产品69码" />
        </el-form-item>
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="产品规格" prop="productSpec">
          <el-input v-model="form.productSpec" placeholder="请输入产品规格" />
        </el-form-item>
        <el-form-item label="零售价" prop="retailPrice">
          <el-input v-model="form.retailPrice" placeholder="请输入零售价" type="number">
            <template #append>元</template>
          </el-input>
        </el-form-item>
        <el-form-item label="赠品价值" prop="price">
          <el-input v-model="form.price" placeholder="请输入赠品价值" type="number">
            <template #append>元</template>
          </el-input>
        </el-form-item>
        <el-form-item label="折扣率" prop="discountRate">
          <el-input v-model="form.discountRate" placeholder="请输入折扣率" type="number">
            <template #append>%</template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body>
      <el-upload ref="uploadRef" :limit="1" accept=".xlsx, .xls" :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + (upload.updateSupport ? 1 : 0)" :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" :on-error="handleFileError"
        :auto-upload="true" :show-file-list="true" drag>
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <div class="el-upload__tip">
              <el-checkbox v-model="upload.updateSupport" /> 是否更新已经存在的赠品数据
            </div>
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;"
              @click="importTemplate">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="upload.open = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Gift">
import { listGift, getGift, delGift, addGift, updateGift, importTemplate as downloadTemplate } from "@/api/pricecontractfreegift/pricecontractfreegift.js";
import { getToken } from "@/utils/auth";
import { UploadFilled } from '@element-plus/icons-vue'

const { proxy } = getCurrentInstance();

const giftList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

// 导入相关变量
const uploadRef = ref();
const upload = reactive({
  open: false,
  title: "",
  isUploading: false,
  updateSupport: false,
  headers: { Authorization: "Bearer " + getToken() },
  url: import.meta.env.VITE_APP_BASE_API + "/system/gift/importData"
});
const tableColumns = ref([
  { label: "客户编码", prop: "customerCode", align: "center", width: "200px" },
  { label: "客户名称", prop: "customerName", align: "center", width: "200px" },
  { label: "产品分类", prop: "productCategory", align: "center" },
  { label: "产品69码", prop: "productBarcode", align: "center" },
  { label: "产品名称", prop: "productName", align: "center" },
  { label: "产品规格", prop: "productSpec", align: "center" },
  { label: "零售价", prop: "retailPrice", align: "center" },
  { label: "赠品价值", prop: "price", align: "center" },
  { label: "折扣率", prop: "discountRate", align: "center" }
]);
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    customerCode: null,
    customerName: null,
    productCategory: null,
    productBarcode: null,
    productName: null,
    productSpec: null,
    retailPrice: null,
    price: null,
    discountRate: null
  },
  rules: {
    customerCode: [
      { required: true, message: "客户编码不能为空", trigger: "blur" }
    ],
    customerName: [
      { required: true, message: "客户名称不能为空", trigger: "blur" }
    ],
    productCategory: [
      { required: true, message: "产品分类不能为空", trigger: "change" }
    ],
    productBarcode: [
      { required: true, message: "产品69码不能为空", trigger: "blur" }
    ],
    productName: [
      { required: true, message: "产品名称不能为空", trigger: "blur" }
    ],
    retailPrice: [
      { required: true, message: "零售价不能为空", trigger: "blur" },
      { pattern: /^\d+(\.\d{1,6})?$/, message: "零售价格式不正确", trigger: "blur" }
    ],
    price: [
      { required: true, message: "赠品价值不能为空", trigger: "blur" },
      { pattern: /^\d+(\.\d{1,6})?$/, message: "赠品价值格式不正确", trigger: "blur" }
    ],
    discountRate: [
      { required: true, message: "折扣率不能为空", trigger: "blur" },
      { pattern: /^\d+(\.\d{1,6})?$/, message: "折扣率格式不正确", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 获取折扣率样式类 */
const getDiscountClass = (discountRate) => {
  if (!discountRate) return '';
  const rate = parseFloat(discountRate);
  if (rate < 0.5) return 'high-discount';
  if (rate < 0.8) return 'medium-discount';
  return 'low-discount';
};

/** 查询赠品价值清单列表 */
function getList () {
  loading.value = true;
  listGift(queryParams.value).then(response => {
    giftList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  }).catch(() => {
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
    customerCode: null,
    customerName: null,
    productCategory: null,
    productBarcode: null,
    productName: null,
    productSpec: null,
    retailPrice: null,
    price: null,
    discountRate: null
  };
  proxy.resetForm("giftRef");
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
  reset();
  open.value = true;
  title.value = "添加赠品价值清单";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value;
  getGift(_id).then(response => {
    form.value = response.data;
    if (form.value.discountRate) {
      form.value.discountRate = (form.value.discountRate * 100).toFixed(2);
    }
    open.value = true;
    title.value = "修改赠品价值清单";
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["giftRef"].validate(valid => {
    if (valid) {
      const submitData = { ...form.value };
      if (submitData.discountRate) {
        submitData.discountRate = (parseFloat(submitData.discountRate) / 100).toFixed(6);
      }

      if (submitData.id != null) {
        updateGift(submitData).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addGift(submitData).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除赠品价值清单编号为"' + _ids + '"的数据项？').then(function () {
    return delGift(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('system/gift/export', {
    ...queryParams.value
  }, `gift_${new Date().getTime()}.xlsx`)
}

/** 导入按钮操作 */
function handleImport () {
  upload.title = "赠品数据导入";
  upload.open = true;
  upload.updateSupport = false;
}

/** 下载模板操作 */
function importTemplate () {
  downloadTemplate().then(response => {
    proxy.download(response.msg);
  });
}

/** 文件上传中处理 */
function handleFileUploadProgress (event, file, fileList) {
  upload.isUploading = true;
}

/** 文件上传成功处理 */
function handleFileSuccess (response, file, fileList) {
  upload.open = false;
  upload.isUploading = false;
  proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", {
    dangerouslyUseHTMLString: true,
    callback: () => {
      getList();
    }
  });
}

/** 文件上传失败处理 */
function handleFileError (error) {
  upload.isUploading = false;
  proxy.$modal.msgError("导入失败：" + (error.message || "请检查文件格式或网络连接"));
}

getList();
</script>
