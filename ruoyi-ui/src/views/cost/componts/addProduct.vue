<template>
  <div>
    <el-dialog :title="titleModel" v-model="openModel" width="60%" append-to-body draggable destroy-on-close
      :before-close="handleClose">
      <el-form ref="productRef" :model="formModel" :rules="rules" label-width="100px"
        style="max-height: 70vh;overflow-y: auto;overflow-x: hidden;">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="产品编码" prop="productCode">
              <el-input v-model="formModel.productCode" placeholder="请输入产品编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品简称" prop="productShotName">
              <el-input v-model="formModel.productShotName" placeholder="请输入产品简称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="formModel.productName" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格" prop="specs">
              <el-input v-model="formModel.specs" placeholder="请输入规格" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="建议零售价" prop="msrp">
              <el-input v-model="formModel.msrp" placeholder="请输入建议零售价" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品等级" prop="productGrade">
              <el-input v-model="formModel.productGrade" placeholder="请输入产品等级" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="主控渠道" prop="mainControlChannel">
              <el-input v-model="formModel.mainControlChannel" placeholder="请输入主控渠道" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计上市时间" prop="expectedTime">
              <el-date-picker clearable v-model="formModel.expectedTime" type="date" value-format="YYYY-MM-DD"
                placeholder="请选择预计上市时间" style="width: 100%">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预估成本" prop="estimatedCost">
              <el-input v-model="formModel.estimatedCost" placeholder="请输入预估成本" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主体" prop="subject">
              <el-select v-model="formModel.subject" placeholder="请选择主体">
                <el-option v-for="dict in subject" :key="dict.value" :label="dict.label"
                  :value="dict.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="测算场景" prop="scene">
              <el-select v-model="formModel.scene" placeholder="请选择测算场景">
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
        <imgLists v-model:fileList="formModel.costEstimationProductFileList">
        </imgLists>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import imgLists from "./imgLists.vue";
import { getToken } from "@/utils/auth";

const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');
const emit = defineEmits(['submitForm']);

const openModel = defineModel('open', { type: Boolean, required: true });
const titleModel = defineModel('title', { type: String, default: '' });
const formModel = defineModel('form', { type: Object, default: () => ({}) });
const uploadLoading = ref(false)
const validateRoi = (rule, value, callback) => {
  const regex = /^\d+(\.\d{1,3})?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留三位'));
  } else {
    callback()
  }
}
const rules = ref({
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
})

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

function handleClose () {
  openModel.value = false;
  reset();
}
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
  uploadLoading.value = true;
};
/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  if (response.code == 200) {
    let obj = {}
    obj.fileSuffix = response.fileSuffix;
    obj.fileType = response.fileType;
    obj.filePath = response.url;
    formModel.value.costEstimationProductFileList.push(obj);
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

// 取消按钮
function cancel () {
  openModel.value = false;
  reset();
}

// 表单重置
function reset () {
  formModel.value = {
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
/** 提交按钮 */
function submitForm () {
  proxy.$refs["productRef"].validate(valid => {
    if (valid) {
      if (formModel.value.id != null) {
        emit('submitForm', formModel.value);
      } else {
        emit('submitForm', formModel.value);
      }
    }
  });
}
</script>
