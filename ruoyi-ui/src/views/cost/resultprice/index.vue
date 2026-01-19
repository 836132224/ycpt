<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="审批编号" prop="approvalNo" style="width: 100%;">
            <el-input v-model="queryParams.approvalNo" placeholder="请输入审批编号" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="生产企业" prop="subject" style="width: 100%;">
            <el-input v-model="queryParams.subject" placeholder="请输入生产企业" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="测算场景" prop="scene" style="width: 100%;">
            <el-input v-model="queryParams.scene" placeholder="请输入测算场景" clearable @keyup.enter="handleQuery" />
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

    <calculationTable v-model:queryParams="queryParams" v-model:apiName="apiNameTable"
      @selection-change="handleSelectionChange" ref="tableRef" v-model:isApproval="isApproval">
      <template #productColumn="{ innerRow, outerRow }">
        <div v-if="outerRow.def2 == 1">
          <el-button link type="primary" @click="handleAddQuote(innerRow)"
            v-if="outerRow.approvalStatus != 3 && !innerRow.def5">新增测算</el-button>
          <el-button link type="primary" @click="handleEditQuote(innerRow)"
            v-if="outerRow.approvalStatus != 3 && innerRow.def5 && outerRow.def4 != 2">编辑测算</el-button>
        </div>
      </template>
      <template #tableColumn="{ outerRow }">
        <div v-if="outerRow.def2 == 1">
          <el-popconfirm title="是否确认提交？" @confirm="handleSubmit(outerRow)">
            <template #reference>
              <el-button link type="primary" v-if="outerRow.approvalStatus != 3 && outerRow.def4 != 2"
                v-hasPermi="['cost:calculation:submit']">提交</el-button>
            </template>
          </el-popconfirm>
          <el-popconfirm title="是否确认退回？" @confirm="handleRecall(outerRow)">
            <template #reference>
              <el-button link type="primary" v-if="outerRow.def4 == 2"
                v-hasPermi="['cost:calculation:recall']">退回</el-button>
            </template>
          </el-popconfirm>
        </div>
      </template>
      <template #productItem>
        <el-table-column label="原材料成本占比" align="center" width="120">
          <template #default="innerScope">
            {{ (Number(innerScope.row.expenseRatio * 100)?.toFixed(2)) }}%
          </template>
        </el-table-column>
        <el-table-column label="包材成本占比" align="center" width="120">
          <template #default="innerScope">
            {{ (Number(innerScope.row.packagingRatio * 100)?.toFixed(2)) }}%
          </template>
        </el-table-column>
        <el-table-column label="工费成本占比" align="center" width="120">
          <template #default="innerScope">
            {{ (Number(innerScope.row.laborRatio * 100)?.toFixed(2)) }}%
          </template>
        </el-table-column>

        <el-table-column label="原材料成本上限" align="center" width="120">
          <template #default="innerScope">
            {{ (Number(innerScope.row.expenseValue)?.toFixed(2)) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="包材成本上限" align="center" width="120">
          <template #default="innerScope">
            {{ (Number(innerScope.row.packagingValue)?.toFixed(2)) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="工费成本上限" align="center" width="120">
          <template #default="innerScope">
            {{ (Number(innerScope.row.laborValue)?.toFixed(2)) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="原料成本" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? JSON.parse(innerScope.row.def5).rawMaterialCost : '' }}
          </template>
        </el-table-column>
        <el-table-column label="包材成本" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? JSON.parse(innerScope.row.def5).packMaterialCost : '' }}
          </template>
        </el-table-column>
        <el-table-column label="内包材成本" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? JSON.parse(innerScope.row.def5).inPackMaterialCost : '' }}
          </template>
        </el-table-column>
        <el-table-column label="外包材成本" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? JSON.parse(innerScope.row.def5).outPackMaterialCost : '' }}
          </template>
        </el-table-column>
        <el-table-column label="直接人工" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? JSON.parse(innerScope.row.def5).directLabor : '' }}
          </template>
        </el-table-column>
        <el-table-column label="制造费用" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? JSON.parse(innerScope.row.def5).manufacturingCost : '' }}
          </template>
        </el-table-column>
        <el-table-column label="成本合计" align="center" width="120">
          <template #default="innerScope">
            <span style="font-weight: 700;">
              {{ innerScope.row.def5 ? JSON.parse(innerScope.row.def5).totalCost : '' }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="原料占比" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? (JSON.parse(innerScope.row.def5).rawMaterialPer).toFixed(1) + '%' : '' }}
          </template>
        </el-table-column>
        <el-table-column label="包材成本占比" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? (JSON.parse(innerScope.row.def5).packMaterialPer).toFixed(1) + '%' : '' }}
          </template>
        </el-table-column>

        <el-table-column label="直接人工占比" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? (JSON.parse(innerScope.row.def5).directLaborPer).toFixed(1) + '%' : '' }}
          </template>
        </el-table-column>
        <el-table-column label="制造费用占比" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? (JSON.parse(innerScope.row.def5).manufacturingPer).toFixed(1) + '%' : '' }}
          </template>
        </el-table-column>
        <el-table-column label="原料占零售价比例" align="center" width="150">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? (JSON.parse(innerScope.row.def5).rawMaterialPricePer).toFixed(1) + '%' : '' }}
          </template>
        </el-table-column>
        <el-table-column label="包材占零售价比例" align="center" width="150">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? (JSON.parse(innerScope.row.def5).packMaterialPricePer).toFixed(1) + '%' : '' }}
          </template>
        </el-table-column>
        <el-table-column label="直接材料占零售价比例" align="center" width="160">
          <template #default="innerScope">
            <div :style="{ color: fixNanhai(innerScope.row.def5) }">
              {{ innerScope.row.def5 ? (JSON.parse(innerScope.row.def5).directLaborPricePer).toFixed(1) + '%' : '' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="备注" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def5 ? JSON.parse(innerScope.row.def5).remark : '' }}
          </template>
        </el-table-column>
      </template>
    </calculationTable>
    <addPrice v-model:resultpriceInfo="resultpriceInfo" @submit="submitForm" ref="addPriceListRef" />
  </div>
</template>

<script setup name="Resultprice">
import { useRoute } from 'vue-router'
import { getCurrentInstance, reactive, ref, toRefs, watch } from "vue";
import { listMain, updateMain } from "@/api/cost/calculation/main.js";
import { addResultprice, updateResultprice } from "@/api/cost/resultprice";
import { kjSubmit } from "@/api/cost/index";
import calculationTable from "../componts/calculationTable.vue";
import addPrice from "./itemvue.vue";
const { proxy } = getCurrentInstance();

const route = useRoute()
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const isApproval = ref(true)
const title = ref("");
const apiNameTable = ref(listMain)
const addPriceListRef = ref(null)
const tableRef = ref(null)
const resultpriceInfo = ref({
  open: false,
  id: null,
  title: null,
  msrp: null,
  msrpRange: null,
  approvalNo: null,
});
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    params: {
      approvalNode: 5,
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

const { queryParams, form, rules } = toRefs(data);
watch(() => route.query.approvalNo, (newVal, oldVal) => {
  console.log(route, route.query.approvalNo, 'watch');
  if (newVal) {
    queryParams.value.pageNum = 1;
    queryParams.value.approvalNo = newVal;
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

/** 修改按钮操作 */
function handleUpdate (row) {
  reset();
  const _id = row.id
  getOutpackprice(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "修改外包材报价";
  });
}

/** 提交按钮 */
function submitForm (form) {
  if (form.id != null) {
    updateResultprice(form).then(async response => {
      proxy.$modal.msgSuccess("修改成功");
      resultpriceInfo.value.open = false;
      tableRef.value.getList();
    });
  } else {
    form.approvalDetailsId = resultpriceInfo.value.id
    addResultprice(form).then(async response => {
      proxy.$modal.msgSuccess("新增成功");
      resultpriceInfo.value.open = false;
      tableRef.value.getList();
    });
  }
}

/** 删除按钮操作 */
function handleDelete (row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除外包材报价编号为"' + _ids + '"的数据项？').then(function () {
    return delOutpackprice(_ids);
  }).then(() => {
    packPriceListRef.value.getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/outpackprice/export', {
    ...queryParams.value
  }, `outpackprice_${new Date().getTime()}.xlsx`)
}

function handleAddQuote (row) {
  addPriceListRef.value.reset();
  resultpriceInfo.value.id = row?.def3 ? JSON.parse(row?.def3)?.id : null
  resultpriceInfo.value.msrp = row.msrp
  resultpriceInfo.value.msrpRange = row.msrpRange
  resultpriceInfo.value.open = true;
  resultpriceInfo.value.title = '新增测算结果'
}
function handleEditQuote (row) {
  addPriceListRef.value.reset();
  if (!row?.def5) {
    proxy.$modal.msgError("请先新增测算结果");
    return
  }
  resultpriceInfo.value.id = row?.def5 ? JSON.parse(row?.def5)?.id : null
  resultpriceInfo.value.open = true;
  resultpriceInfo.value.title = '编辑测算结果'
}
function fixNanhai (val) {
  if (val) {
    return JSON.parse(val).directLaborPricePer > 5 ? '#f56c6c' : ''
  }
}
async function handleSubmit (row) {
  const isTrue = row.costEstimationProductList.every(res => res.def5)
  if (!isTrue) {
    proxy.$modal.msgError("请先新增测算结果");
    return
  }
  updateMain({ id: row.id, def4: 2 }).then(async res => {
    proxy.$modal.msgSuccess("提交成功");
    tableRef.value.getList();
    await kjSubmit({ approvalNo: row.approvalNo })
  })

}
function handleRecall (row) {
  updateMain({ id: row.id, def4: 1 }).then(async res => {
    proxy.$modal.msgSuccess("提交成功");
    tableRef.value.getList();
    await kjSubmit({ approvalNo: row.approvalNo })
  })
}
</script>