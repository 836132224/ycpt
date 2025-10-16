<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px" class="search-form">
      <el-form-item label="客户编码" prop="customerCode" class="search-item">
        <el-input
          v-model="queryParams.customerCode"
          placeholder="请输入客户编码"
          clearable
          @keyup.enter="handleQuery"
          class="search-input"
        />
      </el-form-item>
      <el-form-item label="客户名称" prop="customerName" class="search-item">
        <el-input
          v-model="queryParams.customerName"
          placeholder="请输入客户名称"
          clearable
          @keyup.enter="handleQuery"
          class="search-input"
        />
      </el-form-item>
      <el-form-item label="产品分类" prop="productCategory" class="search-item">
        <el-select v-model="queryParams.productCategory" placeholder="请选择产品分类" clearable class="search-select" style="width: 100px;">
          <el-option label="妆" value="妆" />
          <el-option label="械" value="械" />
        </el-select>
      </el-form-item>
      <el-form-item label="产品69码" prop="productBarcode" class="search-item">
        <el-input
          v-model="queryParams.productBarcode"
          placeholder="请输入产品69码"
          clearable
          @keyup.enter="handleQuery"
          class="search-input"
        />
      </el-form-item>
      <el-form-item label="产品名称" prop="productName" class="search-item">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入产品名称"
          clearable
          @keyup.enter="handleQuery"
          class="search-input"
        />
      </el-form-item>
      <el-form-item class="search-actions">
        <el-button type="primary" icon="Search" @click="handleQuery" class="search-btn">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery" class="reset-btn">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="12" class="mb8 operation-row">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['system:gift:add']"
          class="add-btn"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:gift:edit']"
          class="edit-btn"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:gift:remove']"
          class="delete-btn"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['system:gift:export']"
          class="export-btn"
        >导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="Upload"
          @click="handleImport"
          v-hasPermi="['system:gift:import']"
          class="import-btn"
        >导入</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" class="right-toolbar"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="giftList" @selection-change="handleSelectionChange" class="data-table" stripe>
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="序号" align="center" width="80" class-name="id-column">
        <template #default="scope">
          {{ scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="客户编码" align="center" prop="customerCode" class-name="customer-code-column" />
      <el-table-column label="客户名称" align="center" prop="customerName" class-name="customer-name-column" />
      <el-table-column label="产品分类" align="center" prop="productCategory" width="100">
        <template #default="scope">
          <el-tag 
            :type="scope.row.productCategory === '妆' ? 'primary' : 'success'" 
            effect="dark"
            class="category-tag"
          >
            {{ scope.row.productCategory }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="产品69码" align="center" prop="productBarcode" class-name="barcode-column" />
      <el-table-column label="产品名称" align="center" prop="productName" class-name="product-name-column" />
      <el-table-column label="产品规格" align="center" prop="productSpec" class-name="spec-column" />
      <el-table-column label="零售价" align="center" prop="retailPrice" width="120">
        <template #default="scope">
          <span class="price-text retail-price">
            {{ scope.row.retailPrice ? '¥' + scope.row.retailPrice : '-' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="赠品价值" align="center" prop="price" width="120">
        <template #default="scope">
          <span class="price-text gift-price">
            {{ scope.row.price ? '¥' + scope.row.price : '-' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="折扣率" align="center" prop="discountRate" width="120">
        <template #default="scope">
          <span class="discount-rate" :class="getDiscountClass(scope.row.discountRate)">
            {{ scope.row.discountRate ? (scope.row.discountRate * 100).toFixed(2) + '%' : '-' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="180" class-name="small-padding fixed-width action-column">
        <template #default="scope">
          <el-button 
            link 
            type="primary" 
            icon="Edit" 
            @click="handleUpdate(scope.row)" 
            v-hasPermi="['system:gift:edit']"
            class="table-edit-btn"
          >修改</el-button>
          <el-button 
            link 
            type="danger" 
            icon="Delete" 
            @click="handleDelete(scope.row)" 
            v-hasPermi="['system:gift:remove']"
            class="table-delete-btn"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
      class="custom-pagination"
    />

    <!-- 添加或修改赠品价值清单对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body class="form-dialog">
      <el-form ref="giftRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="客户编码" prop="customerCode" class="form-item">
          <el-input v-model="form.customerCode" placeholder="请输入客户编码" class="form-input" />
        </el-form-item>
        <el-form-item label="客户名称" prop="customerName" class="form-item">
          <el-input v-model="form.customerName" placeholder="请输入客户名称" class="form-input" />
        </el-form-item>
        <el-form-item label="产品分类" prop="productCategory" class="form-item">
          <el-select v-model="form.productCategory" placeholder="请选择产品分类" class="form-select">
            <el-option label="妆" value="妆" />
            <el-option label="械" value="械" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品69码" prop="productBarcode" class="form-item">
          <el-input v-model="form.productBarcode" placeholder="请输入产品69码" class="form-input" />
        </el-form-item>
        <el-form-item label="产品名称" prop="productName" class="form-item">
          <el-input v-model="form.productName" placeholder="请输入产品名称" class="form-input" />
        </el-form-item>
        <el-form-item label="产品规格" prop="productSpec" class="form-item">
          <el-input v-model="form.productSpec" placeholder="请输入产品规格" class="form-input" />
        </el-form-item>
        <el-form-item label="零售价" prop="retailPrice" class="form-item">
          <el-input v-model="form.retailPrice" placeholder="请输入零售价" type="number" class="price-input">
            <template #append>元</template>
          </el-input>
        </el-form-item>
        <el-form-item label="赠品价值" prop="price" class="form-item">
          <el-input v-model="form.price" placeholder="请输入赠品价值" type="number" class="price-input">
            <template #append>元</template>
          </el-input>
        </el-form-item>
        <el-form-item label="折扣率" prop="discountRate" class="form-item">
          <el-input v-model="form.discountRate" placeholder="请输入折扣率" type="number" class="discount-input">
            <template #append>%</template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel" class="cancel-btn">取 消</el-button>
          <el-button type="primary" @click="submitForm" class="submit-btn">确 定</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 导入对话框 -->
    <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body class="upload-dialog">
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + (upload.updateSupport ? 1 : 0)"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :on-error="handleFileError"
        :auto-upload="true"
        :show-file-list="true"
        drag
        class="upload-area"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <div class="el-upload__tip">
              <el-checkbox v-model="upload.updateSupport" /> 是否更新已经存在的赠品数据
            </div>
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;" @click="importTemplate" class="template-link">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="upload.open = false" class="close-btn">关 闭</el-button>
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
function getList() {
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
function cancel() {
  open.value = false;
  reset();
}

// 表单重置
function reset() {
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
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加赠品价值清单";
}

/** 修改按钮操作 */
function handleUpdate(row) {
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
function submitForm() {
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
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除赠品价值清单编号为"' + _ids + '"的数据项？').then(function() {
    return delGift(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('system/gift/export', {
    ...queryParams.value
  }, `gift_${new Date().getTime()}.xlsx`)
}

/** 导入按钮操作 */
function handleImport() {
  upload.title = "赠品数据导入";
  upload.open = true;
  upload.updateSupport = false;
}

/** 下载模板操作 */
function importTemplate() {
  downloadTemplate().then(response => {
    proxy.download(response.msg);
  });
}

/** 文件上传中处理 */
function handleFileUploadProgress(event, file, fileList) {
  upload.isUploading = true;
}

/** 文件上传成功处理 */
function handleFileSuccess(response, file, fileList) {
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
function handleFileError(error) {
  upload.isUploading = false;
  proxy.$modal.msgError("导入失败：" + (error.message || "请检查文件格式或网络连接"));
}

getList();
</script>

<style scoped>
.app-container {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4efe9 100%);
  min-height: 100vh;
}

/* 搜索区域美化 */
.search-form {
  background: rgba(255, 255, 255, 0.95);
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 16px;
  border: 1px solid #e8f4ff;
}

.search-item {
  margin-bottom: 16px;
}

.search-item :deep(.el-form-item__label) {
  color: #409eff;
  font-weight: 600;
  font-size: 14px;
}

.search-input :deep(.el-input__inner) {
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  transition: all 0.3s ease;
  background: #f8fafc;
}

.search-input :deep(.el-input__inner:focus) {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.search-select :deep(.el-select__wrapper) {
  border-radius: 8px;
  background: #f8fafc;
}

.search-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.search-btn {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border: none;
  border-radius: 8px;
  color: white;
  font-weight: 600;
  transition: all 0.3s ease;
}

.search-btn:hover {
  background: linear-gradient(135deg, #66b1ff 0%, #409eff 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.reset-btn {
  background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%);
  border: none;
  border-radius: 8px;
  color: white;
  font-weight: 600;
  transition: all 0.3s ease;
}

.reset-btn:hover {
  background: linear-gradient(135deg, #a6a9ad 0%, #909399 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(144, 147, 153, 0.3);
}

/* 操作按钮区域美化 */
.operation-row {
  background: rgba(255, 255, 255, 0.95);
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 16px;
  border: 1px solid #e8f4ff;
}

.add-btn {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
  color: white;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.add-btn:hover {
  background: linear-gradient(135deg, #85ce61 0%, #67c23a 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
}

.edit-btn {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border: none;
  color: white;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.edit-btn:hover {
  background: linear-gradient(135deg, #66b1ff 0%, #409eff 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.delete-btn {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
  border: none;
  color: white;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.delete-btn:hover {
  background: linear-gradient(135deg, #f78989 0%, #f56c6c 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.3);
}

.export-btn {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  border: none;
  color: white;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.export-btn:hover {
  background: linear-gradient(135deg, #ebb563 0%, #e6a23c 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(230, 162, 60, 0.3);
}

.import-btn {
  background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%);
  border: none;
  color: white;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.import-btn:hover {
  background: linear-gradient(135deg, #a6a9ad 0%, #909399 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(144, 147, 153, 0.3);
}

/* 表格美化 */
.data-table {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  border: 1px solid #e8f4ff;
}

.data-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
}

.data-table :deep(.el-table__header th) {
  background: transparent;
  color: white;
  font-weight: 600;
  font-size: 14px;
}

.data-table :deep(.el-table__body tr:hover > td) {
  background-color: #f0f9ff !important;
}

/* 表格列颜色美化 */
.id-column :deep(.cell) {
  color: #909399;
  font-weight: 600;
}

.customer-code-column :deep(.cell) {
  color: #409eff;
  font-weight: 500;
}

.customer-name-column :deep(.cell) {
  color: #67c23a;
  font-weight: 500;
}

.barcode-column :deep(.cell) {
  color: #e6a23c;
  font-weight: 500;
}

.product-name-column :deep(.cell) {
  color: #f56c6c;
  font-weight: 500;
}

.spec-column :deep(.cell) {
  color: #909399;
  font-weight: 500;
}

.action-column :deep(.cell) {
  color: #409eff;
}

/* 标签美化 */
.category-tag {
  font-weight: bold;
  border-radius: 12px;
  border: none;
  font-size: 12px;
  padding: 4px 8px;
}

/* 价格样式美化 */
.price-text {
  font-weight: bold;
  font-size: 14px;
  padding: 4px 8px;
  border-radius: 6px;
}

.retail-price {
  background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
  color: #f56c6c;
  border: 1px solid #fbc4c4;
}

.gift-price {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  color: #409eff;
  border: 1px solid #bae0ff;
}

/* 折扣率样式美化 */
.discount-rate {
  font-weight: bold;
  padding: 6px 10px;
  border-radius: 8px;
  font-size: 13px;
  border: 1px solid;
}

.high-discount {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  color: #409eff;
  border-color: #bae0ff;
}

.medium-discount {
  background: linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%);
  color: #e6a23c;
  border-color: #f5dab1;
}

.low-discount {
  background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
  color: #f56c6c;
  border-color: #fbc4c4;
}

/* 表格操作按钮美化 */
.table-edit-btn {
  color: #409eff;
  font-weight: 500;
  transition: all 0.3s ease;
}

.table-edit-btn:hover {
  color: #66b1ff;
  transform: scale(1.05);
}

.table-delete-btn {
  color: #f56c6c;
  font-weight: 500;
  transition: all 0.3s ease;
}

.table-delete-btn:hover {
  color: #f78989;
  transform: scale(1.05);
}

/* 分页美化 */
.custom-pagination {
  background: rgba(255, 255, 255, 0.95);
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-top: 16px;
  border: 1px solid #e8f4ff;
}

.custom-pagination :deep(.btn-prev),
.custom-pagination :deep(.btn-next),
.custom-pagination :deep(.number) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.custom-pagination :deep(.number:hover) {
  color: #409eff;
  background: #f0f9ff;
}

.custom-pagination :deep(.number.active) {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: white;
  border: none;
}

/* 对话框美化 */
.form-dialog,
.upload-dialog {
  border-radius: 16px;
  overflow: hidden;
}

.form-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  margin: 0;
  padding: 20px;
}

.form-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
  font-size: 18px;
}

.form-item :deep(.el-form-item__label) {
  color: #409eff;
  font-weight: 600;
  font-size: 14px;
}

.form-input :deep(.el-input__inner),
.form-select :deep(.el-select__wrapper) {
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  transition: all 0.3s ease;
  background: #f8fafc;
}

.form-input :deep(.el-input__inner:focus),
.form-select :deep(.el-select__wrapper.is-focused) {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.price-input :deep(.el-input-group__append) {
  background: #409eff;
  color: white;
  border: none;
  border-radius: 0 8px 8px 0;
}

.discount-input :deep(.el-input-group__append) {
  background: #67c23a;
  color: white;
  border: none;
  border-radius: 0 8px 8px 0;
}

.cancel-btn {
  background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%);
  border: none;
  color: white;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  background: linear-gradient(135deg, #a6a9ad 0%, #909399 100%);
  transform: translateY(-1px);
}

.submit-btn {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  border: none;
  color: white;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #85ce61 0%, #67c23a 100%);
  transform: translateY(-1px);
}

/* 上传区域美化 */
.upload-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  margin: 0;
  padding: 20px;
}

.upload-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
  font-size: 18px;
}

.upload-area :deep(.el-upload-dragger) {
  border: 2px dashed #409eff;
  border-radius: 12px;
  background: #f0f9ff;
  transition: all 0.3s ease;
}

.upload-area :deep(.el-upload-dragger:hover) {
  border-color: #67c23a;
  background: #f0f9ff;
}

.template-link {
  color: #409eff !important;
  font-weight: 500;
}

.close-btn {
  background: linear-gradient(135deg, #909399 0%, #a6a9ad 100%);
  border: none;
  color: white;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: linear-gradient(135deg, #a6a9ad 0%, #909399 100%);
  transform: translateY(-1px);
}

.el-upload__tip {
  line-height: 1.5;
  color: #606266;
}

.text-center {
  text-align: center;
}
</style>