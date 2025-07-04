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

    <!-- 添加或修改产品基本信息对话框 -->
    <el-dialog :title="title" v-model="open" width="60%" append-to-body draggable destroy-on-close>
      <el-form ref="productRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="产品编码" prop="productCode">
              <el-input v-model="form.productCode" placeholder="请输入产品编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品简称" prop="productShotName">
              <el-input v-model="form.productShotName" placeholder="请输入产品简称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="form.productName" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格" prop="specs">
              <el-input v-model="form.specs" placeholder="请输入规格" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="建议零售价" prop="msrp">
              <el-input v-model="form.msrp" placeholder="请输入建议零售价" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品等级" prop="productGrade">
              <el-input v-model="form.productGrade" placeholder="请输入产品等级" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="主控渠道" prop="mainControlChannel">
              <el-input v-model="form.mainControlChannel" placeholder="请输入主控渠道" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计上市时间" prop="expectedTime">
              <el-date-picker clearable v-model="form.expectedTime" type="date" value-format="YYYY-MM-DD"
                placeholder="请选择预计上市时间" style="width: 100%">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预估成本" prop="estimatedCost">
              <el-input v-model="form.estimatedCost" placeholder="请输入预估成本" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主体" prop="subject">
              <el-select v-model="form.subject" placeholder="请选择主体">
                <el-option v-for="dict in subject" :key="dict.value" :label="dict.label"
                  :value="dict.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="测算场景" prop="scene">
              <el-select v-model="form.scene" placeholder="请选择测算场景">
                <el-option v-for="dict in scene" :key="dict.value" :label="dict.label" :value="dict.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="center">产品包装结构图附件信息</el-divider>
        <el-form-item label="包装结构图" prop="costEstimationProductFileList">
          <el-upload :action="upload.url" accept=".doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf" :auto-upload="true"
            :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" ref="uploadRef"
            :on-error="handleFileError" :headers="upload.headers" :show-file-list="false">
            <el-button type="primary" :loading="upload.isUploading">添加包装结构图</el-button>
            <template #tip>
              <div class="el-upload__tip text-red">
                仅支持上传文件后缀为.doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf格式文件
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-row :gutter="20" style="margin-top: 10px;">
          <el-col :xs="24" :sm="24" :md="12" :lg="6" :xl="3"
            v-for="(picture, index) in form.costEstimationProductFileList" :key="index" class="imgbox">
            <el-image style="aspect-ratio: 1 / 1;width: 100%;border-radius: 10px;" :src="picture.filePath" fit="cover"
              v-if="isImageFile(picture)" @click="handlePictureCardPreview(picture, index)" />
            <img style="aspect-ratio: 1 / 1;width: 100%;border-radius: 10px;" :src="getFileIcon(picture.fileType)"
              fit="cover" v-else @click="handlePreview(picture)" />
            <div class="delimg" @click="handleRemove(picture, index)">
              <el-icon color="#409EFC" :size="20">
                <CloseBold />
              </el-icon>
            </div>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <el-image-viewer :url-list="currprevImg" :initial-index="0" v-if="imageView"
      @close="closeImageView"></el-image-viewer>
    <vueOffice v-model:officePreview="officePreview"></vueOffice>
    <el-dialog v-model="prevListVisible" title="包装结构图缩略图" width="80%" :before-close="handleClose">
      <el-row :gutter="20" style="margin-top: 10px;">
        <el-col :xs="24" :sm="24" :md="12" :lg="6" :xl="3" v-for="(picture, index) in prevList" :key="index"
          class="imgbox">
          <el-image style="aspect-ratio: 1 / 1;width: 100%;border-radius: 10px;" :src="picture.filePath" fit="cover"
            v-if="isImageFile(picture)" @click="handlePictureCardPreview(picture, index)" />
          <img style="aspect-ratio: 1 / 1;width: 100%;border-radius: 10px;" :src="getFileIcon(picture.fileType)"
            fit="cover" v-else @click="handlePreview(picture)" />
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script setup name="Product">
import vueOffice from "../componts/vueOffice.vue";
import { listProduct, getProduct, delProduct, addProduct, updateProduct, addApprovalDetails } from "@/api/cost/product";
import { getToken } from "@/utils/auth";
import PdfIcon from '@/assets/icons/Pdf.png';
import ExcelIcon from '@/assets/icons/EXCEL.png';
import WordIcon from '@/assets/icons/WORD.png';
import DefaultIcon from '@/assets/icons/file_common.png';
const validateRoi = (rule, value, callback) => {
  const regex = /^\d+(\.\d{1,3})?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留三位'));
  } else {
    callback()
  }
}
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
const uploadRef = ref(null);
const imageView = ref(false)
const currprevImg = ref([])
const tableRef = ref(null)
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
const uploadLoading = ref(false)
const officePreview = ref({
  open: false,
  docxFile: null,
  fileType: null
})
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
  rules: {
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
    productCode: [
      { required: true, message: "产品编码不能为空", trigger: "blur" }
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
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询产品基本信息列表 */
function getList () {
  loading.value = true;
  listProduct(queryParams.value).then(response => {
    productList.value = response.rows;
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
function submitForm () {
  proxy.$refs["productRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateProduct(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addProduct(form.value).then(response => {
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
/**文件上传中处理 */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
  uploadLoading.value = true;
};
function handleClick (row) {
  prevListVisible.value = true
  prevList.value = row.costEstimationProductFileList
}
function handleClose () { prevListVisible.value = false }

/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  console.log(response);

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

function handleFileError (error, uploadFile, uploadFiles) {
  proxy.$modal.msgError(error.msg);
  upload.isUploading = false;
  uploadLoading.value = false;
}
function handlePictureCardPreview (file, index) {
  currprevImg.value[0] = file.filePath;
  imageView.value = true
}
function closeImageView () {
  imageView.value = false
}
function handleRemove (picture, index) {
  form.value.costEstimationProductFileList.splice(index, 1);
}
const isImageFile = (picture) => {
  return picture?.fileType?.startsWith('image/')
}
const fileIcons = {
  'application/pdf': PdfIcon,
  'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ExcelIcon,
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document': WordIcon,
  'default': DefaultIcon
};

// 获取文件图标
const getFileIcon = (fileType) => {
  return fileIcons[fileType] || fileIcons.default;
};

function handlePreview (row) {
  if (row.fileType.includes('sheet')) {
    officePreview.value.fileType = 'excel';
  } else if (row.fileType.includes('document')) {
    officePreview.value.fileType = 'word';
  } else if (row.fileType.includes('pdf')) {
    officePreview.value.fileType = 'pdf';
  } else {
    proxy.$modal.msgError('暂不支持此文件格式预览');
    return
  }
  officePreview.value.open = true;
  officePreview.value.docxFile = row.filePath;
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
