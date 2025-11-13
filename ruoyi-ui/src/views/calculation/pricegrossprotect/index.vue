<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="客户编码" prop="customerCode">
        <el-input v-model="queryParams.customerCode" placeholder="请输入客户编码" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="客户名称" prop="customerName">
        <el-input v-model="queryParams.customerName" placeholder="请输入客户名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="渠道" prop="channel">
        <el-input v-model="queryParams.channel" placeholder="请输入渠道" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="客户简称" prop="customerSimpleName">
        <el-input v-model="queryParams.customerSimpleName" placeholder="请输入客户简称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd"
          v-hasPermi="['system:mapping:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['system:mapping:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['system:mapping:export']">导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="Upload" @click="handleImport"
          v-hasPermi="['system:mapping:import']">导入</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="mappingList" @selection-change="handleSelectionChange"
      height="calc(100vh - 400px)">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column v-for="value in tableColumns" :key="value.prop" :prop="value.prop" :label="value.label"
        :width="value.width" show-overflow-tooltip align="center" :fixed="value.fixed">
        <template #default="scope">
          {{ value.formatter(scope.row[value.prop]) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" fixed="right" width="180">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['system:mapping:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
            v-hasPermi="['system:mapping:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改毛保比例映射对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="mappingRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="客户编码" prop="customerCode">
          <el-input v-model.trim="form.customerCode" placeholder="请输入客户编码" :disabled="isUpdateForm" />
        </el-form-item>
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model.trim="form.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="渠道" prop="channel">
          <el-select v-model="form.channel" placeholder="请选择渠道" clearable>
            <el-option v-for="dict in price_contract_channel" :key="dict.value" :label="dict.label"
              :value="dict.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="规则" prop="rule">
          <el-input v-model.trim="form.rule" placeholder="请输入规则" />
        </el-form-item>
        <el-form-item label="客户简称" prop="customerSimpleName">
          <el-input v-model.trim="form.customerSimpleName" placeholder="请输入客户简称" />
        </el-form-item>
        <el-form-item label="经销商毛保比例" prop="dealerGrossPercent">
          <el-input v-model.trim="form.dealerGrossPercent" placeholder="请输入经销商毛保比例" type="number">
            <template #suffix>
              %
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="渠道商毛保比例" prop="channelGrossPercent">
          <el-input v-model.trim="form.channelGrossPercent" placeholder="请输入渠道商毛保比例" type="number">
            <template #suffix>
              %
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body>
      <el-upload ref="uploadRef" :limit="1" accept=".xlsx, .xls" :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport" :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" :auto-upload="false" drag>
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link type="primary" :underline="false" style="font-size: 12px; vertical-align: baseline;"
              @click="downloadTemplate">下载模板</el-link>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
          <el-button @click="upload.open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Mapping">
import { getToken } from "@/utils/auth";
import { listMapping, getMapping, delMapping, addMapping, updateMapping } from "@/api/pricegrossprotect/pricegrossprotect.js";

const { proxy } = getCurrentInstance();
const { price_contract_channel } = proxy.useDict('price_contract_channel');
const mappingList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const isUpdateForm = ref(false); // 用于标识是否为更新表单

// 导入参数
const upload = ref({
  // 是否显示弹出层
  open: false,
  // 弹出层标题
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/system/mapping/importData"
});
const tableColumns = ref([
  { prop: "customerCode", label: "客户编码", width: "180px", fixed: "left", formatter: (v) => v },
  { prop: "customerName", label: "客户名称", width: "300px", formatter: (v) => v },
  { prop: "channel", label: "渠道", width: "200px", formatter: (v) => v },
  { prop: "rule", label: "规则", formatter: (v) => v },
  { prop: "customerSimpleName", label: "客户简称", width: "200px", formatter: (v) => v },
  { prop: "dealerGrossPercent", label: "经销商毛保比例", width: "120px", formatter: (v) => (v * 100).toFixed(1) + '%' },
  { prop: "channelGrossPercent", label: "渠道商毛保比例", width: "120px", formatter: (v) => (v * 100).toFixed(1) + '%' },
]);
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    customerCode: null,
    customerName: null,
    channel: null,
    rule: null,
    customerSimpleName: null,
    dealerGrossPercent: null,
    channelGrossPercent: null
  },
  rules: {
    customerCode: [
      { required: true, message: "客户编码不能为空", trigger: "blur" }
    ],
    customerName: [
      { required: true, message: "客户名称不能为空", trigger: "blur" }
    ],
    channel: [
      { required: true, message: "渠道不能为空", trigger: "blur" }
    ],
    dealerGrossPercent: [
      { required: true, message: "经销商毛保比例不能为空", trigger: "blur" }
    ],
    channelGrossPercent: [
      { required: true, message: "渠道商毛保比例不能为空", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询毛保比例映射列表 */
function getList () {
  loading.value = true;
  listMapping(queryParams.value).then(response => {
    mappingList.value = response.rows;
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
    customerCode: null,
    customerName: null,
    channel: null,
    rule: null,
    customerSimpleName: null,
    dealerGrossPercent: null,
    channelGrossPercent: null
  };
  isUpdateForm.value = false; // 重置为新增表单状态
  proxy.resetForm("mappingRef");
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
  ids.value = selection.map(item => item.customerCode);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd () {
  reset();
  open.value = true;
  isUpdateForm.value = false; // 设置为新增表单
  title.value = "添加毛保比例映射";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _customerCode = row.customerCode || ids.value
  getMapping(_customerCode).then(response => {
    form.value = response.data;
    isUpdateForm.value = true; // 设置为更新表单
    open.value = true;
    title.value = "修改毛保比例映射";
    form.value.dealerGrossPercent = Number(form.value.dealerGrossPercent * 100).toFixed(1);
    form.value.channelGrossPercent = Number(form.value.channelGrossPercent * 100).toFixed(1);
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["mappingRef"].validate(valid => {
    if (valid) {
      // 使用 isUpdateForm 来判断是新增还是修改
      form.value.dealerGrossPercent = Number(form.value.dealerGrossPercent / 100).toFixed(4);
      form.value.channelGrossPercent = Number(form.value.channelGrossPercent / 100).toFixed(4);
      if (isUpdateForm.value) {
        updateMapping(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addMapping(form.value).then(response => {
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
  const _customerCodes = row.customerCode || ids.value;
  proxy.$modal.confirm('是否确认删除毛保比例映射的数据项？').then(function () {
    return delMapping(_customerCodes);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('system/mapping/export', {
    ...queryParams.value
  }, `毛保比例映射表_${new Date().getTime()}.xlsx`)
}

/** 导入按钮操作 */
function handleImport () {
  upload.value.title = "毛保比例映射导入";
  upload.value.open = true;
}

/** 下载模板操作 */
function downloadTemplate () {
  proxy.download('system/mapping/importTemplate', {}, `毛保比例映射导入模板_${new Date().getTime()}.xlsx`);
}

/** 文件上传中处理 */
function handleFileUploadProgress (event, file, fileList) {
  upload.value.isUploading = true;
}

/** 文件上传成功处理 */
function handleFileSuccess (response, file, fileList) {
  upload.value.open = false;
  upload.value.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + "</div>", "导入结果", { dangerouslyUseHTMLString: true });
  getList();
}

/** 提交上传文件 */
function submitFileForm () {
  proxy.$refs["uploadRef"].submit();
}

getList();
</script>