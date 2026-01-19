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
        </el-col> -->
        <!-- <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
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
    <calculationTable v-model:queryParams="queryParams" v-model:apiName="apiNameTable"
      @selection-change="handleSelectionChange" ref="tableRef" @submission="handleReportOpen">
      <template #productColumn="{ innerRow, outerRow }">
        <div>
          <el-button link type="primary" @click="handleAddQuote(innerRow)"
            v-if="outerRow.approvalStatus != 3 && outerRow.approvalStatus != 2">新增报价</el-button>
          <el-button link type="primary" @click="handleViewQuote(innerRow)"
            v-if="outerRow.approvalStatus != 3 && outerRow.approvalStatus != 2">查看报价</el-button>
        </div>
      </template>
      <template #productItem>
        <el-table-column label="内包材采购员" align="center" fixed="right">
          <template #default="innerScope">
            {{ innerScope.row.def3 ? JSON.parse(innerScope.row.def3).def1 : '暂无' }}
          </template>
        </el-table-column>
      </template>
    </calculationTable>
    <packPriceListVue v-model:packPriceList="packPriceList" v-model:apiName="apiName" v-model:queryMaxApi="maxdef1"
      @addQuote="handleAddPackPrice" ref="packPriceListRef" @export="handleExportQuote" @toadd="toadd">
    </packPriceListVue>
    <el-dialog v-model="dialogVisible" title="提交" width="30%" append-to-body draggable destroy-on-close>
      <span>是否确认提交?</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleReport" :loading="submitBtnLoad">
            确认
          </el-button>
        </span>
      </template>
    </el-dialog>
    <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body draggable destroy-on-close>
      <el-upload ref="uploadRef" :limit="1" accept=".xlsx, .xls" :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport + '&approvalDetailsId=' + packPriceList.id"
        :disabled="upload.isUploading" :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess"
        :auto-upload="false" drag>
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>

            <el-link type="primary" :underline="false" style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate">下载模板</el-link>

          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm" :loading="uploadLoading">确 定</el-button>
          <el-button @click="upload.open = false" :loading="uploadLoading">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Inpackprice">
import { listMain, } from "@/api/cost/calculation/main.js";
import { getMaxdef1, POSTBatchInpackprice, listNoPageInpackprice } from "@/api/cost/inpackprice";
import { approvePass, resetPackDef2 } from "@/api/cost/index.js";
import calculationTable from "../componts/calculationTable.vue";
import packPriceListVue from "../componts/packPriceList.vue";
import { getToken } from "@/utils/auth";
const { proxy } = getCurrentInstance();

const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const apiNameTable = ref(listMain)
const maxdef1 = ref(getMaxdef1)
const apiName = ref(listNoPageInpackprice)
const packPriceListRef = ref(null)
const tableRef = ref(null)
const submitBtnLoad = ref(false)
const dialogVisible = ref(false)
const info = ref({})
const uploadRef = ref(null)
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
  url: import.meta.env.VITE_APP_BASE_API + "/cost/inpackprice/importData"
});
const uploadLoading = ref(false)
const packPriceList = ref({
  open: false,
  id: null,
  title: null,
  info: {},
})
const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    params: {
      approvalNode: 2,
    },
    createTime: null,
    approvalDetailsId: null,
    materialCode: null,
    materialName: null,
    specs: null,
    minMum: null,
    purchasePrice: null,
    stepQuantity: null,
    quotePrice: null,
    quotePriceBackground: null,
    remark: null,
    approvalStatus: '0,1,2,4'
  },
});

const { queryParams } = toRefs(data);

const route = useRoute();
watch(() => route.query.approvalNo, (newVal, oldVal) => {
  console.log(route, route.query.approvalNo, 'watch');
  if (newVal) {
    queryParams.value.pageNum = 1;
    queryParams.value.approvalNo = newVal;
    queryParams.value.params.approvalNode = '2'
    tableRef.value?.getList();
  }
  handleQuery()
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
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _ids = row.id
  proxy.$modal.confirm('是否确认删除内包材报价编号为"' + _ids + '"的数据项？').then(function () {
    return delInpackprice(_ids);
  }).then(() => {
    packPriceListRef.value.getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/inpackprice/export', {
    ...queryParams.value
  }, `inpackprice_${new Date().getTime()}.xlsx`)
}
async function handleReportOpen (row, outerRow) {
  const filterList = outerRow.costEstimationProductList.filter(res => JSON.parse(res.def3).loginName === JSON.parse(row.def3).loginName)
  const isAllSame = filterList.map(item => JSON.parse(item.def3).hasSure).some(item => item != 0)
  console.log(filterList.map(item => JSON.parse(item.def3).hasSure));
  if (isAllSame) {
    proxy.$modal.msgError("请先添加内包材报价");
    return
  }
  if (row.def3) {
    // dialogVisible.value = true
    info.value = {
      params: {
        nodeId: JSON.parse(row.def3).def2,
        instanceCode: outerRow.approvalId,
        loginName: JSON.parse(row.def3).loginName
      }
    }
    await handleReport(row, outerRow)
  }
}
async function handleReport (row, outerRow) {
  submitBtnLoad.value = true
  await approvePass(info.value)
    .then(async () => {
      const idList = outerRow.costEstimationProductList.map(res => JSON.parse(res.def3).id)
      idList.forEach(async id => {
        await resetPackDef2({ id })
      })
      proxy.$modal.msgSuccess("操作成功");
      dialogVisible.value = false
      await tableRef.value.getList();
    })
    .catch((err) => {
      console.log(err);
    })
    .finally(() => {
      submitBtnLoad.value = false
    })
}
function handleAddQuote (row) {
  packPriceList.value.open = true;
  packPriceList.value.id = JSON.parse(row?.def3)?.id
  packPriceList.value.title = '新增内包材报价'
  packPriceList.value.info = row
}
function handleViewQuote (row) {
  console.log(row.def3);
  packPriceList.value.open = true;
  packPriceList.value.id = JSON.parse(row?.def3)?.id
  packPriceList.value.info = row
  packPriceList.value.title = '查看内包材报价'
}
function handleAddPackPrice (list) {
  console.log(list);
  POSTBatchInpackprice(list).then(res => {
    proxy.$modal.msgSuccess("新增成功");
    packPriceList.value.title = '查看内包材报价'
    packPriceListRef.value.getList();
    packPriceList.value.open = true;
    tableRef.value.getList();
  })
}
function toadd () {
  packPriceList.value.open = true;
  packPriceList.value.id = packPriceList.value.id
  packPriceList.value.title = '新增内包材报价'
}
function handleExportQuote () {
  upload.title = "导入内包材报价";
  upload.open = true;
}
/** 提交上传文件 */
function submitFileForm () {
  proxy.$refs["uploadRef"].submit();
};

/**文件上传中处理 */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
  uploadLoading.value = true;
};

/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  upload.open = false;
  upload.isUploading = false;
  uploadLoading.value = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", { dangerouslyUseHTMLString: true });
  packPriceListRef.value.getList();
};
/** 模版下载 */
function importTemplate () {
  proxy.download('cost/inpackprice/importTemplate', {
    ...queryParams.value
  }, `内包材报价信息模版_${new Date().getTime()}.xlsx`)
}
</script>