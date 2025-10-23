<template>
  <div>
    <!-- 新增或修改JD对话框 -->
    <el-dialog :title="title" v-model="open" width="80%" append-to-body draggable destroy-on-close>
      <el-form ref="sonRef" :model="form" :rules="rules" label-width="170px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="业务场景" prop="businessScenario">
              <el-select v-model="form.businessScenario" placeholder="请选择业务场景" style="width: 100%" clearable>
                <el-option v-for="item in price_contract_business_scenario" :key="item.value" :label="item.label"
                  :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户名称" prop="customerName">
              <el-select v-model="form.customerName" filterable remote placeholder="请输入客户名称"
                :remote-method="remoteMethod" :loading="loading" style="width: 100%" @change="handleChange" clearable
                allow-create default-first-option>
                <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.label" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">

            <el-form-item label="终端销售渠道" prop="terminalSalesChannel">
              <el-tooltip class="box-item" effect="customized" content="京东自营店铺挂链销售/京东大药房" placement="top">
                <el-input v-model="form.terminalSalesChannel" placeholder="请输入终端销售渠道" />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原供货价" prop="originalSupplyPrice">
              <el-input v-model="form.originalSupplyPrice" placeholder="请输入原供货价" type="number" :min="0" />
            </el-form-item>

          </el-col>
          <!-- <el-col :span="12">
            <el-form-item label="原供货折扣" prop="originalSupplyDiscount">
              <el-input v-model="form.originalSupplyDiscount" placeholder="请输入原供货折扣" type="number" />
            </el-form-item>
          </el-col> -->
          <el-col :span="12">
            <el-form-item label="申请单位供货价" prop="appliedSupplyPrice">
              <el-input v-model="form.appliedSupplyPrice" placeholder="请输入申请单位供货价" type="number" :min="0" />
            </el-form-item>
          </el-col>
          <!-- <el-col :span="12">

            <el-form-item label="申请供货折扣" prop="appliedSupplyDiscount">
              <el-input v-model="form.appliedSupplyDiscount" placeholder="请输入申请供货折扣" type="number" />
            </el-form-item>

          </el-col> -->
          <!-- <el-col :span="12">
            <el-form-item label="供货底价" prop="supplyFloorPrice">
              <el-input v-model="form.supplyFloorPrice" placeholder="请输入供货底价" type="number" />
            </el-form-item>
          </el-col> -->
          <!-- <el-col :span="12">
            <el-form-item label="供货底价折扣率" prop="supplyFloorDiscountRate">
              <el-input v-model="form.supplyFloorDiscountRate" placeholder="请输入供货底价折扣率" type="number" />
            </el-form-item>
          </el-col> -->
          <el-col :span="12">
            <el-form-item label="经销商毛保比例" prop="distributorGrossMarginGuarantee">
              <el-input v-model="form.distributorGrossMarginGuarantee" placeholder="请输入经销商毛保比例" type="number" :min="0"
                :max="100">
                <template #suffix>
                  %
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申请终端销售价-日常" prop="appliedDailyRetailPrice">
              <el-input v-model="form.appliedDailyRetailPrice" placeholder="请输入申请终端销售价-日常" type="number" :min="0" />
            </el-form-item>

          </el-col>
          <el-col :span="12">
            <el-form-item label="申请终端销售机制-日常" prop="appliedDailyMechanism">
              <el-input v-model="form.appliedDailyMechanism" placeholder="请输入申请终端销售机制-日常" />
            </el-form-item>

          </el-col>
          <el-col :span="12">
            <el-form-item label="申请终端销售价-大促" prop="appliedPromoRetailPrice">
              <el-input v-model="form.appliedPromoRetailPrice" placeholder="请输入申请终端销售价-大促" type="number" :min="0" />
            </el-form-item>

          </el-col>
          <el-col :span="12">
            <el-form-item label="申请终端销售机制-大促" prop="appliedPromoMechanism">
              <el-input v-model="form.appliedPromoMechanism" placeholder="请输入申请终端销售机制-大促" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="执行开始时间" prop="effectiveStartTime">
              <el-date-picker clearable v-model="form.effectiveStartTime" type="date" value-format="YYYY-MM-DD"
                placeholder="请选择执行开始时间" style="width: 100%;" />
            </el-form-item>

          </el-col>
          <el-col :span="12">
            <el-form-item label="执行结束时间" prop="effectiveEndTime">
              <el-date-picker clearable v-model="form.effectiveEndTime" type="date" value-format="YYYY-MM-DD"
                placeholder="请选择执行结束时间" style="width: 100%;" />

            </el-form-item>

          </el-col>
          <el-col :span="12">
            <el-form-item label="备注" prop="remarks">
              <el-input v-model="form.remarks" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
          <!-- <el-col :span="12">
            <el-form-item label="A价评估结果" prop="priceAEvaluation">
              <el-input v-model="form.priceAEvaluation" placeholder="请输入A价评估结果" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="二手价评估结果" prop="secondHandPriceEvaluation">
              <el-input v-model="form.secondHandPriceEvaluation" placeholder="请输入二手价评估结果" />
            </el-form-item>
          </el-col>
          <el-col :span="12">

            <el-form-item label="毛利率" prop="grossMargin">
              <el-input v-model="form.grossMargin" placeholder="请输入毛利率" />
            </el-form-item>
          </el-col>
          <el-col :span="12">

            <el-form-item label="毛利率评估结果" prop="grossMarginEvaluation">
              <el-input v-model="form.grossMarginEvaluation" placeholder="请输入毛利率评估结果" />
            </el-form-item> 
          </el-col>-->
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
import { getNameList, getCustomerList } from '@/api/mechanism'
import { watch } from 'vue';
const { proxy } = getCurrentInstance();
const { price_contract_business_scenario } = proxy.useDict('price_contract_business_scenario')
const title = defineModel("title", "新增京东")
const open = defineModel("open", false)
const editForm = defineModel("editForm", {})
const validateRoi = (rule, value, callback) => {
  const regex = /^(?:\d+(?:\.\d{1,2})?)?$/; // 正则表达式，匹配整数或两位小数
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留2位'));
  } else {
    callback()
  }
}
const data = reactive({
  rules: {
    businessScenario: [{ required: true, message: '请输入业务场景', trigger: 'blur' }],
    customerName: [{ required: true, message: '请输入客户名称', trigger: 'change' }],
    originalSupplyPrice: [{ required: true, message: '请输入原供货价', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    originalSupplyDiscount: [{ required: true, message: '请输入原始供货折扣', trigger: 'blur' }],
    terminalSalesChannel: [{ required: true, message: '请输入终端销售渠道', trigger: 'blur' }],
    appliedSupplyPrice: [{ required: true, message: '请输入申请单位供货价', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    appliedSupplyDiscount: [{ required: true, message: '请输入申请供货折扣', trigger: 'blur' }],
    incentiveType: [{ required: true, message: '请输入配赠类型', trigger: 'change' }],
    incentiveRatio: [{ required: true, message: '请输入配赠比例', trigger: 'blur' }],
    rebateMethod: [{ required: true, message: '请输入返利方式', trigger: 'change' }],
    rebateGoodsRatio: [{ required: true, message: '请输入返货比例', trigger: 'blur' }],
    rebateCashAmount: [{ required: true, message: '请输入返现金额', trigger: 'blur' }],
    appliedTerminalPolicy: [{ required: true, message: '请输入终端销售政策', trigger: 'blur' }],
    supplyFloorPrice: [{ required: true, message: '请输入供货底价', trigger: 'blur' }],
    supplyFloorDiscountRate: [{ required: true, message: '请输入供货底价折扣率', trigger: 'blur' }],
    distributorGrossMarginGuarantee: [{ required: true, message: '请输入经销商毛保比例', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    channelPartnerGrossMarginGuarantee: [{ required: true, message: '请输入渠道伙伴毛利率保障', trigger: 'blur' }],
    minPriceForGmg: [{ required: true, message: '请输入最小价格保障', trigger: 'blur' }],
    appliedDailyRetailPrice: [{ required: true, message: '请输入申请终端销售价-日常', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
    appliedDailyMechanism: [{ required: true, message: '请输入申请终端销售机制-日常', trigger: 'blur' }],
    appliedPromoRetailPrice: [{ required: true, message: '请输入申请终端销售价-大促', trigger: 'blur' }, { validator: validateRoi, message: '只能输入数字格式，小数保留2位', trigger: 'blur' }],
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
    priceContractApplicationGrandsons: []
  }
});
const emits = defineEmits(["submitForm"])

const { rules, form } = toRefs(data);

function submitForm () {
  proxy.$refs.sonRef.validate((valid) => {
    if (valid) {
      form.value.uniqueId = Date.now()
      emits("submitForm", form.value)
    }
  });
}
function cancel () {
  open.value = false
}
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
    priceContractApplicationGrandsons: []
  }
  proxy.resetForm("sonRef");
}

const loading = ref(false)
const options = ref([])
const remoteMethod = (query) => {
  if (query.trim().length >= 5) {
    loading.value = true
    setTimeout(async () => {
      loading.value = false
      const res = await getCustomerList({ customerName: query })
      if (res.code === 200) {
        options.value = res.data.map(item => ({
          label: item.NAME,
          value: item.CODE
        }))
      }
    }, 200)
  } else {
    options.value = []
  }
}
function handleChange () {
  form.value.customerCode = options.value.find(item => item.label == form.value.customerName)?.value
}

function emiteditDate (val) {
  form.value = Object.assign({}, form.value, val)
}
defineExpose({
  resetForm,
  emiteditDate
})
</script>
<style></style>
