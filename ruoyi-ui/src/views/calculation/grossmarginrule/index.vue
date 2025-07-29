<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="品牌" prop="brandDictionaryKey" style="width: 100%;">
            <el-select v-model="queryParams.brandDictionaryKey" placeholder="请选择品牌" clearable>
              <el-option v-for="dict in brand_choice" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="大促等级" prop="promotionLevelKey" style="width: 100%;">
            <el-select v-model="queryParams.promotionLevelKey" placeholder="请选择大促等级" clearable>
              <el-option v-for="dict in promotion_level" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品分类" prop="product" style="width: 100%;">
            <el-input v-model.trim="queryParams.product" placeholder="请输入产品分类" clearable @keyup.enter="handleQuery" />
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
          v-hasPermi="['system:grossmarginrule:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['system:grossmarginrule:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['system:grossmarginrule:export']">导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="Upload" @click="handleImport"
          v-hasPermi="['system:grossmarginrule:import']">导入</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="View" @click="handleView">毛利率规则查看</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" @click="handleRoleUpdata"
          v-hasPermi="['system:grossmarginrule:update']">毛利率规则修改</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="grossmarginruleList" @selection-change="handleSelectionChange"
      max-height="60vh">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column v-for="(item, index) in visibleTableProps" :key="index" :prop="item.props" :label="item.label"
        :width="item.width || 'auto'" show-overflow-tooltip align="center">
        <template #default="scope">
          {{ getFormattedValue(item, scope.row[item.props]) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" fixed="right" width="180">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['system:grossmarginrule:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
            v-hasPermi="['system:grossmarginrule:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改毛利率规则维护对话框 -->
    <el-dialog :title="title" v-model="open" width="40%" append-to-body draggable destroy-on-close>
      <el-form ref="grossmarginruleRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="达播/自营" prop="mechanismType">
          <el-select v-model="form.mechanismType" placeholder="请选择渠道" multiple :disabled="title == '修改毛利率规则维护'"
            clearable>
            <el-option v-for="dict in mechanism_list" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌" prop="brandDictionaryKey">
          <el-select v-model="form.brandDictionaryKey" placeholder="请选择品牌" multiple
            @change="handleChange(brand_choice, 'brandDictionaryKey', 'brandDictionaryName')"
            :disabled="title == '修改毛利率规则维护'" clearable>
            <el-option v-for="dict in brand_choice" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品分类" prop="product">
          <el-select v-model="form.product" placeholder="请选择产品分类" filterable remote :remote-method="getfromWdt"
            reserve-keyword multiple :disabled="title == '修改毛利率规则维护'" clearable>
            <el-option v-for="dict in typeByBrandListFilter" :key="dict.value" :label="dict.label"
              :value="dict.label"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="大促等级" prop="promotionLevelKey">
          <el-select v-model="form.promotionLevelKey" placeholder="请选择大促等级" multiple :disabled="title == '修改毛利率规则维护'"
            @change="handleChange(promotion_level, 'promotionLevelKey', 'promotionLevelName')" clearable>
            <el-option v-for="dict in promotion_level" :key="dict.value" :label="dict.label"
              :value="dict.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="底线毛利率(%)" prop="grossProfitMarginBottomLine">
          <el-input v-model="form.grossProfitMarginBottomLine" placeholder="请输入底线毛利率" clearable />
        </el-form-item>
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
            <!--
            <el-link type="primary" :underline="false" style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate">下载模板</el-link>
              -->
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


    <el-dialog title="毛利率规则查看" v-model="rulesOpen" width="40%" append-to-body draggable destroy-on-close>
      <div class="text">① 计算单品税后收入：单品税后收入=((顾客到手价or顾客最低到手价)*单品总零售价占比)/(1+税率)</div>
      <div class="text" style="margin-left: 20px;">总税后收入=单品税后收入合计</div>
      <div class="text">② 计算税金及附加：税金及附加=总税后收入 *
        <span style="color: coral;">{{ grossprofit_rules[0]?.dictValue }}</span>
      </div>
      <div class="text">③ 计算运输成本：运输成本=总税后收入 *
        <span style="color: coral;">{{ grossprofit_rules[1]?.dictValue }}</span>
        元）（判断：最低
        <span style="color: coral;">{{ grossprofit_rules[2]?.dictValue }}</span>
        元，最高
        <span style="color: coral;">{{ grossprofit_rules[3]?.dictValue }}</span>
        元）
      </div>
      <div class="text">④ 产品成本：取sum（物料档案成本表 * 数量）</div>
      <div class="text">⑤ 计算毛利： 毛利=（①-②-③-④）</div>
      <div class="text">⑥ 计算毛利率：毛利率=⑤/② 毛利率=（总税后收入-税金及附加-运输成本-产品成本）/总税后收入</div>
    </el-dialog>
    <el-dialog title="毛利率规则修改" v-model="rulesUpdate" width="40%" append-to-body draggable destroy-on-close>
      <el-table :data="grossprofit_rules">
        <el-table-column label="参数名称" align="center" prop="dictLabel">
          <template #default="scope">
            <el-input v-model="scope.row.dictLabel"></el-input>
          </template>
        </el-table-column>
        <el-table-column label="参数值" align="center" prop="dictValue">
          <template #default="scope">
            <el-input-number v-model="scope.row.dictValue" :precision="3" :step="0.01" :controls="false" />
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleSubmitUpdate(scope.row)">修改保存</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="rulesUpdate = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Grossmarginrule">
import { listGrossmarginrule, getGrossmarginrule, delGrossmarginrule, addGrossmarginrule, updateGrossmarginrule, getGrossprofitRules, putDictData } from "@/api/calculation/grossmarginrule/grossmarginrule";
import { findTypeByBrand } from "@/api/calculation/materialarchive/materialarchive.js";
import useUserStore from '@/store/modules/user'
import { getToken } from "@/utils/auth";
import { onMounted, onActivated, onDeactivated, shallowRef } from "vue";
const userStore = useUserStore()
const { proxy } = getCurrentInstance();
const { promotion_level, brand_choice } = proxy.useDict('promotion_level', 'brand_choice');
const grossmarginruleList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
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
  url: import.meta.env.VITE_APP_BASE_API + "/system/grossmarginrule/importData"
});
const uploadLoading = ref(false)

const mechanism_list = ref([
  { value: "0", label: '达播', elTagType: "default" },
  { value: "1", label: '自播', elTagType: "default" }
])
const validateRoi = (rule, value, callback) => {
  const regex = /^\d+(\.\d{1,3})?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留三位'));
  } else {
    callback()
  }
}
const rulesOpen = ref(false)
const grossprofit_rules = ref([])
const rulesUpdate = ref(false)
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    orderByColumn: 'update_time',
    isAsc: 'desc',
    mechanismType: null,
    brandDictionaryKey: null,
    product: null,
    promotionLevelKey: null,
    brandDictionaryName: null,
    grossProfitMarginBottomLine: null
  },
  rules: {
    mechanismType: [
      { required: true, message: "机制类型不能为空", trigger: "change" }
    ],
    brandDictionaryKey: [
      { required: true, message: "品牌不能为空", trigger: "change" }
    ],
    product: [
      { required: true, message: "产品分类不能为空", trigger: "change" }
    ],
    promotionLevelKey: [
      { required: true, message: "大促等级不能为空", trigger: "change" }
    ],
    brandDictionaryName: [
      { required: true, message: "品牌名称不能为空", trigger: "blur" }
    ],
    promotionLevelName: [
      { required: true, message: "大促等级名称不能为空", trigger: "blur" }
    ],
    grossProfitMarginBottomLine: [
      { required: true, message: "运营端底线毛利率不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留三位' }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);
const typeByBrandList = ref([])
const typeByBrandListFilter = ref([])
const tableProps = ref([
  { props: 'brandDictionaryName', label: '品牌', width: 120, formatter: (v) => v },
  { props: 'product', label: '产品分类', formatter: (v) => v },
  { props: 'mechanismType', label: '机制类型', formatter: (v) => v == 0 ? '达播' : '自营' },
  { props: 'promotionLevelName', label: '大促等级', formatter: (v) => v },
  { props: 'grossProfitMarginBottomLine', label: '底线毛利率(%)', formatter: (v) => `${(v * 100).toFixed(3)}%` },
])
// 统一处理函数
const getFormattedValue = (column, value) => {
  if (typeof column.formatter === 'function') {
    return column.formatter(value);
  }
  return value ?? '--'; // 默认空值处理
};
const visibleTableProps = computed(() => {
  return tableProps.value.filter(prop => {
    const hasPermission = userStore.permissions.includes(`disable:PriceGrossMarginRule:${prop.props}`);
    return !hasPermission;
  });
});
onMounted(() => {
  console.log('mountedssssssssssssssssssss');
});
onActivated(() => {
  console.log('activatedssssssssssssssssssssss');
});
onDeactivated(() => {
  console.log('deactivatedsssssssssssssssss');
});
/** 查询毛利率规则维护列表 */
function getList () {
  loading.value = true;
  listGrossmarginrule(queryParams.value).then(response => {
    grossmarginruleList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}
function findTypeList (list) {
  setTimeout(async () => {
    const response = await findTypeByBrand({ brandList: list || '' })
    typeByBrandList.value = response.data.map(item => {
      return { label: item.product, value: item.id }
    });
    typeByBrandListFilter.value = typeByBrandList.value
  }, 200)
}
async function getDict () {
  const { data } = await getGrossprofitRules()
  grossprofit_rules.value = data.map(item => {
    return {
      ...item,
      dictValue: Number(item.dictValue)
    }
  })
}
getDict()
// 取消按钮
function cancel () {
  open.value = false;
  reset();
}

// 表单重置
function reset () {
  form.value = {
    mechanismType: [],
    brandDictionaryKey: [],
    product: [],
    promotionLevelKey: [],
    brandDictionaryType: null,
    brandDictionaryName: null,
    promotionLevelValue: null,
    promotionLevelName: null,
    grossMarginAdjustMin: null,
    grossMarginAdjustMax: null,
    grossProfitMarginBottomLine: null,
  };
  proxy.resetForm("grossmarginruleRef");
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
  title.value = "添加毛利率规则维护";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _mechanismType = row.id || ids.value
  getGrossmarginrule(_mechanismType).then(response => {
    form.value = response.data;
    form.value.mechanismType = form.value.mechanismType.split(',')
    form.value.brandDictionaryKey = form.value.brandDictionaryKey.split(',')
    form.value.product = form.value.product.split(',')
    form.value.promotionLevelKey = form.value.promotionLevelKey.split(',')
    form.value.grossProfitMarginBottomLine = (form.value.grossProfitMarginBottomLine * 100)
    form.value.grossMarginAdjustMax = (form.value.grossMarginAdjustMax * 100)
    form.value.grossMarginAdjustMin = (form.value.grossMarginAdjustMin * 100)
    open.value = true;
    title.value = "修改毛利率规则维护";
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs.grossmarginruleRef.validate(valid => {
    if (valid) {
      form.value.mechanismType = form.value.mechanismType.map(res => Number(res)).join(',')
      form.value.brandDictionaryKey = form.value.brandDictionaryKey.join(',')
      form.value.product = form.value.product.join(',')
      form.value.promotionLevelKey = form.value.promotionLevelKey.join(',')
      form.value.grossProfitMarginBottomLine = (form.value.grossProfitMarginBottomLine / 100).toFixed(6)
      form.value.grossMarginAdjustMax = (form.value.grossMarginAdjustMax / 100).toFixed(6)
      form.value.grossMarginAdjustMin = (form.value.grossMarginAdjustMin / 100).toFixed(6)
      addGrossmarginrule(form.value).then(response => {
        proxy.$modal.msgSuccess("操作成功");
        open.value = false;
        getList();
      });
    }
  });
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _mechanismTypes = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除此毛利率规则的数据项？').then(function () {
    return delGrossmarginrule(_mechanismTypes);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('system/grossmarginrule/export', {
    ...queryParams.value
  }, `毛利率规则信息_${new Date().getTime()}.xlsx`)
}


/** 导入按钮操作 */
function handleImport () {
  upload.title = "毛利率规则信息模版";
  upload.open = true;
}

/** 模版下载 */
function importTemplate () {
  proxy.download('system/grossmarginrule/importTemplate', {
    ...queryParams.value
  }, `毛利率规则信息模版_${new Date().getTime()}.xlsx`)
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
  getList();
};




function handleChange (list, val, label) {
  const filterList = list.filter(item => form.value[val].some(res => res === item.value));
  form.value[label] = filterList.map(item => item.label).join(',')
  console.log();
  if (form.value.brandDictionaryKey && form.value.brandDictionaryKey.length > 0) {
    if (val == 'brandDictionaryKey') {
      findTypeList(form.value[label])
    }
  }
}
function handleView () {
  rulesOpen.value = true
}
function handleRoleUpdata () {
  rulesUpdate.value = true
}
function handleSubmitUpdate (row) {
  console.log(row);

  putDictData(row).then(response => {
    proxy.$modal.msgSuccess("修改成功");
    // rulesUpdate.value = false;
  })
}

function getfromWdt (query) {

  if (query) {
    typeByBrandListFilter.value = typeByBrandList.value.filter(res => res.label.includes(query))
  } else {
    typeByBrandListFilter.value = typeByBrandList.value
  }
}
getList();
</script>
<style lang="scss" scoped>
.text {
  margin-bottom: 10px;
  line-height: 1.5em;
}
</style>
