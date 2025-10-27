<template>
  <div class="app-container" v-loading="pageLoading">
    <el-form ref="mainRef" :model="mainForm" label-width="120px">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="24" :md="4" :lg="4" :xl="4">
          <el-form-item label="申请人">
            {{ userStore.userInfo.nickName }}
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="4" :lg="4" :xl="4">
          <el-form-item label="申请部门">
            {{ userStore.userInfo.dept.deptName }}
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="4" :lg="4" :xl="4">
          <el-form-item label="渠道">
            {{price_contract_channel.find(item => item.value == mainForm.channel)?.label}}
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="4" :lg="4" :xl="4">
          <el-form-item label="终端销售区域">
            {{price_contract_terminal_sales_area.find(item => item.value == mainForm.terminalSalesArea)?.label}}
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="4" :lg="4" :xl="4">
          <el-form-item label="审批编号">
            {{ mainForm.approveNo }}
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="4" :lg="4" :xl="4">
          <el-form-item label="最终评判结果">
            <el-tag :type="finalJudgmentResult.find(item => item.value == mainForm.finalJudgmentResult)?.color"
              v-if="finalJudgmentResult.find(item => item.value == mainForm.finalJudgmentResult)?.label.length > 0">
              {{finalJudgmentResult.find(item => item.value == mainForm.finalJudgmentResult).label}}</el-tag>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="6" :lg="6" :xl="6">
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
      <el-col :span="1.5">
        <el-button type="primary" plain icon="CircleCheck" @click="handleSubmitForm('resolve')">提交审批</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="CircleClose" @click="handleSubmitForm('reject')">驳回审批</el-button>
      </el-col>
    </el-row>
    <el-table :data="mechanismList" row-key="id" ref="tableRef" :expand-row-keys="expandedKeys" height="60vh"
      style="margin-top: 10px;">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="expand" fixed="left">
        <template #default="props">
          <el-table :data="props.row.priceContractApplicationGrandsons" :border="true" row-key="uniqueId"
            ref="tableProRef" style="width: 100vw;position: sticky;left: 10px;">
            <el-table-column v-for="value in filterColumns" :label="value.label" :prop="value.prop" :width="value.width"
              :fixed="value.fixed" show-overflow-tooltip align="center">
              <template #default="scope">
                {{ value.formatter(scope.row[value.prop]) }}
              </template>
            </el-table-column>
          </el-table>
        </template>
      </el-table-column>
      <el-table-column v-for="value in filteredColumns" :label="value.label" :prop="value.prop" :width="value.width"
        show-overflow-tooltip align="center" :fixed="value.fixed">
        <template #default="scope">
          {{ value.formatter(scope.row[value.prop]) }}
        </template>
      </el-table-column>
      <el-table-column label="是否同意" align="center" width="150" fixed="right"
        v-if="mainForm.def1 != '' && mainForm.def3 != ''">
        <template #default="scope">
          <el-switch v-model="scope.row.judgmentResult" active-value="1" inactive-value="2" />
          <span style="margin-left: 5px;"> {{ scope.row.judgmentResult == 1 ? '同意' : '拒绝' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="意见" align="center" width="150" fixed="right"
        v-if="mainForm.def1 != '' && mainForm.def3 != ''">
        <template #default="scope">
          <el-input v-model="scope.row.approvalComments" type="textarea" placeholder="请输入意见" />
        </template>
      </el-table-column>
      <el-table-column label="意见汇总" align="left" width="150" fixed="right">
        <template #default="scope">
          <div style="max-height: 10vh;overflow-y: auto;">
            <el-tooltip placement="top">
              <template #content>
                <p v-for="(item, index) in scope.row.commentList" :key="index">
                <div>{{ item.split(' ')[0] }}</div>
                <div>{{ item.split(' ')[1] }} {{ item.split(' ')[2] }} {{ item.split(' ')[3] }}</div>
                </p>
              </template>
              <div>
                <p v-for="(item, index) in scope.row.commentList" :key="index" style="font-size: 12px;">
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
  </div>
</template>

<script setup name="Mechanism">
import { listMain, getMain, delMain, addMain, updateMain } from "@/api/pricecontract/main";
import { detailApprovalTask, rejectApprovalTask } from '@/api/mechanism'
import FileIcon from '@/assets/icons/file.png';
import vueOffice from "../../cost/componts/vueOffice.vue";
import useUserStore from '@/store/modules/user'
import { ref, watch } from "vue";
import { useRouter, useRoute } from 'vue-router';
const route = useRoute();

const userStore = useUserStore();
const { proxy } = getCurrentInstance();
const { price_contract_product_nature, price_contract_business_scenario, offline_result, price_contract_channel, price_contract_terminal_sales_area, offline_gift_type, offline_rebate_method } = proxy.useDict('price_contract_product_nature', 'price_contract_business_scenario', 'offline_result', 'price_contract_channel', 'price_contract_terminal_sales_area', 'offline_gift_type', 'offline_rebate_method');
const mechanismList = ref([]);
const expandedKeys = ref([]);
const pageLoading = ref(true);
const officePreview = ref({
  open: false,
  docxFile: null,
  fileType: null,
  imageOpen: false,
  currprevImg: []
})

const finalJudgmentResult = [
  { value: '0', label: '审批中', color: 'primary' },
  { value: '1', label: '已通过', color: 'success' },
  { value: '2', label: '已拒绝', color: 'danger' },
  { value: '3', label: '已取消', color: 'warning' },
  { value: '4', label: '已删除', color: 'danger' },
]
const mainForm = ref({})

const allColumns = [
  {
    label: '业务场景', width: '170px', prop: 'businessScenario', visible: { 2: true, 3: false, 1: false },
    formatter: (v) => price_contract_business_scenario.value.find(item => item.value == v)?.label
  },
  {
    label: '客户名称', width: '170px', prop: 'customerName', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '终端销售渠道', width: '100px', prop: 'terminalSalesChannel', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: '申请供货价', width: '80px', prop: 'appliedSupplyPrice', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '申请供货折扣率', width: '80px', prop: 'appliedSupplyDiscount', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(2) + '%'
  },
  {
    label: '配赠类型', prop: 'incentiveType', width: '100px', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => offline_gift_type.value.find(item => item.value == v)?.label
  },
  {
    label: '配赠比例', prop: 'incentiveRatio', visible: { 2: false, 3: true, 1: false },
    formatter: (v) => Number(v * 100)?.toFixed(2) + '%'
  },
  {
    label: '返利方式', prop: 'rebateMethod', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => offline_rebate_method.value.find(item => item.value == v)?.label
  },
  {
    label: '返货比例', prop: 'rebateGoodsRatio', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(2) + '%'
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
    formatter: (v) => Number(v * 100)?.toFixed(2) + '%'
  },
  {
    label: '经销商毛保比例', width: '80px', prop: 'distributorGrossMarginGuarantee', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(2) + '%'
  },
  {
    label: '渠道商毛保比例', width: '80px', prop: 'channelPartnerGrossMarginGuarantee', visible: { 2: false, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(2) + '%'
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
    label: '备注', prop: 'remarks', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => v
  },
  {
    label: 'A价评估结果', width: '100px', prop: 'priceAEvaluation', visible: { 2: true, 3: false, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  {
    label: '二手价合计', width: '100px', prop: 'secondHandPriceSum', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v)?.toFixed(2)
  },
  {
    label: '二手价评估结果', width: '100px', prop: 'secondHandPriceEvaluation', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  {
    label: '毛利率', prop: 'grossMargin', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => Number(v * 100)?.toFixed(2) + '%'
  },
  {
    label: '毛利率评估结果', width: '100px', prop: 'grossMarginEvaluation', visible: { 2: true, 3: true, 1: true },
    formatter: (v) => offline_result.value.find(item => item.value == v)?.label
  },
  // {
  //   label: '意见汇总', width: '100px', prop: 'summary', visible: { 2: true, 3: true, 1: true },
  //   formatter: (v) => v
  // }
];
// 根据当前渠道筛选可见列
const filteredColumns = computed(() => {
  return allColumns.filter(col => col.visible[mainForm.value.channel]);
});
const tableColumns = [
  { label: '产品编码', width: '130px', prop: 'productCode', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '产品名称', width: '200px', prop: 'productName', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '产品规格', width: '110px', prop: 'productSpec', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  {
    label: '产品性质', prop: 'productNature', visible: { 2: true, 3: true, 1: true }, formatter: (v) => price_contract_product_nature.value.find(item => item.value == v)?.label
  },
  { label: '零售价', prop: 'retailPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '数量', prop: 'quantity', visible: { 2: true, 3: true, 1: true }, formatter: (v) => v },
  { label: '原供货价', prop: 'originalSupplyPrice', visible: { 2: true, 3: false, 1: false }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '原供货折扣', prop: 'originalSupplyDiscount', visible: { 2: true, 3: false, 1: false }, formatter: (v) => Number(v * 100)?.toFixed(2) + '%' },
  { label: '申请单位供货价', prop: 'appliedSupplyPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '申请单位供货折扣率', prop: 'appliedSupplyDiscount', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v * 100)?.toFixed(2) + '%' },
  { label: '库存总量', prop: 'totalInventory', visible: { 2: true, 3: false, 1: false }, formatter: (v) => v },
  { label: '目标销售量', prop: 'targetSalesVolume', visible: { 2: true, 3: false, 1: false }, formatter: (v) => v, },
  { label: 'A价', prop: 'priceA', visible: { 2: true, 3: false, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
  { label: '二手价', prop: 'secondHandPrice', visible: { 2: true, 3: true, 1: true }, formatter: (v) => Number(v)?.toFixed(2) },
]
const filterColumns = computed(() => {
  return tableColumns.filter(col => col.visible[mainForm.value.channel]);
});
watch(() => route, (newVal, oldVal) => {
  if (newVal) {
    getDetailInfo()
  }
}, { deep: true, immediate: true });

function getDetailInfo () {
  pageLoading.value = true
  listMain({ id: route.params.mechanismId }).then(res => {
    console.log(res.rows[0]);
    mainForm.value = res.rows[0];
    res.rows[0].priceContractApplicationSons.forEach(item => item.judgmentResult = '1')
    expandedKeys.value = res.rows[0].priceContractApplicationSons.map(item => item.id)
    mechanismList.value = res.rows[0].priceContractApplicationSons.map(item => ({
      ...item
    }))
    pageLoading.value = false
  })
}



function handleSubmitForm (type) {
  const isTrue = mechanismList.value.every(item => item.judgmentResult == 1 || item.judgmentResult == 2)
  if (!isTrue) {
    proxy.$modal.msgError('请选择审批结果');
    return
  }
  const approvalId = mainForm.value.def1
  const approvalNo = mainForm.value.approveNo
  const taskId = mainForm.value.def3
  const detailIdList = mechanismList.value.map(item => {
    return {
      approvalComments: item.approvalComments,
      judgmentResult: item.judgmentResult,
      detailId: item.id
    }
  })
  console.log(detailIdList);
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
  return mainForm.value ? (mainForm.value.def1 != '' && mainForm.value.def3 != '') : false
})


async function handlePreview (row) {
  if (row.fileType.includes('sheet')) {
    officePreview.value.fileType = 'excel';
  } else if (row.fileType.includes('document')) {
    officePreview.value.fileType = 'word';
  } else if (row.fileType.includes('pdf')) {
    officePreview.value.fileType = 'pdf';
  } else {
    proxy.$modal.msgError('暂不支持此文件格式预览');
    return
  }
  officePreview.value.open = true;
  officePreview.value.docxFile = await proxy.createBlobUrl(row.filePath)
}
async function handleDownload (row) {
  const filePath = await proxy.createBlobUrl(row.filePath)
  window.open(filePath)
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

::v-deep .el-form-item {
  margin-bottom: 0px !important;
}
</style>