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
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <calculationTable v-model:queryParams="queryParams" v-model:apiName="apiNameTable" ref="tableRef"
      :isApproval="true">
      <template #tableColumn="{ outerRow }">
        <!-- flag 通用判断审批权限 0有 1没有   v-if="outerRow.hasSecond != 1 && outerRow.approvalStatus == 0 && outerRow.flag == 0"-->
        <el-button link type="primary" @click="handleToPage(outerRow, 'approval')"
          v-if="outerRow.hasSecond != 1 && outerRow.approvalStatus == 0 && outerRow.flag == 0">审批</el-button>
        <!--    v-if="outerRow.hasSecond != 1" -->
        <el-button link type="primary" @click="handleToPage(outerRow, 'view')"
          v-if="outerRow.hasSecond != 1">查看</el-button>
      </template>
    </calculationTable>
  </div>
</template>

<script setup name="Apportion">
import { listMain, } from "@/api/cost/calculation/main.js";
import calculationTable from "../componts/calculationTable.vue";

const { proxy } = getCurrentInstance();
const apiNameTable = ref(listMain)
const showSearch = ref(true);
const tableRef = ref(null)
const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    params: {
      approvalNode: 6,
    },
    approvalId: null,
    approvalNo: null,
    subject: null,
    scene: null,
    hasSecond: null,
    approvalStatus: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null
  },
});

const { queryParams } = toRefs(data);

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
    path: '/cost/apportion-item/apportion/' + row.approvalNo,
    query: {
      pageType: type
    }
  })
}
</script>
