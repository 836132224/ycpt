<template>
  <div>
    <el-form ref="mainRef" :model="mainform" :rules="mainRules" label-width="120px">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="申请人">
            {{ userStore.userInfo.nickName }}
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="申请部门">
            {{ userStore.userInfo.dept.deptName }}
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="渠道" prop="channel">
            <el-select v-model="mainform.channel" placeholder="请选择渠道">
              <el-option v-for="dict in price_contract_channel" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="终端销售区域" prop="terminalSalesArea">
            <el-select v-model="mainform.terminalSalesArea" placeholder="请选择终端销售区域">
              <el-option v-for="dict in price_contract_terminal_sales_area" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="业务背景" prop="businessBackground">
            <el-input v-model="mainform.businessBackground" type="textarea" placeholder="请输入内容" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="上传附件" prop="priceContractApplicationMainFiles">
            <div style="display: flex;justify-content: flex-start;">
              <el-upload :action="upload.url" accept=".doc,.docx,.xlsx,.xls,.jpg,.jpeg,.png,.pdf" :auto-upload="true"
                :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" ref="uploadRef"
                :on-error="handleFileError" :headers="upload.headers" :show-file-list="false" multiple>
                <el-button type="primary" icon="Upload" :loading="uploadLoading"></el-button>
              </el-upload>
            </div>
          </el-form-item>
        </el-col>

      </el-row>
      <div style="display: flex;flex-wrap: wrap;max-height: 10vh;overflow-y: auto;">
        <div v-for="(value, index) in mainform.priceContractApplicationMainFiles" style="margin:10px  10px;">
          <div class="preview">
            <div class="preview-file">
              <img :src="FileIcon" alt="" style="width: 20px;height: 20px;">
              <span>{{ value.def1 }}</span>
            </div>
            <div class="preview-button">
              <el-icon @click="handlePreview(value)" class="preview-button-item">
                <View />
              </el-icon>
              <el-icon @click="handleDownload(value)" class="preview-button-item">
                <Download />
              </el-icon>
              <el-icon @click="handleDelete(index)" class="preview-button-item">
                <Delete />
              </el-icon>
            </div>
          </div>
        </div>
      </div>
    </el-form>
    <el-row :gutter="10" class="mb8" style="margin-top: 10px;">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain icon="CircleCheck" @click="handleSubmit('submit')">提交机制</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Cpu" @click="handleSubmit('calculate')">测算机制</el-button>
      </el-col>
    </el-row>
    <vueOffice v-model:officePreview="officePreview"></vueOffice>
  </div>
</template>
<script setup>
import FileIcon from '@/assets/icons/file.png';
import vueOffice from "../../cost/componts/vueOffice.vue";
import useUserStore from '@/store/modules/user'
import { getToken } from "@/utils/auth";

const userStore = useUserStore()


const emit = defineEmits(['addMain', 'submitForm']);
const { proxy } = getCurrentInstance();

const { price_contract_channel, price_contract_terminal_sales_area, } = proxy.useDict('price_contract_channel', 'price_contract_terminal_sales_area');
const prevListVisible = ref(false)
// const prevType = ref('view')
const officePreview = ref({
  open: false,
  docxFile: null,
  fileType: null,
  imageOpen: false,
  currprevImg: []
})
const mainform = ref({
  channel: '',
  terminalSalesArea: '',
  businessBackground: '',
  priceContractApplicationMainFiles: []
});
const mainRules = ref({
  channel: [{ required: true, message: '请选择渠道', trigger: 'change' }],
  terminalSalesArea: [{ required: true, message: '请选择终端销售区域', trigger: 'change' }],
  businessBackground: [{ required: true, message: '请输入业务背景', trigger: 'blur' }],
});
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
const handleAdd = () => {
  proxy.$refs.mainRef.validate((valid) => {
    if (valid) {
      emit('addMain', mainform.value);
    }
  });
};
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
  uploadLoading.value = true;
};
/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  uploadLoading.value = true
  if (response.code == 200) {
    console.log(response);

    let obj = {}
    obj.fileSuffix = response.fileSuffix;
    obj.fileType = response.fileType;
    obj.filePath = response.url;
    obj.def1 = response.originalFilename;
    mainform.value.priceContractApplicationMainFiles.push(obj);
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
async function handlePreview (row) {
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
  officePreview.value.docxFile = await proxy.createBlobUrl(row.filePath)
}
function handleClose () {
  prevListVisible.value = false;
}
async function handleDownload (row) {
  const filePath = await proxy.createBlobUrl(row.filePath)
  window.open(filePath)
}
function handleDelete (index) {
  mainform.value.priceContractApplicationMainFiles.splice(index, 1);
}

function handleSubmit (type) {
  proxy.$refs.mainRef.validate((valid) => {
    if (valid) {
      emit('submitForm', type);
    }
  });
}
</script>
<style scoped lang="scss">
.preview {
  position: relative;
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  background: var(--el-color-primary-light-9);
  border-radius: 5px;
  cursor: pointer;

  &:hover {
    .preview-button {
      opacity: 1;
    }
  }
}

.preview-file {
  padding: 5px 10px;
  display: flex;
  align-items: center;
  font-size: 14px;
  color: var(--el-color-primary);
}

.preview-button {
  opacity: 0;
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;

  &-item {
    height: 100%;
    flex: 1;
    text-align: center;
    color: #fff;
    background: #64646494;

    &:hover {
      background: #00000094;
    }
  }
}
</style>
