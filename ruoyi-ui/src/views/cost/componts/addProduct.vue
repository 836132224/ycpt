<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-form-item label="产品名称" prop="productName">
          <el-tooltip class="box-item" effect="customized" content="请填写产品注册或备案标准名称" placement="top">
            <el-input v-model.trim="formValue.productName" placeholder="请输入产品名称" clearable />
          </el-tooltip>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="产品简称" prop="productShotName">
          <el-tooltip class="box-item" effect="customized" content="填写内部约定俗成或市场推广使用的产品简称（例如：胶原棒2.0，大水膜）,非必填"
            placement="top">
            <el-input v-model.trim="formValue.productShotName" placeholder="请输入产品简称" clearable />
          </el-tooltip>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="产品编码" prop="productCode">
          <el-input v-model.trim="formValue.productCode" placeholder="请输入产品的标准69码" clearable />
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="规格" prop="specs">
          <el-tooltip class="box-item" effect="customized"
            content="请清晰、准确地描述产品规格。<strong>一个产品仅限填写一种规格，如需填写多种规格，请继续添加产品。</strong>格式范例：50g/瓶/盒，25g*5片/盒，（650mg+20ml）*7片/盒"
            placement="top" raw-content>
            <el-input v-model.trim="formValue.specs" placeholder="请输入规格" clearable />
          </el-tooltip>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="计量单位" prop="baseUnit">
          <el-tooltip class="box-item" effect="customized" content="请按产品的最终包装形态选择，如：盒/片/杯/瓶/支/套/桶等" placement="top">
            <el-select v-model.trim="formValue.baseUnit" placeholder="请选择计量单位" clearable>
              <el-option v-for="dict in baseUnitList" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-tooltip>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="建议零售价" prop="msrp">
          <el-tooltip class="box-item" effect="customized" content="如有确定的官方零售价，请填写该价格；如无，则填写最接近的预估零售价。" placement="top">
            <el-input v-model.trim="formValue.msrp" placeholder="请输入建议零售价" clearable />
          </el-tooltip>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="零售价区间" prop="msrpRange">
          <el-tooltip class="box-item" effect="customized" content="仅在无法确定建议零售价时填写。格式范例：650-700元" placement="top">
            <el-input v-model.trim="formValue.msrpRange" placeholder="请输入建议零售价区间" clearable />
          </el-tooltip>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="产品等级" prop="productGrade">
          <el-tooltip class="box-item" effect="customized" content="根据内部评定标准，选择产品等级：S/A/B" placement="top">
            <el-input v-model.trim="formValue.productGrade" placeholder="请输入产品等级" clearable />
          </el-tooltip>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="主控渠道" prop="mainControlChannel">
          <el-tooltip class="box-item" effect="customized" content="填写该产品核心销售的渠道名称（例如：电商/CSKA/OTC/院线/问壹声/新零售/启原/巨悠）"
            placement="top">
            <el-input v-model.trim="formValue.mainControlChannel" placeholder="请输入主控渠道" clearable />
          </el-tooltip>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="预计上市时间" prop="expectedTime">
          <el-date-picker clearable v-model="formValue.expectedTime" type="date" value-format="YYYY-MM-DD"
            placeholder="请选择最为可行的产品上市销售日期" style="width: 100%">
          </el-date-picker>
        </el-form-item>
      </el-col>
      <!-- <el-col :span="6">
        <el-form-item label="预估成本" prop="estimatedCost">
          <el-tooltip class="box-item" effect="customized" content="请填写预估成本或目标成本，为产品的直接材料、包材、生产工费成本总计。" placement="top">
            <el-input v-model.trim="formValue.estimatedCost" placeholder="请输入预估成本" clearable />
          </el-tooltip>
        </el-form-item>
      </el-col> -->
      <el-col :span="6">
        <el-form-item label="生产企业" prop="subject">
          <el-select v-model.trim="formValue.subject" placeholder="请选择生产企业" clearable>
            <el-option v-for="dict in subject" :key="dict.value" :label="dict.label" :value="dict.value"></el-option>
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="测算场景" prop="scene">
          <el-select v-model.trim="formValue.scene" placeholder="请选择测算场景" clearable>
            <el-option v-for="dict in scene" :key="dict.value" :label="dict.label" :value="dict.value"></el-option>
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>
    <el-form-item label="包装结构图" prop="costEstimationProductFileList">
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
    </el-form-item>
    <imgLists v-model:fileList="formValue.costEstimationProductFileList"
      v-if="formValue.costEstimationProductFileList.length > 0">
    </imgLists>
  </div>
</template>
<script setup>
import imgLists from "./imgLists.vue";
import { getBipDW } from "@/api/cost/index";
import { getToken } from "@/utils/auth";
import { watch } from "vue";

const { proxy } = getCurrentInstance();
const { scene, subject } = proxy.useDict('scene', 'subject');
const emit = defineEmits(['submitForm']);

// const openModel = defineModel('open', { type: Boolean, required: true });
const titleModel = defineModel('title', { type: String, default: '' });
const formModel = defineModel('form', { type: Object, default: () => ({}) });
const formValue = ref({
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
})
// console.log(formModel.value, 'formModel');
watch(() => formModel.value, (newVal, oldVal) => {
  console.log(newVal, oldVal, 'formModel.value');
  formValue.value = newVal
}, { immediate: true, deep: true })
const uploadLoading = ref(false)
const baseUnitList = ref([])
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
async function getBipDWList () {
  const res = await getBipDW()
  baseUnitList.value = res.data.map(res => {
    return {
      label: res.name,
      value: res.name
    }
  })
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