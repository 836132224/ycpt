<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="86px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="商品编码" prop="materialCode" style="width: 100%;">
            <el-input v-model="queryParams.materialCode" placeholder="请输入商品编码" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="品牌" prop="brandName" style="width: 100%;">
            <el-select v-model="queryParams.brandName" placeholder="请选择品牌" clearable>
              <el-option v-for="item in brand_choice" :key="item.value" :label="item.label" :value="item.label" />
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
        <!-- <el-col :span="6">
          <el-form-item label="A价控价" prop="aPriceControl" style="width: 100%;">
            <el-input v-model="queryParams.aPriceControl" placeholder="请输入A价控价" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="大促等级控价" prop="promotionPriceControl" style="width: 100%;">
            <el-input v-model="queryParams.promotionPriceControl" placeholder="请输入大促等级控价" clearable
              @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="超头单支控价" prop="supeHeadPriceControl" style="width: 100%;">
            <el-input v-model="queryParams.supeHeadPriceControl" placeholder="请输入超头单支控价" clearable
              @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="非超头单支控价" prop="notSupeHeadPriceControl" style="width: 100%;">
            <el-input v-model="queryParams.notSupeHeadPriceControl" placeholder="请输入非超头单支控价" clearable
              @keyup.enter="handleQuery" />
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

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd"
          v-hasPermi="['system:pricecontrolrule:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate"
          v-hasPermi="['system:pricecontrolrule:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['system:pricecontrolrule:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['system:pricecontrolrule:export']">导出</el-button>
      </el-col>
      <!-- <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar> -->
    </el-row>

    <el-table v-loading="loading" :data="pricecontrolruleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="商品编码" align="center" prop="materialCode" sortable width="180" />
      <el-table-column label="商品名称" align="center" prop="materialName" sortable width="180" show-overflow-tooltip />
      <el-table-column label="品牌" align="center" prop="brandName" width="180" sortable show-overflow-tooltip />
      <el-table-column label="大促等级" align="center" prop="promotionLevelName" width="180" sortable
        show-overflow-tooltip />
      <el-table-column label="包装规格" align="center" prop="materialInventorySpec" width="180" sortable
        show-overflow-tooltip />
      <el-table-column label="A价控价" align="center" prop="aPriceControl" sortable width="180" />
      <el-table-column label="大促等级控价" align="center" prop="promotionPriceControl" sortable width="180" />
      <el-table-column label="超头单支控价" align="center" prop="supeHeadPriceControl" sortable width="180" />
      <el-table-column label="非超头单支控价" align="center" prop="notSupeHeadPriceControl" sortable width="180" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" fixed="right" width="180">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['system:pricecontrolrule:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
            v-hasPermi="['system:pricecontrolrule:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改二手价规格维护对话框 -->
    <el-dialog :title="title" v-model="open" width="40%" append-to-body draggable destroy-on-close>
      <el-form ref="pricecontrolruleRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="商品编码" prop="materialCode">
          <el-select v-model="form.materialCode" placeholder="请输入商品编码选择" filterable remote reserve-keyword
            :remote-method="getNameList" @change="handleMaterialCode(codeList)" :disabled="title == '修改二手价规格维护'"
            clearable>
            <el-option v-for="dict in codeList" :key="dict.id" :label="dict.inventoryCode"
              :value="dict.inventoryCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="大促等级" prop="promotionLevelKey">
          <el-select v-model="form.promotionLevelKey" placeholder="请选择大促等级" multiple
            @change="handleChange(promotion_level, 'promotionLevelKey', 'promotionLevelName')"
            :disabled="title == '修改二手价规格维护'" clearable>
            <el-option v-for="dict in promotion_level" :key="dict.value" :label="dict.label"
              :value="dict.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品名称" prop="materialName">
          <el-input v-model="form.materialName" type="textarea" placeholder="请输入内容" disabled clearable />
        </el-form-item>
        <el-form-item label="包装规格" prop="materialInventorySpec">
          <el-input v-model="form.materialInventorySpec" type="textarea" placeholder="请输入内容" disabled clearable />
        </el-form-item>
        <el-form-item label="A价控价" prop="aPriceControl">
          <el-input v-model="form.aPriceControl" placeholder="请输入A价控价" clearable />
        </el-form-item>
        <el-form-item label="大促等级控价" prop="promotionPriceControl">
          <el-input v-model="form.promotionPriceControl" placeholder="请输入大促等级控价" clearable />
        </el-form-item>
        <el-form-item label="超头单支控价" prop="supeHeadPriceControl">
          <el-input v-model="form.supeHeadPriceControl" placeholder="请输入超头单支控价" clearable />
        </el-form-item>
        <el-form-item label="非超头单支控价" prop="notSupeHeadPriceControl">
          <el-input v-model="form.notSupeHeadPriceControl" placeholder="请输入非超头单支控价" clearable />
        </el-form-item>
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

<script setup name="Pricecontrolrule">
import { listPricecontrolrule, getPricecontrolrule, delPricecontrolrule, addPricecontrolrule, updatePricecontrolrule } from "@/api/calculation/pricecontrolrule/pricecontrolrule.js";
import { getArchiveNameList } from "@/api/calculation/materialarchive/materialarchive.js";
const { proxy } = getCurrentInstance();
const { promotion_level, brand_choice } = proxy.useDict('promotion_level', 'brand_choice');

const pricecontrolruleList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const codeList = ref([]);
const filterList = ref([]);
const validateRoi = (rule, value, callback) => {
  const regex = /^\d+(\.\d{1,2})?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留两位'));
  } else {
    callback()
  }
}
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    orderByColumn: 'update_time',
    isAsc: 'desc',
    materialCode: null,
    promotionLevelKey: null,
    materialName: null,
    materialInventorySpec: null,
    aPriceControl: null,
    promotionLevelValue: null,
    promotionLevelName: null,
    promotionPriceControl: null,
    supeHeadPriceControl: null,
    notSupeHeadPriceControl: null,
  },
  rules: {
    materialCode: [
      { required: true, message: "商品编码不能为空", trigger: "blur" }
    ],
    promotionLevelKey: [
      { required: true, message: "大促等级不能为空", trigger: "change" }
    ],
    materialName: [
      { required: true, message: "商品名称不能为空", trigger: "blur" }
    ],
    materialInventorySpec: [
      { required: true, message: "包装规格不能为空", trigger: "blur" }
    ],
    aPriceControl: [
      { required: true, message: "A价控价不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }
    ],
    promotionPriceControl: [
      { required: true, message: "大促等级控价不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }
    ],
    supeHeadPriceControl: [
      { required: true, message: "超头单支控价不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }
    ],
    notSupeHeadPriceControl: [
      { required: true, message: "非超头单支控价不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询二手价规格维护列表 */
function getList () {
  loading.value = true;
  listPricecontrolrule(queryParams.value).then(response => {
    pricecontrolruleList.value = response.rows;
    total.value = response.total;
    loading.value = false;
    filterList.value = brand_choice.value.map(res => {
      return {
        text: res.label,
        value: res.label
      }
    })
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
    materialCode: null,
    promotionLevelKey: [],
    materialName: null,
    materialInventorySpec: null,
    aPriceControl: 0,
    promotionPriceControl: 0,
    supeHeadPriceControl: 0,
    notSupeHeadPriceControl: 0,
  };
  proxy.resetForm("pricecontrolruleRef");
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
  title.value = "添加二手价规格维护";
}
async function getNameList (query) {
  if (query) {
    setTimeout(async () => {
      const { data } = await getArchiveNameList({ inventoryCode: query })
      codeList.value = data
      console.log(data);
    }, 200)
  } else {
    codeList.value = []
  }
}
/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id || ids.value
  getPricecontrolrule(_id).then(response => {
    form.value = response.data;
    form.value.promotionLevelKey = form.value.promotionLevelKey.split(',')
    open.value = true;
    title.value = "修改二手价规格维护";
  });
}

/** 提交按钮 */
function submitForm () {
  proxy.$refs["pricecontrolruleRef"].validate(valid => {
    if (valid) {
      form.value.promotionLevelKey = form.value.promotionLevelKey.join(',')
      addPricecontrolrule(form.value).then(response => {
        proxy.$modal.msgSuccess("操作成功");
        open.value = false;
        getList();
      });
    }
  });
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除当前数据项？').then(function () {
    return delPricecontrolrule(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('calculation/pricecontrolrule/export', {
    ...queryParams.value
  }, `二手价规则信息_${new Date().getTime()}.xlsx`)
}
function handleChange (list, val, label) {
  const filterList = list.filter(item => form.value[val].some(res => res === item.value));
  form.value[label] = filterList.map(item => item.label).join(',')
  if (val == 'brandDictionaryKey') {
    findTypeList(form.value[label])
  }
}
function handleMaterialCode (list) {
  const obj = list.find(item => form.value.materialCode == item.inventoryCode)
  console.log(obj);
  if (obj) {
    form.value.materialName = obj.inventoryName;
    form.value.materialInventorySpec = obj.inventorySpec;
  }
}
// const filterHandler = (value, row, column) => {
//   queryParams.value.pageNum = 1;
//   queryParams.value.brandName = value;
//   getList()
// }
getList();
</script>
