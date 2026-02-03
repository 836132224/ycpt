<template>
  <div class="app-container" v-loading="pageLoading">
    <el-form ref="mainRef" :model="mainForm" label-width="120px">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="12" :md="12" :lg="4" :xl="4">
          <el-form-item label="申请人">
            {{ mainForm.nickName }}
          </el-form-item>
        </el-col>
        <el-col :xs="12" :sm="12" :md="12" :lg="4" :xl="4">
          <el-form-item label="申请部门">
            {{ mainForm.approveDeptName }}
          </el-form-item>
        </el-col>
        <el-col :xs="12" :sm="12" :md="12" :lg="4" :xl="4">
          <el-form-item label="渠道">
            {{price_contract_channel.find(item => item.value == mainForm.channel)?.label}}
          </el-form-item>
        </el-col>
        <el-col :xs="12" :sm="12" :md="12" :lg="4" :xl="4">
          <el-form-item label="终端销售区域">
            {{price_contract_terminal_sales_area.find(item => item.value == mainForm.terminalSalesArea)?.label}}
          </el-form-item>
        </el-col>
        <el-col :xs="12" :sm="12" :md="12" :lg="4" :xl="4">
          <el-form-item label="审批编号">
            {{ mainForm.approveNo }}
          </el-form-item>
        </el-col>
        <el-col :xs="12" :sm="12" :md="12" :lg="4" :xl="4">
          <el-form-item label="审批状态">
            <el-tag :type="finalJudgmentResult.find(item => item.value == mainForm.finalJudgmentResult)?.color"
              v-if="finalJudgmentResult.find(item => item.value == mainForm.finalJudgmentResult)?.label.length > 0">
              {{finalJudgmentResult.find(item => item.value == mainForm.finalJudgmentResult).label}}</el-tag>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24">
          <el-form-item label="业务背景" prop="businessBackground">
            <div style="width: 100%;max-height: 5vh;overflow-y: auto;">
              {{ mainForm.businessBackground }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24">
        <el-form-item label="附件">
          <div style="width: 100%;border: 1px solid #e4e7ed;margin-left: 10px;min-height: 5vh;">
            <div style="display: flex;flex-wrap: wrap;max-height: 10vh;overflow-y: auto;font-size: 12px;">
              <div v-for="(value, index) in mainForm.priceContractApplicationMainFiles" style="margin:5px  10px;">
                <div class="preview">
                  <div class="preview-file">
                    <img :src="FileIcon" alt="" style="width: 20px;height: 20px;">
                    <span style=" font-size: 12px;">{{ value.def1 }}</span>
                  </div>
                  <div class="preview-button">
                    <el-icon @click="handlePreview(value)" class="preview-button-item">
                      <View />
                    </el-icon>
                    <el-icon @click="handleDownload(value)" class="preview-button-item">
                      <Download />
                    </el-icon>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-form-item>
      </el-col>
    </el-form>
    <el-row :gutter="10" class="mb8" style="margin-top: 10px;justify-content: flex-end;" v-if="isShowSubmitButton">
      <el-col :span="1.5" v-if="userStore.roles.includes('tob_offline_managerment')">
        <el-button type="primary" plain icon="CircleCheck" @click="handleGrossMarginBatch('1')">毛利率批量同意</el-button>
      </el-col>
      <el-col :span="1.5" v-if="userStore.roles.includes('tob_offline_managerment')">
        <el-button type="danger" plain icon="CircleClose" @click="handleGrossMarginBatch('2')">毛利率批量拒绝</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain icon="CircleCheck" @click="handleBatch('1')">批量同意</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="CircleClose" @click="handleBatch('2')">批量拒绝</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" icon="CircleCheck" @click="handleSubmitForm('resolve')"
          v-if="!isRejected">提交审批</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" icon="CircleClose" @click="handleSubmitForm('reject')">驳回审批</el-button>
      </el-col>
    </el-row>
    <el-form :model="queryParams" ref="queryRef" :inline="true" label-width="100px">
      <el-row :gutter="20" style="margin-top: 10px;">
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
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-row>
    </el-form>
    <el-table :data="mechanismList" row-key="id" ref="tableRef" height="50vh" style="margin-top: 10px;"
      :span-method="objectSpanMethod">
      <el-table-column label="序号" width="50px" type="index" align="center" fixed="left" />
      <el-table-column v-for="value in filteredColumns" :label="value.label" :prop="value.prop" :width="value.width"
        :show-overflow-tooltip="!value.isShow" align="center" :fixed="windowWidth > 767 ? value.fixed : false">
        <template #default="scope">
          <div v-if="value.prop == 'parent_grossMargin'">
            <div v-if="isShowSubmitButton && !(userStore.permissions.includes(`disable:PriceContractApplicationSon:grossMargin`) ||
              userStore.permissions.includes(`disable:PriceContractApplicationExportDTO:grossMargin`))">
              <el-input v-model="scope.row.parent_grossMargin" @input="handleGrossMarginChange(scope.row)" />%
            </div>
            <div v-else> {{ value.formatter(scope.row[value.prop]) }} </div>
          </div>
          <div v-else-if="value.prop == 'parent_commentList'">
            <el-tag v-if="mainForm.finalJudgmentResult == '0'">进行中</el-tag>
            <el-tag
              v-else-if="mainForm.finalJudgmentResult != '0' && scope.row.parent_commentList && scope.row.parent_commentList.length > 0 && scope.row.parent_commentList[scope.row.parent_commentList.length - 1].includes('通过')"
              type="success">
              {{ value.formatter(scope.row[value.prop]) }}</el-tag>
            <el-tag
              v-else-if="mainForm.finalJudgmentResult != '0' && scope.row.parent_commentList && scope.row.parent_commentList.length > 0 && scope.row.parent_commentList[scope.row.parent_commentList.length - 1].includes('拒绝')"
              type="danger">
              {{ value.formatter(scope.row[value.prop]) }}</el-tag>
          </div>
          <div v-else-if="value.prop == 'parent_customerName'"
            :class="{ 'text-red': !(scope.row.parent_customerCode != '' && scope.row.parent_customerCode != null && scope.row.parent_customerCode != undefined) }">
            {{ value.formatter(scope.row[value.prop]) }}
          </div>
          <div v-else-if="value.prop == 'parent_secondHandPriceEvaluation' || value.prop == 'parent_priceAEvaluation'">
            <dict-tag :options="offline_result" :value="scope.row[value.prop]" />
          </div>
          <!-- 毛利率评估结果 -->
          <div v-else-if="value.prop == 'parent_grossMarginEvaluation'">
            <div v-if="isShowSubmitButton && !(userStore.permissions.includes(`disable:PriceContractApplicationSon:grossMargin`) ||
              userStore.permissions.includes(`disable:PriceContractApplicationExportDTO:grossMargin`))">
              <el-radio-group v-model="scope.row.parent_grossMarginEvaluation"
                @change="handleEvaluationChange(scope.row)">
                <el-radio value="1" size="small"></el-radio>
                <el-radio value="2" size="small"></el-radio>
              </el-radio-group>
              <!-- <el-switch v-model="scope.row.parent_grossMarginEvaluation" size="small" active-value="1"
                inactive-value="2" @change="handleEvaluationChange(scope.row)" /> -->
            </div>
            <dict-tag :options="offline_result" :value="scope.row[value.prop]" />
          </div>
          <!-- 毛利率审批意见 -->
          <div v-else-if="value.prop == 'parent_def1'" style="max-height: 10vh;overflow-y: auto;">
            <div v-if="!(userStore.roles.includes('tob_offline_managerment'))">
              {{ scope.row.parent_def1 }}
            </div>
            <div v-else-if="userStore.roles.includes('tob_offline_managerment')">
              <el-button type="primary" icon="Edit" @click="handleOpen(scope.row)"
                v-if="(scope.row.parent_def1 == '' || scope.row.parent_def1 == null)"></el-button>
              <span v-else @click="handleOpen(scope.row)" style="cursor: pointer;color:#409eff ;">{{
                scope.row.parent_def1 }}</span>
            </div>
          </div>
          <!-- 经销商毛保比例 -->
          <div v-else-if="value.prop == 'parent_distributorGrossMarginGuarantee'">
            <div v-if="mainForm.channel == '3'">
              <span
                v-if="scope.row.parent_distributorGrossMarginGuarantee != scope.row.parent_distributorGrossMarginGuaranteeOriginal">
                <span style="  color: #999;text-decoration: line-through;">
                  {{ (scope.row.parent_distributorGrossMarginGuaranteeOriginal * 100 || 0).toFixed(1) }}%
                </span>
                /
                <span style="color: #409eff;"> {{ value.formatter(scope.row[value.prop]) }}</span>
              </span>
              <span :style="{ color: getGrossMarginColor(scope.row.parent_distributorGrossMarginGuarantee) }" v-else>
                {{ value.formatter(scope.row[value.prop]) }}
              </span>
            </div>
            <div v-if="mainForm.channel != '3'">
              <span :style="{ color: getGrossMarginColor(scope.row.parent_distributorGrossMarginGuarantee) }">
                {{ value.formatter(scope.row[value.prop]) }}
              </span>
            </div>
          </div>
          <!-- 渠道商毛保比例 -->
          <div v-else-if="value.prop == 'parent_channelPartnerGrossMarginGuarantee'">
            <div v-if="mainForm.channel == '3'">
              <span
                v-if="scope.row.parent_channelPartnerGrossMarginGuarantee != scope.row.parent_channelPartnerGrossMarginGuaranteeOriginal">
                <span style="  color: #999;text-decoration: line-through;">
                  {{ (scope.row.parent_channelPartnerGrossMarginGuaranteeOriginal * 100 || 0).toFixed(1) }}%
                </span>
                /
                <span style="color: #409eff;"> {{ value.formatter(scope.row[value.prop]) }}</span>
              </span>
              <span :style="{ color: getGrossMarginColor(scope.row.parent_channelPartnerGrossMarginGuarantee) }" v-else>
                {{ value.formatter(scope.row[value.prop]) }}
              </span>
            </div>
            <div v-if="mainForm.channel != '3'">
              <span :style="{ color: getGrossMarginColor(scope.row.parent_channelPartnerGrossMarginGuarantee) }">
                {{ value.formatter(scope.row[value.prop]) }}
              </span>
            </div>
          </div>
          <div v-else>
            {{ value.formatter(scope.row[value.prop]) }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="是否同意" align="center" width="100" :fixed="windowWidth > 767 ? 'right' : false"
        v-if="isShowSubmitButton" prop="parent_judgmentResult">
        <template #default="scope">
          <div v-if="scope.row.parent_flag == '1' || scope.row.parent_flag == ''">
            <el-radio-group v-model="scope.row.parent_judgmentResult" @change="handleChange(scope.row)">
              <el-radio value="1" size="small"></el-radio>
              <el-radio value="2" size="small"></el-radio>
            </el-radio-group>
            <el-tag type="success" v-if="scope.row.parent_judgmentResult == 1">同意</el-tag>
            <el-tag type="danger" v-if="scope.row.parent_judgmentResult == 2">拒绝</el-tag>
          </div>
          <div v-else></div>
        </template>
      </el-table-column>
      <el-table-column label="意见" align="center" width="100" :fixed="windowWidth > 767 ? 'right' : false"
        v-if="isShowSubmitButton" prop="parent_approvalComments">
        <template #default="scope">
          <div v-if="scope.row.parent_flag == 1 || scope.row.parent_flag == ''"
            style="max-height: 10vh;overflow-y: auto;">
            <el-button type="primary" icon="Edit" @click="handleOpenComments(scope.row)"
              v-if="!scope.row.parent_approvalComments"></el-button>
            <span v-else @click="handleOpenComments(scope.row)" style="cursor: pointer;color:#409eff ;">{{
              scope.row.parent_approvalComments }}</span>
          </div>
          <!-- <el-input v-model="scope.row.parent_approvalComments" type="textarea" maxlength="280" show-word-limit
            word-limit-position="outside" placeholder="请输入意见"
            v-if="scope.row.parent_flag == 1 || scope.row.parent_flag == ''" @input="handleCommentChange(scope.row)" /> -->
        </template>
      </el-table-column>
      <el-table-column label="意见汇总" align="left" width="100" :fixed="windowWidth > 767 ? 'right' : false"
        prop="parent_commentList">
        <template #default="scope">
          <div style="max-height: 10vh;overflow-y: auto;">
            <el-tooltip placement="top">
              <template #content>
                <p v-for="(item, index) in scope.row.parent_commentList" :key="index">
                <div>{{ item.split(' ')[0] }}</div>
                <div>{{ item.split(' ')[1] }} {{ item.split(' ')[2] }} {{ item.split(' ')[3] }}</div>
                </p>
              </template>
              <div>
                <p v-for="(item, index) in scope.row.parent_commentList" :key="index" style="font-size: 10px;">
                <div>{{ item.split(' ')[0] }}</div>
                <div>{{ item.split(' ')[1] }} {{ item.split(' ')[2] }} {{ item.split(' ')[3] }}</div>
                </p>
              </div>
            </el-tooltip>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <vueOffice v-model:officePreview="officePreview"></vueOffice>
    <el-dialog title="修改毛利率审批意见" v-model="updateOpen" width="400px" append-to-body draggable destroy-on-close
      :close-on-click-modal="false" :before-close="handleClose">
      <el-input v-model="updateForm.parent_def1" maxlength="280" show-word-limit word-limit-position="outside"
        :autosize="{ minRows: 2 }" type="textarea" placeholder="请输入意见" />
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handleDefChange">确 定</el-button>
          <el-button @click="handleClose">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
    <el-dialog title="修改审批意见" v-model="updateOpenComment" width="400px" append-to-body draggable destroy-on-close
      :close-on-click-modal="false" :before-close="handleCloseComment">
      <el-input v-model="updateForm.parent_approvalComments" maxlength="280" show-word-limit :autosize="{ minRows: 2 }"
        word-limit-position="outside" type="textarea" placeholder="请输入意见" />
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handleFlagChange">确 定</el-button>
          <el-button @click="handleCloseComment">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MechanismItem">
import { listMain, getMain, delMain, addMain, updateMain } from "@/api/pricecontract/main";
import { detailApprovalTask, rejectApprovalTask } from '@/api/mechanism'
import FileIcon from '@/assets/icons/file.png';
import vueOffice from "../../cost/componts/vueOffice.vue";
import useUserStore from '@/store/modules/user'
import { onMounted, ref, watch, onUnmounted } from "vue";
import { useRouter, useRoute } from 'vue-router';
const route = useRoute();
const windowWidth = ref(null)

const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { price_contract_product_nature, price_contract_business_scenario, offline_result, price_contract_channel, price_contract_terminal_sales_area, offline_gift_type, offline_rebate_method } = proxy.useDict('price_contract_product_nature', 'price_contract_business_scenario', 'offline_result', 'price_contract_channel', 'price_contract_terminal_sales_area', 'offline_gift_type', 'offline_rebate_method');
const mechanismList = ref([]);
const expandedKeys = ref([]);
const pageLoading = ref(true);
const ids = ref([])
const tableRef = ref(null)
const mainForm = ref({})
const spanArr = ref([])
const updateForm = ref({})
const officePreview = ref({
  open: false,
  docxFile: null,
  fileType: null,
  imageOpen: false,
  currprevImg: []
})
const queryParams = ref({
  customerName: '',
  productCode: '',
  productName: '',
  pageNum: 1,
  pageSize: 10,
  id: null
})
const updateOpen = ref(false)
const updateOpenComment = ref(false)
const finalJudgmentResult = [
  { value: '0', label: '审批中', color: 'primary' },
  { value: '1', label: '已通过', color: 'success' },
  { value: '2', label: '已拒绝', color: 'danger' },
  { value: '3', label: '已取消', color: 'warning' },
  { value: '4', label: '已删除', color: 'danger' },
]
const mechainsmStatus = [
  { value: '0', label: '进行中', color: 'primary' },
  { value: '1', label: '已通过', color: 'success' },
  { value: '2', label: '已拒绝', color: 'danger' },
]
const product_category = ref([
  { label: '礼盒', value: '1' },
  { label: '单品', value: '2' }
])
const allColumns = [
  {
    label: '业务场景', width: '170px', info: 'businessScenario', prop: 'parent_businessScenario', visible: { 2: true, 3: false, 1: false },
    formatter: (v) => price_contract_business_scenario.value.find(item => item.value == v)?.label
  },
  {
    label: '客户名称', width: '150px', info: 'customerName', isShow: true, fixed: 'left', prop: 'parent_customerName', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '货品类别', width: '100px', info: 'def3', prop: 'parent_def3', visible: { 2: true, 3: false, 1: false },
    formatter: (v) => product_category.value.find(item => item.value == v)?.label
  },
  {
    label: '终端销售渠道', width: '100px', info: 'terminalSalesChannel', prop: 'parent_terminalSalesChannel', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '机制审批结果', width: '170px', info: 'commentList', prop: 'parent_commentList', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v?.length > 0 ? v[v.length - 1]?.split('】')[0].split('【')[1] : ''
  },
  { label: '产品编码', width: '130px', info: 'productCode', prop: 'productCode', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '产品名称', width: '150px', info: 'productName', isShow: true, fixed: 'left', prop: 'productName', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '产品规格', width: '110px', info: 'productSpec', prop: 'productSpec', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  {
    label: '产品性质', info: 'productNature', prop: 'productNature', visible: { 2: true, 3: true, 1: true }, formatter: (v) => price_contract_product_nature.value.find(item => item.value == v)?.label
  },
  { label: '零售价', info: 'retailPrice', prop: 'retailPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '数量', info: 'quantity', prop: 'quantity', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '原供货价', info: 'originalSupplyPrice', prop: 'originalSupplyPrice', visible: { 2: true, 3: false, 1: false }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '原供货折扣', info: 'originalSupplyDiscount', prop: 'originalSupplyDiscount', visible: { 2: true, 3: false, 1: false }, formatter: (v) => Number(v * 100)?.toFixed(1) + '%' },
  { label: '申请单位供货价', info: 'appliedSupplyPrice', prop: 'appliedSupplyPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '申请单位供货折扣率', info: 'appliedSupplyDiscount', prop: 'appliedSupplyDiscount', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v * 100)?.toFixed(1) + '%' },
  { label: '库存总量', info: 'totalInventory', prop: 'totalInventory', visible: { 2: true, 3: false, 1: false }, formatter: (v) => v },
  { label: '目标销售量', info: 'targetSalesVolume', prop: 'targetSalesVolume', visible: { 2: true, 3: false, 1: false }, formatter: (v) => v, },
  { label: 'A价', info: 'priceA', prop: 'priceA', visible: { 2: true, 3: false, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '二手价', info: 'secondHandPrice', prop: 'secondHandPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  {
    label: '申请供货价', info: 'appliedSupplyPrice', width: '80px', prop: 'parent_appliedSupplyPrice', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请供货折扣率', info: 'appliedSupplyDiscount', width: '80px', prop: 'parent_appliedSupplyDiscount', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '配赠类型', info: 'incentiveType', prop: 'parent_incentiveType', width: '100px', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => offline_gift_type.value.find(item => item.value == v)?.label
  },
  {
    label: '配赠比例', width: '100px', info: 'incentiveRatio', prop: 'parent_incentiveRatio', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '返利方式', info: 'rebateMethod', prop: 'parent_rebateMethod', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => offline_rebate_method.value.find(item => item.value == v)?.label
  },
  {
    label: '返货比例', info: 'rebateGoodsRatio', prop: 'parent_rebateGoodsRatio', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '年框货返比例', info: 'annualRebateRate', prop: 'parent_annualRebateRate', visible: { 2: false, 3: false, 1: true },
    formatter: (v) => Number(v * 100 || 0)?.toFixed(1) + '%'
  },
  {
    label: '返现金额', info: 'rebateCashAmount', prop: 'parent_rebateCashAmount', visible: { 2: false, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售政策', width: '150px', info: 'appliedTerminalPolicy', prop: 'parent_appliedTerminalPolicy', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => v
  },
  {
    label: '供货底价', info: 'supplyFloorPrice', prop: 'parent_supplyFloorPrice', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '供货底价折扣率', width: '80px', info: 'supplyFloorDiscountRate', prop: 'parent_supplyFloorDiscountRate', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '经销商毛保比例', width: '110px', info: 'distributorGrossMarginGuarantee', prop: 'parent_distributorGrossMarginGuarantee', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '渠道商毛保比例', width: '110px', info: 'channelPartnerGrossMarginGuarantee', prop: 'parent_channelPartnerGrossMarginGuarantee', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(1) + '%'
  },
  {
    label: '满足毛保要求的最低价格', width: '80px', info: 'minPriceForGmg', prop: 'parent_minPriceForGmg', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售价-日常', width: '80px', info: 'appliedDailyRetailPrice', prop: 'parent_appliedDailyRetailPrice', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售机制-日常', width: '170px', info: 'appliedDailyMechanism', prop: 'parent_appliedDailyMechanism', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v
  },
  {
    label: '申请终端销售价-大促', width: '80px', info: 'appliedPromoRetailPrice', prop: 'parent_appliedPromoRetailPrice', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请终端销售机制-大促', width: '170px', info: 'appliedPromoMechanism', prop: 'parent_appliedPromoMechanism', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => v
  },
  {
    label: '执行开始时间', width: '100px', info: 'effectiveStartTime', prop: 'parent_effectiveStartTime', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '执行结束时间', width: '100px', info: 'effectiveEndTime', prop: 'parent_effectiveEndTime', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '备注', isShow: true, width: '200px', info: 'remarks', prop: 'parent_remarks', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: 'A价评估结果', width: '100px', info: 'priceAEvaluation', prop: 'parent_priceAEvaluation', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  {
    label: '二手价合计', width: '100px', info: 'secondHandPriceSum', prop: 'parent_secondHandPriceSum', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2),

  },
  {
    label: '最低价与二手价差额', width: '100px', info: 'def2', prop: 'parent_def2', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v || 0)?.toFixed(2)
  },
  {
    label: '二手价评估结果', width: '100px', info: 'secondHandPriceEvaluation', prop: 'parent_secondHandPriceEvaluation', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  // {
  //   label: '机制审批结果', width: '100px', info: 'mechainsmStatus', prop: 'parent_mechainsmStatus', visible: { 2: true, 3: true, 1: true },
  //   formatter: (v) => mechainsmStatus.find(item => item.value == v)?.label
  // },
  {
    label: '毛利率', width: '90px', info: 'grossMargin', prop: 'parent_grossMargin', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2) + '%', fixed: 'right'
  },
  {
    label: '毛利率评估结果', width: '100px', info: 'grossMarginEvaluation', prop: 'parent_grossMarginEvaluation', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label, fixed: 'right'
  },
  {
    label: '毛利率审批意见', width: '100px', isShow: true, info: 'def1', prop: 'parent_def1', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v, fixed: 'right'
  },
];

// 根据当前渠道筛选可见列
const filteredColumns = computed(() => {
  return allColumns.filter(col => {
    const hasPermission = userStore.permissions.includes(`disable:PriceContractApplicationSon:${col.info}`) || userStore.permissions.includes(`disable:PriceContractApplicationGrandson:${col.info}`);
    if (mainForm.value.terminalSalesArea == 2) return col.visible[mainForm.value.channel] && !hasPermission
    return col.visible[mainForm.value.channel] && !hasPermission
  })
});

// 毛保比例标红逻辑
const getGrossMarginColor = (value) => {
  // 将比例转换为百分比数值进行比较
  const percentageValue = value * 100;
  return percentageValue > 20 ? '#f56c6c' : 'inherit';
}


getDetailInfo()
function getDetailInfo () {
  pageLoading.value = true
  queryParams.value.id = route.params.mechanismId
  listMain(queryParams.value).then(res => {
    console.log(res.rows[0]);
    mainForm.value = res.rows[0];
    expandedKeys.value = res.rows[0].priceContractApplicationSons.map(item => item.id)
    mechanismList.value = res.rows[0].priceContractApplicationSons.flatMap(parent => {
      return parent.priceContractApplicationGrandsons.map(grandson => {
        const merged = {};
        Object.keys(parent).forEach(key => {
          if (key !== 'priceContractApplicationGrandsons') {
            merged[`parent_${key}`] = parent[key];
          }
        });
        Object.assign(merged, grandson);
        return merged;
      });
    });
    mechanismList.value.forEach(item => {
      item.parent_grossMargin = Number(item.parent_grossMargin * 100).toFixed(1)
      if (item.parent_priceApprovalLogs.length > 0) {
        item.parent_judgmentResult = item.parent_priceApprovalLogs[item.parent_priceApprovalLogs.length - 1].judgmentResult
      } else {
        item.parent_judgmentResult = item.parent_judgmentResult ? item.parent_judgmentResult : '1'
      }
      if (item.parent_flag == '1' || item.parent_flag == '') {
        if (userStore.roles.includes('tob_offline_managerment')) {
          item.parent_grossMarginEvaluation = item.parent_grossMarginEvaluation ? item.parent_grossMarginEvaluation : '1'
        } else {
          item.parent_grossMarginEvaluation = item.parent_grossMarginEvaluation ? item.parent_grossMarginEvaluation : null
        }
      } else {
        item.parent_grossMarginEvaluation = item.parent_grossMarginEvaluation ? item.parent_grossMarginEvaluation : null
      }
    })
    console.log(mechanismList.value, 'main');
    computeSpanMethod()
  }).finally(() => {
    pageLoading.value = false
  })
}
const isRejected = computed(() => {
  return mechanismList.value.every(item => item.parent_judgmentResult == '2')
})
function handleChange (val) {
  mechanismList.value.forEach(item => {
    if (item.parent_id == val.parent_id) {
      item.parent_judgmentResult = val.parent_judgmentResult
    }
  })
}
function handleQuery () {
  queryParams.value.pageNum = 1;
  getDetailInfo()
}
/** 重置按钮操作 */
function resetQuery () {
  proxy.resetForm("queryRef");
  handleQuery();
}
function handleCommentChange (val) {
  mechanismList.value.forEach(item => {
    if (item.parent_id == val.parent_id) {
      item.parent_approvalComments = val.parent_approvalComments
    }
  })
  console.log(val.parent_approvalComments, mechanismList.value);
}
function handleEvaluationChange (val) {
  mechanismList.value.forEach(item => {
    if (item.parent_id == val.parent_id) {
      item.parent_grossMarginEvaluation = val.parent_grossMarginEvaluation
    }
  })
}
function handleFlagChange () {
  mechanismList.value.forEach(item => {
    if (item.parent_id == updateForm.value.parent_id) {
      item.parent_approvalComments = updateForm.value.parent_approvalComments
    }
  })
  updateOpenComment.value = false
  updateForm.value = {}
}
function handleDefChange () {
  mechanismList.value.forEach(item => {
    if (item.parent_id == updateForm.value.parent_id) {
      item.parent_def1 = updateForm.value.parent_def1
    }
  })
  updateOpen.value = false
  updateForm.value = {}
}

function handleOpen (row) {
  updateForm.value = { ...row }
  updateOpen.value = true
}
function handleOpenComments (row) {
  updateForm.value = { ...row }
  updateOpenComment.value = true
}
function handleClose () {
  updateOpen.value = false
  updateForm.value = {}
}
function handleCloseComment () {
  updateOpenComment.value = false
  updateForm.value = {}
}
function handleGrossMarginChange (val) {
  mechanismList.value.forEach(item => {
    if (item.parent_id == val.parent_id) {
      item.parent_grossMargin = val.parent_grossMargin
    }
  })
}

function handleSubmitForm (type) {
  const isTrue = mechanismList.value.every(item => item.parent_judgmentResult == 1 || item.parent_judgmentResult == 2)
  if (!isTrue) {
    proxy.$modal.msgError('请选择审批结果');
    return
  }
  const approvalId = mainForm.value.def1
  const approvalNo = mainForm.value.approveNo
  const taskId = mainForm.value.def3
  const resultdetailIdList = mechanismList.value.map(item => {
    return {
      approvalComments: item.parent_approvalComments,
      judgmentResult: item.parent_judgmentResult,
      detailId: item.parent_id,
      grossMargin: Number(item.parent_grossMargin / 100),
      grossMarginEvaluation: item.parent_grossMarginEvaluation,
      def1: item.parent_def1,
    }
  })
  const uniqueMap = new Map();
  resultdetailIdList.forEach(item => {
    uniqueMap.set(item.detailId, item);
  });
  const detailIdList = Array.from(uniqueMap.values());
  console.log(detailIdList, '提交~~~');
  if (type == 'resolve') {
    detailApprovalTask({
      approvalId,
      approvalNo,
      taskId,
      detailIdList
    }).then(res => {
      const obj = { path: "/priceOffline/mechanismList" };
      proxy.$tab.closeOpenPage(obj);
      console.log(res);
    })
  } else {
    rejectApprovalTask({
      approvalId,
      approvalNo,
      taskId,
      detailIdList
    }).then(res => {
      const obj = { path: "/priceOffline/mechanismList" };
      proxy.$tab.closeOpenPage(obj);
      console.log(res);
    })
  }
}

const isShowSubmitButton = computed(() => {
  return mainForm.value ? (mainForm.value.def2 == 1) : false
})
const handleResize = () => {
  windowWidth.value = window.innerWidth
};
onMounted(async () => {
  window.addEventListener('resize', handleResize);
  handleResize();
});
onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
});
async function handlePreview (row) {
  console.log(row);
  if (row.fileType.includes('sheet')) {
    officePreview.value.fileType = 'excel';
  } else if (row.fileType.includes('document')) {
    officePreview.value.fileType = 'word';
  } else if (row.fileType.includes('pdf')) {
    officePreview.value.fileType = 'pdf';
  } else if (row.fileType.includes('image')) {
    officePreview.value.imageOpen = true
    officePreview.value.currprevImg = [await proxy.createBlobUrl(row.filePath)]
    return
  } else {
    proxy.$modal.msgError('暂不支持此文件格式预览');
    return
  }
  officePreview.value.open = true;
  officePreview.value.docxFile = await proxy.createBlobUrl(row.filePath)
}
async function handleDownload (row) {
  downloadTemp(row.def1, row.filePath)
}

// 计算行合并的方法
const computeSpanMethod = () => {
  const spanArrTemp = []
  const groups = {}
  mechanismList.value.forEach((item, index) => {
    const parentId = item.parent_id
    if (!groups[parentId]) {
      groups[parentId] = []
    }
    groups[parentId].push(index)
  })
  mechanismList.value.forEach(() => {
    spanArrTemp.push(0)
  })
  Object.values(groups).forEach(group => {
    if (group.length > 1) {
      spanArrTemp[group[0]] = group.length
      for (let i = 1; i < group.length; i++) {
        spanArrTemp[group[i]] = 0
      }
    } else {
      spanArrTemp[group[0]] = 1
    }
  })
  spanArr.value = spanArrTemp
}

// 表格合并方法
const objectSpanMethod = ({ row, column, rowIndex, columnIndex }) => {
  if (!column.property?.includes('parent_')) {
    return {
      rowspan: 1,
      colspan: 1
    }
  }
  if (spanArr.value[rowIndex] > 0) {
    return {
      rowspan: spanArr.value[rowIndex],
      colspan: 1
    }
  } else if (spanArr.value[rowIndex] === 0) {
    return {
      rowspan: 0,
      colspan: 0
    }
  }
  return {
    rowspan: 1,
    colspan: 1
  }
}


function handleBatch (type) {
  tableRef.value.toggleRowSelection([...mechanismList.value], true)
  // mechanismList.value = mechanismList.value.filter(item => item.parent_flag != '0')
  mechanismList.value.forEach(item => {
    if (item.parent_flag != '0') item.parent_judgmentResult = type
  })
  console.log(mechanismList.value);
}
function handleGrossMarginBatch (type) {
  tableRef.value.toggleRowSelection([...mechanismList.value], true)
  mechanismList.value.forEach(item => {
    item.parent_grossMarginEvaluation = type
  })
}
async function downloadTemp (fileName, filePath) {
  let eleLink = document.createElement('a')
  eleLink.download = fileName
  eleLink.style.display = 'none'
  eleLink.href = await proxy.createBlobUrl(filePath)
  document.body.appendChild(eleLink)
  eleLink.click()
  document.body.removeChild(eleLink)
}
</script>
<style scoped lang="scss">
.preview {
  position: relative;
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  background: var(--el-color-primary-light-9);
  border-radius: 5px;
  cursor: pointer;

  &:hover {
    .preview-button {
      opacity: 1;
    }
  }
}

.preview-file {
  padding: 0px 10px;
  display: flex;
  align-items: center;
  font-size: 14px;
  color: var(--el-color-primary);
}

.preview-button {
  opacity: 0;
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;

  &-item {
    height: 100%;
    flex: 1;
    text-align: center;
    color: #fff;
    background: #64646494;

    &:hover {
      background: #00000094;
    }
  }
}

.text-red {
  position: relative;
  display: block;
  width: 100%;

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

::v-deep .el-form-item {
  margin-bottom: 0px !important;
}
</style>