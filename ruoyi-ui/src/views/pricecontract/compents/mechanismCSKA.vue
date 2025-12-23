<template>
  <div>
    <!-- 新增或修改CSKA对话框 -->
    <el-dialog :title="title" v-model="open" width="80%" append-to-body draggable destroy-on-close
      :close-on-click-modal="false">
      <el-form ref="sonRef" :model="form" :rules="rules" label-width="170px"
        style="max-height: 40vh; overflow-y: auto;overflow-x: hidden;">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="客户名称" prop="customerName">
              <el-tooltip class="box-item" effect="customized" content="如果是新客户，请联系【白羽】添加相关信息" placement="top">
                <el-select v-model.trim="form.customerName" filterable remote reserve-keyword placeholder="请填写客户全称"
                  :remote-method="remoteMethod" :loading="loading" style="width: 100%" @change="handleChange" clearable
                  allow-create default-first-option>
                  <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.label" />
                </el-select>
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="终端销售渠道" prop="terminalSalesChannel">
              <el-tooltip class="box-item" effect="customized" content="请如实填写产品的最终销售渠道" placement="top">
                <el-input v-model.trim="form.terminalSalesChannel" placeholder="请输入终端销售渠道" />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="配赠类型" prop="incentiveType">
              <el-select v-model.trim="form.incentiveType" placeholder="请如实选择配赠类型" style="width: 100%" clearable>
                <el-option v-for="item in offline_gift_type" :key="item.value" :label="item.label"
                  :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12" v-if="form.incentiveType != '4'">
            <el-form-item label="配赠比例" prop="incentiveRatio">
              <div style="width: 100%;display: flex;align-items: center;">
                <div v-if="isShowcalculate" style="flex: 1;width: 100%;display: flex;align-items: center;">
                  <el-input type="number" v-model.trim="incentive1" @keyup.enter="calculateIncentiveRatio" :min="0" />
                  <span style="margin: 0 1px;font-weight: 600;">:</span>
                  <el-input type="number" v-model.trim="incentive2" @keyup.enter="calculateIncentiveRatio" :min="0" />
                  <span style="margin: 0 1px;">=</span>
                </div>
                <el-input v-model.trim="form.incentiveRatio" type="number" :min="0" :max="100" style="flex: 1;">
                  <template #suffix>
                    %
                  </template>
                </el-input>
                <el-button type="primary" link @click="isShowcalculate = !isShowcalculate">
                  {{ isShowcalculate ? '返回' : '计算' }}
                </el-button>
              </div>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="返利方式" prop="rebateMethod">
              <el-select v-model.trim="form.rebateMethod" placeholder="请选择返利方式" style="width: 100%" clearable
                v-if="isShowRebateGoodsRatio">
                <el-option v-for="item in offline_rebate_method_list" :key="item.value" :label="item.label"
                  :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12" v-if="form.rebateMethod == '1'">
            <el-form-item label="返货比例" prop="rebateGoodsRatio">
              <el-input v-model.trim="form.rebateGoodsRatio" placeholder="请输入返货比例" type="number" :min="0" :max="100">
                <template #suffix>
                  %
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12" v-if="form.rebateMethod == '2'">
            <el-form-item label="返现金额" prop="rebateCashAmount">
              <el-input v-model.trim="form.rebateCashAmount" placeholder="请输入返现金额" type="number" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="经销商毛保比例" prop="distributorGrossMarginGuarantee">
              <el-input v-model.trim="form.distributorGrossMarginGuarantee" placeholder="请输入经销商毛保比例" type="number"
                :min="0" :max="100" disabled>
                <template #suffix>
                  %
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="渠道商毛保比例" prop="channelPartnerGrossMarginGuarantee">
              <el-input v-model.trim="form.channelPartnerGrossMarginGuarantee" placeholder="请输入渠道商毛保比例" type="number"
                :min="0" :max="100" disabled>
                <template #suffix>
                  %
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="执行开始时间" prop="effectiveStartTime">
              <el-date-picker clearable v-model.trim="form.effectiveStartTime" type="date" value-format="YYYY-MM-DD"
                placeholder="请选择执行开始时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="执行结束时间" prop="effectiveEndTime">
              <el-date-picker clearable v-model.trim="form.effectiveEndTime" type="date" value-format="YYYY-MM-DD"
                placeholder="请选择执行结束时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="申请终端销售政策" prop="appliedTerminalPolicy">
              <el-input v-model.trim="form.appliedTerminalPolicy" type="textarea" placeholder="如同时申请终端销售政策，请填写此项" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
            <el-form-item label="备注" prop="remarks">
              <el-input v-model.trim="form.remarks" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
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
<script setup>
import { listMapping } from "@/api/pricegrossprotect/pricegrossprotect.js";
import { getNameList, getCustomerList } from '@/api/mechanism'
import { watch, onMounted, nextTick } from 'vue';


const { proxy } = getCurrentInstance();
const { offline_gift_type, offline_rebate_method } = proxy.useDict('offline_gift_type', 'offline_rebate_method')
const emits = defineEmits(["submitForm"])
const title = defineModel("title", "新增CSKA")
const open = defineModel("open", false)
const isShowRebateGoodsRatio = ref(false)
const isShowcalculate = ref(false)
const mainForm = ref({})
const validateRoi = (rule, value, callback) => {
  const regex = /^(?:\d+(?:\.\d{1,2})?)?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留2位'));
  } else {
    callback()
  }
}
const incentive1 = ref(null)
const incentive2 = ref(null)
const data = reactive({
  rules: {
    customerName: [{ required: true, message: '请输入客户名称', trigger: 'change' }],
    terminalSalesChannel: [{ required: true, message: '请输入终端销售渠道', trigger: 'blur' }],
    appliedSupplyPrice: [{ required: true, message: '请输入申请单位供货价', trigger: 'blur' }],
    appliedSupplyDiscount: [{ required: true, message: '请输入申请供货折扣', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    incentiveType: [{ required: true, message: '请输入配赠类型', trigger: 'blur' }],
    incentiveRatio: [{
      validator: (rule, value, callback) => {
        if (form.value.incentiveType == 1 || form.value.incentiveType == 3) {
          if (value <= 0) {
            callback(new Error('请输入配赠比例'))
          } else {
            callback()
          }
        } else {
          callback()
        }
      }, trigger: 'blur'
    },],
    rebateMethod: [{ required: true, message: '请输入返利方式', trigger: 'change' }],
    rebateGoodsRatio: [{ required: true, message: '请输入返货比例', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    rebateCashAmount: [{ required: true, message: '请输入返现金额', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    supplyFloorPrice: [{ required: true, message: '请输入供货底价', trigger: 'blur' }],
    supplyFloorDiscountRate: [{ required: true, message: '请输入供货底价折扣率', trigger: 'blur' }],
    distributorGrossMarginGuarantee: [{ required: true, message: '请输入经销商毛保比例', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    channelPartnerGrossMarginGuarantee: [{ required: true, message: '请输入渠道商毛保比例', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    minPriceForGmg: [{ required: true, message: '请输入最小价格保障', trigger: 'blur' }],
    appliedDailyRetailPrice: [{ required: true, message: '请输入申请终端销售价-日常', trigger: 'blur' }],
    appliedDailyMechanism: [{ required: true, message: '请输入申请终端销售机制-日常', trigger: 'blur' }],
    appliedPromoRetailPrice: [{ required: true, message: '请输入申请终端销售价-大促', trigger: 'blur' }],
    appliedPromoMechanism: [{ required: true, message: '请输入申请终端销售机制-大促', trigger: 'blur' }],
    effectiveStartTime: [{ required: true, message: '请输入执行开始时间', trigger: 'change' }],
    effectiveEndTime: [{ required: true, message: '请输入执行结束时间', trigger: 'change' }],
  },
  form: {
    contractApplicationMainId: null,
    businessScenario: null,
    customerCode: null,
    customerName: null,
    terminalSalesChannel: null,
    originalSupplyPrice: null,
    originalSupplyDiscount: null,
    appliedSupplyPrice: null,
    appliedSupplyDiscount: null,
    incentiveType: null,
    incentiveRatio: null,
    rebateMethod: null,
    rebateGoodsRatio: null,
    rebateCashAmount: null,
    appliedTerminalPolicy: null,
    supplyFloorPrice: null,
    supplyFloorDiscountRate: null,
    distributorGrossMarginGuarantee: null,
    channelPartnerGrossMarginGuarantee: null,
    minPriceForGmg: null,
    appliedDailyRetailPrice: null,
    appliedDailyMechanism: null,
    appliedPromoRetailPrice: null,
    appliedPromoMechanism: null,
    effectiveStartTime: null,
    effectiveEndTime: null,
    remarks: null,
    priceAEvaluation: null,
    secondHandPriceEvaluation: null,
    grossMargin: null,
    grossMarginEvaluation: null,
  }
});
const { rules, form } = toRefs(data);
function resetForm () {
  form.value = {
    contractApplicationMainId: null,
    businessScenario: null,
    customerCode: null,
    customerName: null,
    terminalSalesChannel: null,
    originalSupplyPrice: null,
    originalSupplyDiscount: null,
    appliedSupplyPrice: null,
    appliedSupplyDiscount: null,
    incentiveType: null,
    incentiveRatio: null,
    rebateMethod: null,
    rebateGoodsRatio: null,
    rebateCashAmount: null,
    appliedTerminalPolicy: null,
    supplyFloorPrice: null,
    supplyFloorDiscountRate: null,
    distributorGrossMarginGuarantee: null,
    channelPartnerGrossMarginGuarantee: null,
    minPriceForGmg: null,
    appliedDailyRetailPrice: null,
    appliedDailyMechanism: null,
    appliedPromoRetailPrice: null,
    appliedPromoMechanism: null,
    effectiveStartTime: null,
    effectiveEndTime: null,
    remarks: null,
    priceAEvaluation: null,
    secondHandPriceEvaluation: null,
    grossMargin: null,
    grossMarginEvaluation: null,
    priceContractApplicationGrandsons: [],
    secondHandPriceSum: null,
  }
  incentive1.value = null
  incentive2.value = null
  proxy.resetForm("sonRef");
}
function submitForm () {
  proxy.$refs.sonRef.validate((valid) => {
    if (valid) {
      form.value.uniqueId = Date.now()
      if (form.value.incentiveType != '4') form.value.incentiveRatio = Number(form.value.incentiveRatio / 100)
      else form.value.incentiveRatio = 0
      if (form.value.rebateMethod == '1') form.value.rebateGoodsRatio = Number(form.value.rebateGoodsRatio / 100)
      else form.value.rebateGoodsRatio = 0
      form.value.distributorGrossMarginGuarantee = Number(form.value.distributorGrossMarginGuarantee / 100)
      form.value.channelPartnerGrossMarginGuarantee = Number(form.value.channelPartnerGrossMarginGuarantee / 100)
      emits("submitForm", form.value)
    }
  });
}
function cancel () {
  open.value = false
}
const loading = ref(false)
const options = ref([])
const remoteMethod = (query) => {
  if (query.trim().length >= 5) {
    loading.value = true
    setTimeout(async () => {
      loading.value = false
      const res = await getCustomerList({ customerName: query })
      options.value = res.data.map(item => ({
        label: item.NAME,
        value: item.CODE
      }))
    }, 200)
  }
}
async function handleChange () {
  if (form.value.customerName) {
    form.value.customerCode = options.value.find(item => item.label == form.value.customerName)?.value
    const res = await listMapping({ pageNum: 1, pageSize: 10, customerName: form.value.customerName })
    if (res.rows.length > 0) {
      console.log(res.rows);
      form.value.distributorGrossMarginGuarantee = (res.rows[0].dealerGrossPercent * 100).toFixed(1)
      form.value.channelPartnerGrossMarginGuarantee = (res.rows[0].channelGrossPercent * 100).toFixed(1)
    } else {
      form.value.distributorGrossMarginGuarantee = 0
      form.value.channelPartnerGrossMarginGuarantee = 0
    }
  }
}
function emiteditDate (val) {
  form.value = Object.assign({}, form.value, val)
  form.value.incentiveRatio = Number(form.value.incentiveRatio * 100).toFixed(1)
  form.value.rebateGoodsRatio = Number(form.value.rebateGoodsRatio * 100).toFixed(1)
  form.value.distributorGrossMarginGuarantee = Number(form.value.distributorGrossMarginGuarantee * 100).toFixed(1)
  form.value.channelPartnerGrossMarginGuarantee = Number(form.value.channelPartnerGrossMarginGuarantee * 100).toFixed(1)
}
function emitMainDate (val) {
  mainForm.value = Object.assign({}, mainForm.value, val)
  console.log(mainForm.value, 'mainForm.value', val);

}
const offline_rebate_method_list = ref([])
// onMounted(() => {
//   setTimeout(() => {

//   }, 200)
// })
watch(() => mainForm.value.channel, (val) => {
  console.log(val);

  if (val == 3) {
    offline_rebate_method_list.value = offline_rebate_method.value.filter(item => item.value != '2' && item.value != '4').map(res => ({
      ...res,
    }))
    console.log(offline_rebate_method_list);
    isShowRebateGoodsRatio.value = offline_rebate_method_list.value.length > 0
  }
}, { deep: true, immediate: true })
function calculateIncentiveRatio () {
  console.log(form.value.incentiveRatio);
  if (incentive1.value && incentive2.value) {
    form.value.incentiveRatio = ((Number(incentive1.value) / Number(incentive2.value)) * 100).toFixed(1)
  }
}
defineExpose({
  resetForm,
  emiteditDate,
  emitMainDate
})
</script>
<style></style>
