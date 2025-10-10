<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="产品品类" prop="productCategory" style="width: 100%;">
            <el-input v-model.trim="queryParams.productCategory" placeholder="请输入产品品类" clearable
              @keyup.enter="handleQuery" />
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
    </el-row>

    <el-table v-loading="loading" :data="grossmarginruleList" @selection-change="handleSelectionChange"
      max-height="60vh">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column v-for="(item, index) in tableProps" :key="index" :prop="item.props" :label="item.label"
        :width="item.width || 'auto'" show-overflow-tooltip align="center">
        <template #default="scope">
          {{ item.formatter(scope.row[item.props]) }}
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

    <!-- <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" /> -->

    <!-- 添加或修改历史成本对话框 -->
    <el-dialog :title="title" v-model="open" width="40%" append-to-body draggable destroy-on-close>
      <el-form ref="grossmarginruleRef" :model="form" :rules="rules" label-width="150px">
        <el-form-item label="产品品类" prop="productCategory">
          <el-input v-model.trim="form.productCategory" placeholder="请输入产品品类" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="原材料成本占比(%)" prop="materialCostRatio">
          <el-input-number v-model="form.materialCostRatio" :step="1" :min="0" />
        </el-form-item>
        <el-form-item label="包材成本占比(%)" prop="packagingCostRatio">
          <el-input-number v-model="form.packagingCostRatio" :step="1" :min="0" />
        </el-form-item>
        <el-form-item label="工费成本占比(%)" prop="laborCostRatio">
          <el-input-number v-model="form.laborCostRatio" :step="1" :min="0" />
        </el-form-item>
        <el-form-item label="合计(%)" prop="totalRatio">
          <el-input-number v-model="calculateTotalRatio" disabled />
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

<script setup name="HistoricalCost">
import { getHistoricalCostNoPage, updateHistoricalCost, addHistoricalCost, deleteHistoricalCost, getHistoricalCostById } from "@/api/cost/historical";
import useUserStore from '@/store/modules/user'
import { getToken } from "@/utils/auth";

const { proxy } = getCurrentInstance();
const grossmarginruleList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");

const validateRoi = (rule, value, callback) => {
  const regex = /^\d+(\.\d{1,2})?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留两位'));
  } else {
    callback()
  }
}
const validateTotalRatio = (rule, value, callback) => {
  const regex = /^\d+(\.\d{1,2})?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留两位'));
  } else if (value > 100) {
    callback(new Error('合计不能超过100%'));
  } else if (value < 100) {
    callback(new Error('合计不能小于100%'));
  } else {
    callback()
  }
}



const data = reactive({
  form: {},
  queryParams: {
    productCategory: ''
  },
  rules: {
    productCategory: [
      { required: true, message: "产品品类不能为空", trigger: "blur" }
    ],
    laborCostRatio: [
      { required: true, message: "工费成本占比不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }
    ],
    packagingCostRatio: [
      { required: true, message: "包材成本占比不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }
    ],
    materialCostRatio: [
      { required: true, message: "原材料成本占比不能为空", trigger: "blur" },
      { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }
    ],
    totalRatio: [
      { required: true, message: "合计不能为空", trigger: "blur" },
      { validator: validateTotalRatio, trigger: 'blur', message: '合计必须等于100%' }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);
const tableProps = ref([
  { props: 'productCategory', label: '产品品类', formatter: (v) => v },
  { props: 'materialCostRatio', label: '原材料成本占比(%)', formatter: (v) => (v * 100).toFixed(2) || 0 },
  { props: 'packagingCostRatio', label: '包材成本占比(%)', formatter: (v) => (v * 100).toFixed(2) || 0 },
  { props: 'laborCostRatio', label: '工费成本占比(%)', formatter: (v) => (v * 100).toFixed(2) || 0 },
  { props: 'totalRatio', label: '合计(%)', formatter: (v) => v * 100 || 0 },
])

/** 查询历史成本维护列表 */
function getList () {
  loading.value = true;
  getHistoricalCostNoPage(queryParams.value).then(response => {
    grossmarginruleList.value = response.data;
    loading.value = false;
  });
}
const calculateTotalRatio = computed(() => {
  return form.value.materialCostRatio + form.value.packagingCostRatio + form.value.laborCostRatio
})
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
  ids.value = selection.map(item => item.productCategory);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd () {
  reset();
  open.value = true;
  title.value = "添加历史成本维护";
}

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  getHistoricalCostById(row.productCategory).then(response => {
    form.value = response.data;
    form.value.materialCostRatio = response.data.materialCostRatio * 100 || 0;
    form.value.packagingCostRatio = response.data.packagingCostRatio * 100 || 0;
    form.value.laborCostRatio = response.data.laborCostRatio * 100 || 0;
    form.value.totalRatio = response.data.totalRatio * 100 || 0;
    open.value = true;
    title.value = "修改历史成本维护";
  });
}

/** 提交按钮 */
function submitForm () {
  form.value.totalRatio = calculateTotalRatio.value
  proxy.$refs.grossmarginruleRef.validate(valid => {
    if (valid) {
      form.value.materialCostRatio = form.value.materialCostRatio / 100 || 0;
      form.value.packagingCostRatio = form.value.packagingCostRatio / 100 || 0;
      form.value.laborCostRatio = form.value.laborCostRatio / 100 || 0;
      form.value.totalRatio = form.value.totalRatio / 100 || 0;
      if (form.value.id) {
        updateHistoricalCost(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addHistoricalCost(form.value).then(() => {
          proxy.$modal.msgSuccess("添加成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _mechanismTypes = row.productCategory || ids.value;
  proxy.$modal.confirm('是否确认删除此历史成本维护数据项？').then(function () {
    return deleteHistoricalCost(_mechanismTypes);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}
getList();
</script>
<style lang="scss" scoped>
.text {
  margin-bottom: 10px;
  line-height: 1.5em;
}
</style>
