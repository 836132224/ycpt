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
          <el-form-item label="产品名称" prop="productName" style="width: 100%;">
            <el-input v-model="queryParams.productName" placeholder="请输入产品名称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
              <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="规格" prop="specs" style="width: 100%;">
            <el-input v-model="queryParams.specs" placeholder="请输入规格" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>
        <!-- <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="是否待办" prop="flag" style="width: 100%;">
            <el-select v-model="queryParams.flag" placeholder="请选择是否待办">
              <el-option label="待办" value="0" />
              <el-option label="已办" value="1" />
            </el-select>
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
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['cost:main:add']">新增</el-button>
      </el-col>
    </el-row>
    <calculationTable v-model:queryParams="queryParams" v-model:apiName="apiNameTable" ref="tableRef" @copy="handleCopy"
      @revoke="handleRevoke" :isApproval="true">
      <template #tableColumn="{ outerRow }">
        <el-button link type="primary" @click="handleToPage(outerRow, 'approval')"
          v-if="outerRow.approvalStatus != '4'">审批详情</el-button>
        <el-button link type="primary" @click="handleRevoke(outerRow)" v-hasPermi="['approval:main:edit']"
          v-if="outerRow.approvalStatus == '0' && outerRow.createBy == userStore.userInfo.phonenumber">撤销</el-button>
        <el-button link type="primary" @click="handleCopy(outerRow)" v-hasPermi="['approval:main:edit']"
          v-if="outerRow.approvalStatus == '4'">复用</el-button>
      </template>
    </calculationTable>
  </div>
</template>

<script setup name="CostApprovalList">
import { listMain, mainnewList } from "@/api/cost/calculation/main.js";
import { revokeProcess, updateStatus } from "@/api/workflow.js";
import calculationTable from "../componts/calculationTable.vue";
import useUserStore from '@/store/modules/user'
import { onActivated, watchEffect } from "vue";
const { proxy } = getCurrentInstance();
const userStore = useUserStore();
const router = useRouter()
const apiNameTable = ref(mainnewList)
const showSearch = ref(true);
const tableRef = ref(null)
const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    approvalId: null,
    approvalNo: null,
    subject: null,
    scene: null,
    hasSecond: null,
    approvalStatus: null,
  },
});

const { queryParams } = toRefs(data);
onActivated(() => {
  handleQuery()
})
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

/** 跳转成本分摊详情页 */
function handleToPage (row, type) {
  proxy.$router.push({
    path: '/cost/approval-item/approval/' + row.approvalNo,
  })
}
function handleAdd () {
  // cancelBtn()
  // cancelForm()
  // open.value = true;
  // productInfo.value.queryParams.approvalId = null
  // apiName.value = listProduct
  // title.value = "添加产品信息";
  // return
  router.push({
    path: '/cost/addResolve',
    query: {
      type: 'addresolve'
    }
  })
}
/** 修改按钮操作 */
function handleCopy (row) {
  router.push({
    path: '/cost/addResolve',
    query: {
      type: 'copyresolve',
      id: row.id,
    }
  })
}
function handleRevoke (row) {
  proxy.$modal.confirm("确认撤销此审批流吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(() => {
    console.log(row);
    revokeProcess({
      procInsId: row.approvalId,
      taskId: row.taskId,
    }).then(async res => {
      proxy.$modal.msgSuccess("操作成功");
      await updateStatus({ approvalId: row.approvalId, approvalStatus: 4 })
      tableRef.value?.getList();
    })
  })
}
</script>
