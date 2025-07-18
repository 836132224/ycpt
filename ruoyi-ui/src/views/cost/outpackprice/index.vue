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
          <el-form-item label="主体" prop="subject" style="width: 100%;">
            <el-input v-model="queryParams.subject" placeholder="请输入主体" clearable @keyup.enter="handleQuery" />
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
      @selection-change="handleSelectionChange" ref="tableRef" @submission="handleReportOpen">
      <template #productColumn="{ innerRow, outerRow }">
        <el-button link type="primary" @click="handleAddQuote(innerRow)"
          v-if="outerRow.approvalStatus != 3">新增报价</el-button>
        <el-button link type="primary" @click="handleViewQuote(innerRow)"
          v-if="outerRow.approvalStatus != 3">查看报价</el-button>
      </template>
      <template #productItem>
        <el-table-column label="负责人" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def3 ? JSON.parse(innerScope.row.def3).def1 : '暂无' }}
          </template>
        </el-table-column>
      </template>
    </calculationTable>
    <packPriceListVue v-model:packPriceList="packPriceList" v-model:apiName="apiName" @delete="handleDelete"
      @addQuote="handleAddPackPrice" ref="packPriceListRef">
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
  </div>
</template>

<script setup name="Inpackprice">
import { listMain, getMain, delMain, addMain, updateMain, updateMainBatch, listDetails } from "@/api/cost/calculation/main.js";
import { listOutpackprice, getOutpackprice, delOutpackprice, addOutpackprice, updateOutpackprice, POSTBatchOutpackprice, listNoPageOutpackprice } from "@/api/cost/outpackprice";
import { approvePass } from "@/api/cost/index.js";
import calculationTable from "../componts/calculationTable.vue";
import packPriceListVue from "../componts/packPriceList.vue";
const { proxy } = getCurrentInstance();

const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const apiNameTable = ref(listMain)
const apiName = ref(listNoPageOutpackprice)
const packPriceListRef = ref(null)
const tableRef = ref(null)
const submitBtnLoad = ref(false)
const dialogVisible = ref(false)
const info = ref({})
const packPriceList = ref({
  open: false,
  id: null,
  title: null
})
const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    params: {
      approvalNode: 3,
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
  },
});
const { queryParams } = toRefs(data);

/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  tableRef.value.getList();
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
function handleReportOpen (row, outerRow) {
  const data = outerRow.costEstimationProductList.map(res => JSON.parse(res.def3).hasSure)
  const isAllSame = data.some(item => item == undefined)
  if (isAllSame) {
    proxy.$modal.msgError("请先添加外包材报价");
    return
  }
  if (row.def3) {
    dialogVisible.value = true
    info.value = {
      params: {
        nodeId: JSON.parse(row.def3).def2,
        instanceCode: outerRow.approvalId,
        loginName: JSON.parse(row.def3).loginName
      }
    }
  }
}
async function handleReport () {
  submitBtnLoad.value = true
  await approvePass(info.value)
  proxy.$modal.msgSuccess("操作成功");
  submitBtnLoad.value = false
  dialogVisible.value = false
  await tableRef.value.getList();
}
function handleAddQuote (row) {
  packPriceList.value.open = true;
  packPriceList.value.id = JSON.parse(row?.def3)?.id
  packPriceList.value.title = '新增外包材报价'
}
function handleViewQuote (row) {
  console.log(row.def3);
  packPriceList.value.open = true;
  packPriceList.value.id = JSON.parse(row?.def3)?.id
  packPriceList.value.title = '查看外包材报价'
}
function handleAddPackPrice (list) {
  console.log(list);
  POSTBatchOutpackprice(list).then(res => {
    proxy.$modal.msgSuccess("新增成功");
    packPriceList.value.title = '查看外包材报价'
    packPriceListRef.value.getList();
    packPriceList.value.open = true;
    tableRef.value.getList();
  })
}

</script>