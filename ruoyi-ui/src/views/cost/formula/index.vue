<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="68px">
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
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="需求场景" prop="scene" style="width: 100%;">
            <el-input v-model="queryParams.scene" placeholder="请输入需求场景" clearable @keyup.enter="handleQuery" />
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
        <div v-if="outerRow.def2 == 1">
          <el-button link type="primary" @click="handleAddQuote(innerRow)"
            v-if="outerRow.approvalStatus == 0 && (innerRow.def3 ? JSON.parse(innerRow.def3).approvalStatus != 1 : false)"
            v-hasPermi="['cost:flow:edit']">确认配方</el-button>
        </div>
      </template>
      <template #productItem>
        <el-table-column label="配方维护员" align="center" fixed="right">
          <template #default="innerScope">
            {{ innerScope.row.def3 ? JSON.parse(innerScope.row.def3).def1 : '暂无' }}
          </template>
        </el-table-column>
        <el-table-column label="是否确认配方" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def3 ? (JSON.parse(innerScope.row.def3).hasSure == 1 ? '否' :
              JSON.parse(innerScope.row.def3).hasSure == 0 ? '是' : '未确认') : '暂无' }}
          </template>
        </el-table-column>
        <el-table-column label="未确认配方原因" align="center" width="120">
          <template #default="innerScope">
            {{ innerScope.row.def3 ? JSON.parse(innerScope.row.def3).reason : '暂无' }}
          </template>
        </el-table-column>
      </template>
    </calculationTable>

    <el-dialog v-model="packPriceList.open" title="是否确认配方" width="40%" append-to-body draggable destroy-on-close>
      <el-row :gutter="20" style="margin: 10px 0;">
        <el-col :span="12">生产企业&nbsp;&nbsp;&nbsp;&nbsp;{{ packPriceList.subject == 0 ? '西巨' : '陕巨' }}</el-col>
        <el-col :span="12">产品编码&nbsp;&nbsp;&nbsp;&nbsp;{{ packPriceList.productCode }}</el-col>
        <el-col :span="12">产品名称&nbsp;&nbsp;&nbsp;&nbsp;{{ packPriceList.productName }}</el-col>
        <el-col :span="12">规格&nbsp;&nbsp;&nbsp;&nbsp;{{ packPriceList.specs }}</el-col>
        <el-col :span="12">计量单位&nbsp;&nbsp;&nbsp;&nbsp;{{ packPriceList.baseUnit }}</el-col>
      </el-row>
      <div>请确认BIP系统的产品BOM是否可用于成本计算</div>
      <el-radio-group v-model="packPriceList.hasSure" class="ml-4">
        <el-radio value="0" size="large">是</el-radio>
        <el-radio value="1" size="large">否</el-radio>
      </el-radio-group>
      <el-input v-model="packPriceList.reason" :rows="2" type="textarea" placeholder="请输入原因"
        v-if="packPriceList.hasSure == 1" />
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="packPriceList.open = false">取消</el-button>
          <el-button type="primary" @click="confirmFormula">
            确认
          </el-button>
        </span>
      </template>
    </el-dialog>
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

<script setup name="Formula">
import { listMain, } from "@/api/cost/calculation/main.js";
import { updateCostFlow, approvePass } from "@/api/cost/index.js";
import calculationTable from "../componts/calculationTable.vue";
import { ElMessageBox } from 'element-plus'
const { proxy } = getCurrentInstance();

const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const apiNameTable = ref(listMain)
const tableRef = ref(null)
const submitBtnLoad = ref(false)
const dialogVisible = ref(false)
const info = ref({})
const packPriceList = ref({
  open: false,
  id: null,
  hasSure: null,
  reason: null
})
const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  params: {
    approvalNode: 1,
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
});
const route = useRoute();
watch(() => route.query.approvalNo, (newVal, oldVal) => {
  console.log(route, route.query.approvalNo, 'watch');
  if (newVal) {
    queryParams.value.pageNum = 1;
    queryParams.value.approvalNo = newVal;
    queryParams.value.params.approvalNode = '1'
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


/** 导出按钮操作 */
function handleExport () {
  proxy.download('cost/outpackprice/export', {
    ...queryParams.value
  }, `outpackprice_${new Date().getTime()}.xlsx`)
}

async function handleReportOpen (row, outerRow) {
  const filterList = outerRow.costEstimationProductList.filter(res => JSON.parse(res.def3).loginName === JSON.parse(row.def3).loginName)
  const isAllSame = filterList.map(item => JSON.parse(item.def3).hasSure).some(item => item == undefined || item == null)
  // console.log(filterList.map(item => JSON.parse(item.def3).hasSure));
  console.log(isAllSame);

  if (isAllSame) {
    proxy.$modal.msgError("请先确认配方");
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
  await approvePass(info.value).then(res => {
    proxy.$modal.msgSuccess("操作成功");
    dialogVisible.value = false
    tableRef.value.getList();
  }).finally(() => {
    submitBtnLoad.value = false
  })
}
function handleAddQuote (row) {
  packPriceList.value.open = true;
  packPriceList.value.id = JSON.parse(row?.def3)?.id
  packPriceList.value.hasSure = String(JSON.parse(row?.def3)?.hasSure) || null
  packPriceList.value.reason = JSON.parse(row?.def3)?.reason || null
  packPriceList.value.subject = row.subject || null
  packPriceList.value.productCode = row.productCode || null
  packPriceList.value.productName = row.productName || null
  packPriceList.value.specs = row.specs || null
  packPriceList.value.baseUnit = row.baseUnit || null
}
function confirmFormula () {
  if (packPriceList.value.hasSure != 0 && packPriceList.value.hasSure != 1) {
    proxy.$modal.msgError("请选择是否确认配方");
    return
  }
  if (packPriceList.value.hasSure == 1 && packPriceList.value.reason == undefined) {
    proxy.$modal.msgError("请输入原因");
    return
  }
  updateCostFlow(packPriceList.value).then(res => {
    proxy.$modal.msgSuccess("操作成功");
    packPriceList.value.open = false
    packPriceList.value.hasSure = null
    packPriceList.value.reason = null
    tableRef.value.getList();
  })
}
</script>