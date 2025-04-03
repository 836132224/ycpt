<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="品牌" prop="brandDictionaryKey" style="width: 100%;">
            <el-select v-model="queryParams.brandDictionaryKey" placeholder="请选择品牌" clearable>
              <el-option v-for="dict in brand_choice" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="大促等级" prop="promotionLevelKey" style="width: 100%;">
            <el-select v-model="queryParams.promotionLevelKey" placeholder="请选择大促等级" clearable>
              <el-option v-for="dict in promotion_level" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="6">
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
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="grossmarginruleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="机制类型" align="center" prop="mechanismType">
        <template #default="scope">
          <dict-tag :options="mechanism_list" :value="scope.row.mechanismType" />
        </template>
      </el-table-column>
      <el-table-column label="品牌" align="center" prop="brandDictionaryKey">
        <template #default="scope">
          <dict-tag :options="brand_choice" :value="scope.row.brandDictionaryKey" />
        </template>
      </el-table-column>
      <el-table-column label="产品分类" align="center" prop="product" />
      <el-table-column label="大促等级" align="center" prop="promotionLevelKey">
        <template #default="scope">
          <dict-tag :options="promotion_level" :value="scope.row.promotionLevelKey" />
        </template>
      </el-table-column>
      <!-- <el-table-column label="品牌名称" align="center" prop="brandDictionaryName" /> -->
      <el-table-column label="毛利率调整最低(%)" align="center" prop="grossMarginAdjustMin" />
      <el-table-column label="毛利率调整最高(%)" align="center" prop="grossMarginAdjustMax" />
      <el-table-column label="底线毛利率(%)" align="center" prop="grossProfitMarginBottomLine" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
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
      <el-form ref="grossmarginruleRef" :model="form" :rules="rules" label-width="150px">
        <el-form-item label="达播/自营" prop="mechanismType">
          <el-select v-model="form.mechanismType" placeholder="请选择渠道" multiple :disabled="title == '修改毛利率规则维护'">
            <el-option v-for="dict in mechanism_list" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌" prop="brandDictionaryKey">
          <el-select v-model="form.brandDictionaryKey" placeholder="请选择品牌" multiple
            @change="handleChange(brand_choice, 'brandDictionaryKey', 'brandDictionaryName')"
            :disabled="title == '修改毛利率规则维护'">
            <el-option v-for="dict in brand_choice" :key="dict.value" :label="dict.label"
              :value="dict.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="产品分类" prop="product">
          <el-select v-model="form.product" placeholder="请选择大促等级" multiple :disabled="title == '修改毛利率规则维护'">
            <el-option v-for="dict in typeByBrandList" :key="dict.value" :label="dict.label"
              :value="dict.label"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="大促等级" prop="promotionLevelKey">
          <el-select v-model="form.promotionLevelKey" placeholder="请选择大促等级" multiple :disabled="title == '修改毛利率规则维护'"
            @change="handleChange(promotion_level, 'promotionLevelKey', 'promotionLevelName')">
            <el-option v-for="dict in promotion_level" :key="dict.value" :label="dict.label"
              :value="dict.value"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="最低调整毛利率" prop="grossMarginAdjustMin">
          <el-input v-model="form.grossMarginAdjustMin" placeholder="请输入毛利率调整最低" />
        </el-form-item>
        <el-form-item label="最高调整毛利率" prop="grossMarginAdjustMax">
          <el-input v-model="form.grossMarginAdjustMax" placeholder="请输入毛利率调整最高" />
        </el-form-item>
        <el-form-item label="底线毛利率" prop="grossProfitMarginBottomLine">
          <el-input v-model="form.grossProfitMarginBottomLine" placeholder="请输入底线毛利率" />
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

<script setup name="Grossmarginrule">
import { listGrossmarginrule, getGrossmarginrule, delGrossmarginrule, addGrossmarginrule, updateGrossmarginrule } from "@/api/calculation/grossmarginrule/grossmarginrule";
import { findTypeByBrand } from "@/api/calculation/materialarchive/materialarchive.js";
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
const mechanism_list = ref([
  { value: "0", label: '达播', elTagType: "default" },
  { value: "1", label: '自播', elTagType: "default" }
])
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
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
    grossMarginAdjustMin: [
      { required: true, message: "毛利率调整最低不能为空", trigger: "blur" }
    ],
    grossMarginAdjustMax: [
      { required: true, message: "毛利率调整最高不能为空", trigger: "blur" }
    ],
    grossProfitMarginBottomLine: [
      { required: true, message: "运营端底线毛利率不能为空", trigger: "blur" }
    ],
    createBy: [
      { required: true, message: "创建人不能为空", trigger: "blur" }
    ],
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" }
    ],
    updateBy: [
      { required: true, message: "更新人不能为空", trigger: "blur" }
    ],
    updateTime: [
      { required: true, message: "更新时间不能为空", trigger: "blur" }
    ]
  }
});

const { queryParams, form, rules } = toRefs(data);
const typeByBrandList = ref([])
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
  loading.value = true;
  findTypeByBrand({ mechanismId: list }).then(response => {
    typeByBrandList.value = response.data.map(item => {
      return { label: item.product, value: item.id }
    });
    loading.value = false;
  })
}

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
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    delFlag: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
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
      form.value.grossProfitMarginBottomLine = (form.value.grossProfitMarginBottomLine / 100).toFixed(2)
      form.value.grossMarginAdjustMax = (formform.value.grossMarginAdjustMax / 100).toFixed(2)
      form.value.grossMarginAdjustMin = (formform.value.grossMarginAdjustMin / 100).toFixed(2)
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
  }, `grossmarginrule_${new Date().getTime()}.xlsx`)
}
function handleChange (list, val, label) {
  const filterList = list.filter(item => form.value[val].some(res => res === item.value));
  form.value[label] = filterList.map(item => item.label).join(',')
  if (val == 'brandDictionaryKey') {
    findTypeList(form.value[label])
  }
}
getList();
</script>
