<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20" class="mb8">
        <!-- <el-col :span="5">
          <el-form-item label="存货主体" prop="inventorySubject" style="width: 100%;">
            <el-select v-model="queryParams.inventorySubject" placeholder="请选择存货主体">
              <el-option v-for="item in company_entity" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col> -->
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="存货编码" prop="inventoryCode" style="width: 100%;">
            <el-input v-model.trim="queryParams.inventoryCode" placeholder="请输入存货编码" clearable
              @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="存货名称" prop="inventoryName" style="width: 100%;">
            <el-input v-model.trim="queryParams.inventoryName" placeholder="请输入存货名称" clearable
              @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="品牌" prop="brand" style="width: 100%;">
            <el-select v-model="queryParams.brand" placeholder="请选择品牌">
              <el-option v-for="item in brand_choice" :key="item.value" :label="item.label" :value="item.label" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品" prop="product" style="width: 100%;">
            <el-input v-model.trim="queryParams.product" placeholder="请输入产品" clearable @keyup.enter="handleQuery" />
            <!-- <el-select v-model="queryParams.product" placeholder="请选择产品" clearable>
              <el-option v-for="item in productList" :key="item.value" :label="item.label" :value="item.label" />
            </el-select> -->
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
        <el-button type="primary" plain icon="Plus" @click="handleAdd"
          v-hasPermi="['system:archive:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['system:archive:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['system:archive:export']">导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="Upload" @click="handleImport"
          v-hasPermi="['materialarchive:materialarchive:import', 'materialarchive:materialarchive:importEbAnaly']">导入</el-button>
      </el-col>
      <!-- <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar> -->
    </el-row>

    <el-table v-loading="loading" :data="archiveList" @selection-change="handleSelectionChange" max-height="60vh">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column align="center" show-overflow-tooltip v-for="(item, index) in visibleTableProps"
        :width="item.width || 'auto'" :label="item.label" :prop="item.props">
        <template #default="scope">
          {{ getFormattedValue(item, scope.row[item.props]) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="180"
        show-overflow-tooltip fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['system:archive:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
            v-hasPermi="['system:archive:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改物料档案对话框 -->
    <el-dialog :title="title" v-model="open" width="45%" append-to-body draggable destroy-on-close>
      <el-form ref="archiveRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="存货编码" prop="inventoryCode">
          <el-select v-model="form.inventoryCode" filterable remote reserve-keyword placeholder="请选择存货编码"
            @change="handleInventoryCode" :remote-method="getfromWdt" :loading="loading" clearable
            :disabled="title == '修改物料档案'">
            <el-option v-for="item in fromWdtList" :key="item.inventoryCode" :label="item.inventoryCode"
              :value="item.inventoryCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="存货名称" prop="inventoryName">
          <el-input v-model.trim="form.inventoryName" placeholder="请输入存货名称" disabled />
        </el-form-item>
        <el-form-item label="存货简称" prop="inventoryShortName">
          <el-input v-model.trim="form.inventoryShortName" placeholder="请输入存货简称" disabled />
        </el-form-item>
        <el-form-item label="存货规格" prop="inventorySpec">
          <el-input v-model.trim="form.inventorySpec" placeholder="请输入存货规格" disabled />
        </el-form-item>
        <el-form-item label="品牌" prop="brandKey">
          <el-select v-model="form.brandKey" placeholder="请选择品牌" @change="handleBrand" :disabled="title != '修改物料档案'">
            <el-option v-for="item in brand_choice" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <div v-if="title == '修改物料档案'">
          <el-form-item label="产品" prop="product">
            <el-input v-model.trim="form.product" placeholder="请输入产品" />
          </el-form-item>
          <el-form-item label="单价" prop="unitPrice">
            <el-input v-model.trim="form.unitPrice" disabled />
          </el-form-item>
          <el-form-item label="存货成本" prop="inventoryCost">
            <el-input-number v-model.trim="form.inventoryCost" :precision="2" :step="0.1" :min="0" />
          </el-form-item>
          <el-form-item label="税率(%)" prop="taxRate">
            <el-input v-model.trim="form.taxRate" disabled />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog :title="upload.title" v-model="upload.open" width="400px" append-to-body draggable destroy-on-close>
      <el-upload ref="uploadRef" :limit="1" accept=".xlsx, .xls" :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport" :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess" :auto-upload="false" drag>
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

<script setup name="Archive">
import { listArchive, getArchive, delArchive, addArchive, updateArchive, getArchiveNameList, getArchivefromWdt, findGoodsByType } from "@/api/calculation/materialarchive/materialarchive.js";
import { getToken } from "@/utils/auth";
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()
const { proxy } = getCurrentInstance();
const { brand_choice, company_entity } = proxy.useDict("brand_choice", "company_entity");
const archiveList = ref([]);
const fromWdtList = ref([])
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const idsList = ref([])
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const codeList = ref([])
const productList = ref([])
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
  url: import.meta.env.VITE_APP_BASE_API + "/system/archive/importData"
});
const uploadLoading = ref(false)
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    inventorySubject: null,
    inventoryCode: null,
    inventoryName: null,
    inventoryShortName: null,
    inventorySpec: null,
    brand: null,
    product: null,
    unitPrice: null,
    inventoryCost: null,
    taxRate: null,
  },
  rules: {
    inventoryCode: [
      { required: true, message: "存货编码不能为空", trigger: "change" }
    ],
    inventoryName: [
      { required: true, message: "存货名称不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);
const tableProps = ref([
  { props: 'inventoryCode', label: '存货编码', width: 120, formatter: (v) => v },
  { props: 'inventoryName', label: '存货名称', width: 180, formatter: (v) => v },
  { props: 'inventoryShortName', label: '存货简称', formatter: (v) => v },
  { props: 'inventorySpec', label: '存货规格', formatter: (v) => v },
  { props: 'brand', label: '品牌', formatter: (v) => v },
  { props: 'product', label: '产品', formatter: (v) => v },
  { props: 'unitPrice', label: '零售价(元)', width: 130, formatter: (v) => v },
  { props: 'inventoryCost', label: '存货成本(元)', formatter: (v) => v },
  { props: 'taxRate', label: '税率(%)', formatter: (v) => `${(v * 100).toFixed(3)}%` },
]);
// 统一处理函数
const getFormattedValue = (column, value) => {
  if (typeof column.formatter === 'function') {
    return column.formatter(value);
  }
  return value ?? '--'; // 默认空值处理
};
const visibleTableProps = computed(() => {
  return tableProps.value.filter(prop => {
    const hasPermission = userStore.permissions.includes(`disable:MaterialArchive:${prop.props}`);
    return !hasPermission;
  });
});
/** 查询物料档案列表 */
function getList () {
  loading.value = true;
  listArchive(queryParams.value).then(response => {
    archiveList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 取消按钮
function cancel () {
  open.value = false;
  reset();
}
function getfindTypeByBrand () {
  findGoodsByType().then(res => {
    const { data } = res;
    productList.value = data.map(item => {
      return { label: item.product, value: item.id }
    })
  })
}
getfindTypeByBrand()
// 表单重置
function reset () {
  form.value = {
    id: null,
    inventorySubject: null,
    inventoryCode: null,
    inventoryName: null,
    inventoryShortName: null,
    inventorySpec: null,
    brand: null,
    product: null,
    unitPrice: null,
    inventoryCost: null,
    taxRate: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null
  };
  proxy.resetForm("archiveRef");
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
async function getNameList (query) {
  if (query) {
    setTimeout(async () => {
      const { data } = await getArchiveNameList({ inventoryCode: query })
      codeList.value = data
    }, 200)
  } else {
    codeList.value = []
  }
}
function getfromWdt (query) {
  if (query) {
    setTimeout(async () => {
      const { data } = await getArchivefromWdt({ inventoryCode: query })
      fromWdtList.value = data
    }, 500)
  } else {
    fromWdtList.value = []
  }
}
// 多选框选中数据
function handleSelectionChange (selection) {
  idsList.value = selection
  console.log(idsList.value);

  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd () {
  reset();
  open.value = true;
  title.value = "添加物料档案";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value
  getArchive(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改物料档案";
  });
}
function handleInventoryCode (val) {
  if (val) {
    const list = fromWdtList.value.filter(item => item.inventoryCode == val)
    if (list.length > 0) {
      form.value.inventoryName = list[0].inventoryName
      console.log();
      if (brand_choice.value.find(item => item.label == list[0].brand)) {
        form.value.brandKey = brand_choice.value.find(item => item.label == list[0].brand).value
        form.value.brand = list[0]?.brand
      } else {
        form.value.brandKey = '7'
        form.value.brand = '无'
      }
      form.value.inventoryShortName = list[0]?.inventoryShortName
      form.value.inventorySpec = list[0]?.inventorySpec
    } else {
      form.value.inventoryName = null
      form.value.brand = null
      form.value.brandKey = null
      form.value.inventoryShortName = null
      form.value.inventorySpec = null
    }
  } else {
    form.value.inventoryName = null
    form.value.brand = null
    form.value.brandKey = null
    form.value.inventoryShortName = null
    form.value.inventorySpec = null
  }
}
function handleBrand () {
  const obj = brand_choice.value.find(item => item.value == form.value.brandKey)
  if (obj != -1) {
    form.value.brand = obj.label
  } else {
    form.value.brand = null
  }
}
/** 提交按钮 */
function submitForm () {
  proxy.$refs["archiveRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateArchive(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addArchive(form.value).then(response => {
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
  /**
  if (row.inventoryCost) {
    return proxy.$modal.msgError("存货成本已维护，无法删除");
  }
  if (ids.value.length > 0) {
    const inventoryCost = idsList.value.every(res => res.inventoryCost)
    if (inventoryCost) {
      return proxy.$modal.msgError("所选物料数据项中存在存货成本，无法删除");
    }
  }
  */
  proxy.$modal.confirm('是否确认删除所选物料的数据项？').then(function () {
    return delArchive(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('system/archive/export', {
    ...queryParams.value
  }, `物料档案信息_${new Date().getTime()}.xlsx`)
}
/** 导入按钮操作 */
function handleImport () {
  upload.title = "物料信息导入";
  upload.open = true;
};

function importTemplate () {
  proxy.download("system/archive/importTemplate", {
  }, `物料档案信息模版_${new Date().getTime()}.xlsx`);
};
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
  getList();
};
getList();
</script>
