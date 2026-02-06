<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="100px">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="审批编号" prop="approveNo" style="width: 100%;">
            <el-input v-model.trim="queryParams.approveNo" placeholder="请输入审批编号" clearable></el-input>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="渠道" prop="channel" style="width: 100%;">
            <el-select v-model="queryParams.channel" placeholder="请选择渠道" clearable>
              <el-option v-for="dict in price_contract_channel" :key="dict.value" :label="dict.label"
                :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="终端销售区域" prop="terminalSalesArea" style="width: 100%;">
            <el-select v-model="queryParams.terminalSalesArea" placeholder="请选择终端销售区域" clearable>
              <el-option v-for="dict in price_contract_terminal_sales_area" :key="dict.value" :label="dict.label"
                :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="客户" prop="customerName" style="width: 100%;">
            <el-input v-model.trim="queryParams.customerName" placeholder="请输入客户名称" clearable></el-input>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="产品编码" prop="productCode" style="width: 100%;">
            <el-input v-model.trim="queryParams.productCode" placeholder="请输入产品编码" clearable></el-input>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="产品名称" prop="productName" style="width: 100%;">
            <el-input v-model.trim="queryParams.productName" placeholder="请输入产品名称" clearable></el-input>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="审批状态" prop="finalJudgmentResult" style="width: 100%;">
            <el-select v-model="queryParams.finalJudgmentResult" placeholder="请选择审批状态" clearable>
              <el-option v-for="dict in finalJudgmentResult" :key="dict.value" :label="dict.label"
                :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <!-- <el-col :xs="24" :sm="12" :md="12" :lg="6" :xl="6">
          <el-form-item label="机制审批结果" prop="mechainsmStatus" style="width: 100%;">
            <el-select v-model="queryParams.mechainsmStatus" placeholder="请选择审批状态" clearable>
              <el-option v-for="dict in mechainsmStatus" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
        </el-col> -->
        <div style="margin-left: auto;">
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </div>
      </el-row>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd"
          v-hasPermi="['pricecontract:main:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
          v-hasPermi="['pricecontract:main:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="mainList" @selection-change="handleSelectionChange"
      :span-method="objectSpanMethod" border height="60vh" :row-class-name="tableRowClassName">
      <el-table-column v-for="item in filteredColumns" :key="item.prop" :label="item.label" :prop="item.prop"
        :width="item.width" show-overflow-tooltip :align="item.align || 'center'">
        <template #default="scope">
          <el-button link type="primary" @click="handleView(scope.row)" v-if="item.prop == 'approveNo'">
            {{ scope.row.approveNo }}
          </el-button>
          <div v-else-if="item.prop == 'customerName'"
            :class="{ 'text-red': !(scope.row.customerCode != '' && scope.row.customerCode != null && scope.row.customerCode != undefined) }">
            {{ item.formatter(scope.row[item.prop]) }}
          </div>
          <span v-else-if="item.prop == 'channel'">
            <dict-tag :options="price_contract_channel" :value="scope.row.channel" />
          </span>
          <span v-else-if="item.prop == 'finalJudgmentResult'">
            <el-tag :type="finalJudgmentResult.find(item => item.value == scope.row.finalJudgmentResult)?.color"
              v-if="finalJudgmentResult.find(item => item.value == scope.row.finalJudgmentResult)?.label.length > 0"
              @click="openProgressDialog(scope.row)" style="cursor: pointer;">
              {{finalJudgmentResult.find(item => item.value == scope.row.finalJudgmentResult).label}}</el-tag>
          </span>
          <span v-else-if="item.prop == 'mechainsmStatus'">
            <el-tag :type="mechainsmStatus.find(item => item.value == scope.row.mechainsmStatus)?.color"
              v-if="mechainsmStatus.find(item => item.value == scope.row.mechainsmStatus)?.label.length > 0">
              {{mechainsmStatus.find(item => item.value == scope.row.mechainsmStatus).label}}</el-tag>
          </span>
          <dict-tag :options="offline_result" :value="scope.row[item.prop]"
            v-else-if="item.prop == 'priceAEvaluation' || item.prop == 'secondHandPriceEvaluation' || item.prop == 'grossMarginEvaluation'" />
          <span v-else-if="item.prop == 'distributorGrossMarginGuarantee'">
            <div v-if="scope.row.channel == '3'">
              <span
                v-if="scope.row.distributorGrossMarginGuarantee != scope.row.distributorGrossMarginGuaranteeOriginal">
                <span style="  color: #999;text-decoration: line-through;">
                  {{ (scope.row.distributorGrossMarginGuaranteeOriginal * 100 || 0).toFixed(1) }}%
                </span>
                /
                <span style="color: #409eff;">{{ item.formatter(scope.row[item.prop]) }}</span>
              </span>
              <span
                :style="{ color: isHighMarginGuarantee(scope.row.distributorGrossMarginGuarantee) ? '#f56c6c' : 'inherit' }"
                v-else>
                {{ item.formatter(scope.row[item.prop]) }}
              </span>

            </div>
            <div v-if="scope.row.channel != '3'">
              <span
                :style="{ color: isHighMarginGuarantee(scope.row.distributorGrossMarginGuarantee) ? '#f56c6c' : 'inherit' }">
                {{ item.formatter(scope.row[item.prop]) }}
              </span>
            </div>
          </span>
          <span v-else-if="item.prop == 'channelPartnerGrossMarginGuarantee'">
            <div v-if="scope.row.channel == '3'">
              <span
                v-if="scope.row.channelPartnerGrossMarginGuarantee != scope.row.channelPartnerGrossMarginGuaranteeOriginal">
                <span style="color: #999;text-decoration: line-through;">
                  {{ (scope.row.channelPartnerGrossMarginGuaranteeOriginal * 100 || 0).toFixed(1) }}%
                </span>
                /
                <span style="color: #409eff;"> {{ item.formatter(scope.row[item.prop]) }}</span>
              </span>
              <span
                :style="{ color: isHighMarginGuarantee(scope.row.channelPartnerGrossMarginGuarantee) ? '#f56c6c' : 'inherit' }"
                v-else>
                {{ item.formatter(scope.row[item.prop]) }}
              </span>
            </div>
            <div v-if="scope.row.channel != '3'">
              <span
                :style="{ color: isHighMarginGuarantee(scope.row.channelPartnerGrossMarginGuarantee) ? '#f56c6c' : 'inherit' }">
                {{ item.formatter(scope.row[item.prop]) }}
              </span>
            </div>
          </span>
          <span v-else> {{ item.formatter(scope.row[item.prop]) }}</span>

        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" fixed="right" prop="operation_edit">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row, 'edit')"
            v-if="scope.row.finalJudgmentResult == '-1' && (scope.row.createBy === userStore.userInfo.userName)">编辑</el-button>
          <el-button link type="primary" icon="Plus" @click="handleCancel(scope.row)"
            v-if="scope.row.finalJudgmentResult == '0' && (scope.row.createBy === userStore.userInfo.userName)">撤回</el-button>
          <el-button link type="primary" icon="Plus" @click="handleEdit(scope.row, 'copy')">复用</el-button>
          <el-button link type="primary" icon="Delete" @click="handleRemove(scope.row, 'delete')"
            v-if="(scope.row.finalJudgmentResult == '-1' || scope.row.finalJudgmentResult == '3' || scope.row.finalJudgmentResult == '6') && (scope.row.createBy === userStore.userInfo.userName)">删除</el-button>
          <el-button link type="primary" icon="Delete" @click="handleRemove(scope.row, 'delete')"
            v-if="userStore.userInfo.userName === 'admin' && scope.row.approveDeptName === '财务信息部'">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" :page-sizes="[50, 100, 150, 200]" @pagination="getList" />
    <el-dialog v-model="dialogVisible" title="是否确认撤回吗？" width="500" :before-close="handleClose">
      <span>是否确认撤回？一旦撤回，无法恢复。</span>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleCancelApproval">
            确认
          </el-button>
        </div>
      </template>
    </el-dialog>
    <StepItem v-model:stepListOpen="progressDialogVisible" v-model:stepList="progressList"></StepItem>
  </div>
</template>

<script setup name="MechanismList">
import { sonList, cancelApproval, getProgress, deleteContract } from "@/api/mechanism";
import { useRouter, useRoute } from 'vue-router';
import useUserStore from '@/store/modules/user'
import StepItem from '@/views/pricecontract/compents/stepItem.vue'
const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { price_contract_product_nature, price_contract_business_scenario, offline_result, price_contract_channel, price_contract_terminal_sales_area, offline_gift_type, offline_rebate_method } = proxy.useDict('price_contract_product_nature', 'price_contract_business_scenario', 'offline_result', 'price_contract_channel', 'price_contract_terminal_sales_area', 'offline_gift_type', 'offline_rebate_method');
const router = useRouter();
const route = useRoute();
console.log(route);

const mainList = ref([]);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const dialogVisible = ref(false);
const progressDialogVisible = ref(false);
const progressList = ref([]);
const instanceCode = ref('');
const spanArr = ref([])
const finalJudgmentResult = [
  { value: '0', label: '审批中', color: 'primary' },
  { value: '1', label: '已通过', color: 'success' },
  { value: '2', label: '已拒绝', color: 'danger' },
  { value: '3', label: '已取消', color: 'warning' },
  { value: '4', label: '已删除', color: 'danger' },
  { value: '6', label: '已撤回', color: 'danger' },
  { value: '-1', label: '待提交', color: 'primary' },
]
const mechainsmStatus = [
  { value: '0', label: '进行中', color: 'primary' },
  { value: '1', label: '通过', color: 'success' },
  { value: '2', label: '拒绝', color: 'danger' },
]
const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 50,
    approveNo: null,
    approveDeptId: null,
    approveDeptName: null,
    channel: null,
    terminalSalesArea: null,
    businessBackground: null,
    finalJudgmentResult: null,
    def1: null,
    def2: null,
    def3: null,
    def4: null,
    def5: null,
    def6: null,
    def7: null,
    def8: null,
    def9: null,
    def10: null
  },
});

const { queryParams } = toRefs(data);
const product_category = ref([
  { label: '礼盒', value: '1' },
  { label: '单品', value: '2' }
])
const allColumns = [
  { label: '审批编号', prop: 'approveNo', width: '130px', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '序号', prop: 'serialNum', width: '50px', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '机制ID', prop: 'sonId', width: '100px', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '机制名称', prop: 'def1', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '审批创建时间', prop: 'def4', width: '100px', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '审批结束时间', prop: 'def5', width: '100px', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  {
    label: '审批状态', prop: 'finalJudgmentResult', width: '90px', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => finalJudgmentResult.find(item => item.value == v)?.label
  },
  { label: '申请人', prop: 'nickName', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '申请部门', prop: 'approveDeptName', width: '100px', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '渠道', prop: 'channel', visible: { 2: true, 3: true, 1: true }, formatter: (v) => price_contract_channel.value.find(item => item.value == v)?.label },

  { label: '产品编码', width: '130px', prop: 'productCode', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '产品名称', width: '300px', align: 'left', prop: 'productName', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '产品规格', width: '110px', prop: 'productSpec', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  {
    label: '产品性质', prop: 'productNature', visible: { 2: true, 3: true, 1: true }, formatter: (v) => price_contract_product_nature.value.find(item => item.value == v)?.label
  },
  { label: '零售价', prop: 'retailPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '数量', prop: 'quantity', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: 'A价', prop: 'priceA', visible: { 2: true, 3: false, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '二手价', prop: 'secondHandPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '原供货价', prop: 'originalSupplyPrice', visible: { 2: true, 3: false, 1: false }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '原供货折扣', prop: 'originalSupplyDiscount', visible: { 2: true, 3: false, 1: false }, formatter: (v) => Number(v * 100)?.toFixed(1) + '%' },
  { label: '申请单位供货价', prop: 'appliedSupplyPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '申请单位供货折扣率', prop: 'appliedSupplyDiscount', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v * 100)?.toFixed(1) + '%' },
  { label: '终端销售区域', prop: 'terminalSalesArea', visible: { 2: true, 3: true, 1: true }, formatter: (v) => price_contract_terminal_sales_area.value.find(item => item.value == v)?.label },
  {
    label: '客户名称', width: '170px', fixed: 'left', prop: 'customerName', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  { label: '货品类别', width: '100px', prop: 'sonDef3', visible: { 2: true, 3: false, 1: false }, formatter: (v) => product_category.value.find(item => item.value == v)?.label },
  {
    label: '终端销售渠道', width: '100px', prop: 'terminalSalesChannel', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '申请供货价', width: '80px', prop: 'sonOriginalSupplyPrice', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请供货折扣率', width: '80px', prop: 'sonOriginalSupplyDiscount', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '配赠类型', prop: 'incentiveType', width: '100px', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => offline_gift_type.value.find(item => item.value == v)?.label
  },
  {
    label: '配赠比例', width: '100px', prop: 'incentiveRatio', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '返利方式', prop: 'rebateMethod', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => offline_rebate_method.value.find(item => item.value == v)?.label
  },
  {
    label: '返货比例', prop: 'rebateGoodsRatio', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '年框货返比例', prop: 'annualRebateRate', visible: { 2: false, 3: false, 1: true },
    formatter: (v) => Number(v * 100 || 0)?.toFixed(1) + '%'
  },
  {
    label: '返现金额', prop: 'rebateCashAmount', visible: { 2: false, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售政策', width: '150px', prop: 'appliedTerminalPolicy', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => v
  },
  {
    label: '供货底价', prop: 'supplyFloorPrice', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '供货底价折扣率', width: '80px', prop: 'supplyFloorDiscountRate', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '经销商毛保比例', width: '80px', prop: 'distributorGrossMarginGuarantee', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '渠道商毛保比例', width: '80px', prop: 'channelPartnerGrossMarginGuarantee', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '满足毛保要求的最低价格', width: '80px', prop: 'minPriceForGmg', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售价-日常', width: '80px', prop: 'appliedDailyRetailPrice', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售机制-日常', width: '170px', prop: 'appliedDailyMechanism', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v
  },
  {
    label: '申请终端销售价-大促', width: '80px', prop: 'appliedPromoRetailPrice', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售机制-大促', width: '170px', prop: 'appliedPromoMechanism', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v
  },
  {
    label: '执行开始时间', width: '100px', prop: 'effectiveStartTime', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '执行结束时间', width: '100px', prop: 'effectiveEndTime', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: 'A价评估结果', width: '100px', prop: 'priceAEvaluation', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  {
    label: '二手价合计', width: '100px', prop: 'secondHandPriceSum', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2),

  },
  {
    label: '最低价与二手价差额', width: '100px', prop: 'def2', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v || 0)?.toFixed(2)
  },
  {
    label: '二手价评估结果', width: '100px', prop: 'secondHandPriceEvaluation', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  {
    label: '毛利率', width: '90px', prop: 'grossMargin', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(2) + '%', fixed: 'right'
  },
  {
    label: '毛利率评估结果', width: '100px', prop: 'grossMarginEvaluation', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label, fixed: 'right'
  },
  {
    label: '机制审批结果', width: '100px', prop: 'mechainsmStatus', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => mechainsmStatus.find(item => item.value == v)?.label
  },
];
// 根据当前渠道筛选可见列
const filteredColumns = computed(() => {
  return allColumns.filter(col => {
    const hasPermission = userStore.permissions.includes(`disable:PriceContractApplicationSon:${col.prop}`) || userStore.permissions.includes(`disable:PriceContractApplicationGrandson:${col.prop}`);
    return !hasPermission
  })
});

// 检查毛保比例是否大于20%
const isHighMarginGuarantee = (value) => {
  if (value === null || value === undefined) return false;
  return Number(value) > 0.20;
};


/** 查询合同价格申请主表列表 */
function getList () {
  loading.value = true;
  sonList(queryParams.value).then(response => {
    mainList.value = response.rows;
    total.value = response.total;
    loading.value = false;
    computeSpanMethod()
    // computeSpanMethodSon()
  });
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
  router.push({
    path: '/priceOffline/mechanism',
  })
}

/** 导出按钮操作 */
function handleExport () {
  proxy.download('pricecontract/main/export', {
    ...queryParams.value
  }, `合同价格测算表_${new Date().getTime()}.xlsx`)
}
function handleView (row) {
  console.log(row, 'to view');
  router.push({
    path: '/pricecontract/mechanism-item/mechanism/' + row.mainId,
  })
}
function handleEdit (row, type) {
  router.push({
    path: '/priceOffline/mechanism',
    query: {
      id: row.mainId,
      handleType: type
    }
  })
}
function handleRemove (row) {
  proxy.$modal.confirm('确认删除该审批流的所有机制吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    console.log(row);
    deleteContract([row.mainId]).then(response => {
      getList();
      proxy.$modal.msgSuccess('删除成功');
    })
  }).catch(() => {
    proxy.$modal.msgWarning('取消删除');
  });
}

function handleCancel (row) {
  dialogVisible.value = true;
  instanceCode.value = row.mainDef1;

}
function handleClose () {
  dialogVisible.value = false;
}
function handleCancelApproval () {
  cancelApproval({
    instanceCode: instanceCode.value
  }).then(response => {
    getList();
    proxy.$modal.msgSuccess('撤回成功');
    dialogVisible.value = false;
  })
}
// 计算行合并的方法
function computeSpanMethod () {
  const spanArrTemp = []
  // 初始化结果数组
  mainList.value.forEach(() => {
    spanArrTemp.push({ approveNoSpan: 0, sonIdSpan: 0 })
  })
  // 计算 approveNo 的连续合并
  let approveNoIndex = 0
  while (approveNoIndex < mainList.value.length) {
    const currentApproveNo = mainList.value[approveNoIndex].approveNo
    let count = 1
    // 向后查找连续相同的 approveNo
    while (
      approveNoIndex + count < mainList.value.length &&
      mainList.value[approveNoIndex + count].approveNo === currentApproveNo
    ) {
      count++
    }
    // 设置合并信息
    spanArrTemp[approveNoIndex].approveNoSpan = count
    for (let i = 1; i < count; i++) {
      spanArrTemp[approveNoIndex + i].approveNoSpan = 0
    }
    approveNoIndex += count
  }
  // 计算 sonId 的连续合并
  let sonIdIndex = 0
  while (sonIdIndex < mainList.value.length) {
    const currentSonId = mainList.value[sonIdIndex].sonId
    let count = 1
    // 向后查找连续相同的 sonId
    while (
      sonIdIndex + count < mainList.value.length &&
      mainList.value[sonIdIndex + count].sonId === currentSonId
    ) {
      count++
    }
    // 设置合并信息
    spanArrTemp[sonIdIndex].sonIdSpan = count
    for (let i = 1; i < count; i++) {
      spanArrTemp[sonIdIndex + i].sonIdSpan = 0
    }
    sonIdIndex += count
  }
  spanArr.value = spanArrTemp
}
async function openProgressDialog (row) {
  if (row.mainDef1 == '') {
    proxy.$modal.msgError('合同价格测算未提交，无法查看审批流程');
    return;
  }
  const response = await getProgress({ instanceCode: row.mainDef1 })
  progressDialogVisible.value = true;
  progressList.value = response.data.allTasks.reverse();
}
function objectSpanMethod ({ row, column, rowIndex, columnIndex }) {
  if (column.property === 'approveNo' || column.property === 'operation_edit' || column.property === 'finalJudgmentResult' || column.property === 'def4' || column.property === 'def5' || column.property === 'nickName' || column.property === 'approveDeptName' || column.property === 'channel') {
    return {
      rowspan: spanArr.value[rowIndex].approveNoSpan,
      colspan: spanArr.value[rowIndex].approveNoSpan > 0 ? 1 : 0
    }
  } else if (column.property === 'sonId' || column.property === 'mechainsmStatus') {
    return {
      rowspan: spanArr.value[rowIndex].sonIdSpan,
      colspan: spanArr.value[rowIndex].sonIdSpan > 0 ? 1 : 0
    }
  }
  return {
    rowspan: 1,
    colspan: 1
  }
}
const tableRowClassName = ({
  row,
  rowIndex,
}) => {
  // 第一行特殊处理
  if (rowIndex === 0) {
    return 'success-row'
  }

  const currentSonId = row.sonId
  const prevRow = mainList.value[rowIndex - 1]
  const isSame = prevRow && prevRow.sonId === currentSonId

  console.log(`第${rowIndex}行与第${rowIndex - 1}行sonId是否一致:`, isSame);

  // 如果和上一行一致，使用相同颜色
  if (isSame) {
    // 获取上一行的颜色
    const prevRowElement = document.querySelector(`.el-table__row:nth-child(${rowIndex})`)
    if (prevRowElement) {
      const hasSuccess = prevRowElement.classList.contains('success-row')
      return hasSuccess ? 'success-row' : 'warning-row'
    }
    return 'success-row'
  } else {
    // 不一致时，切换颜色
    // 获取上一行的颜色，然后取反
    const prevRowElement = document.querySelector(`.el-table__row:nth-child(${rowIndex})`)
    if (prevRowElement) {
      const hasSuccess = prevRowElement.classList.contains('success-row')
      return hasSuccess ? 'warning-row' : 'success-row'
    }
    return rowIndex % 2 === 0 ? 'success-row' : 'warning-row'
  }
}
getList();
</script>
<style scoped lang="scss">
.text-red {
  position: relative;
  display: block;
  width: 100%;
  line-height: 35px;

  &::after {
    content: "新";
    position: absolute;
    top: -1px;
    right: -13px;
    width: 20px;
    height: 15px;
    border-radius: 10px;
    color: #fff;
    background: #f56c6cb0;
    font-size: 10px;
    line-height: 15px;
    text-align: center;
  }
}

/* 使用深度选择器确保样式生效 */
::v-deep .el-table .warning-row {
  background-color: var(--el-color-warning-light-9);
}

::v-deep .el-table .success-row {
  background-color: var(--el-color-success-light-9);
}

/* 或者直接使用background-color */
::v-deep .el-table .warning-row {
  background-color: #fdf6ec;
}

::v-deep .el-table .success-row {
  background-color: #f0f9eb;
}
</style>
