<template>
  <div>
    <!-- 新增或修改JD对话框 -->
    <el-dialog :title="title" v-model="open" width="80%" append-to-body draggable destroy-on-close
      :close-on-click-modal="false">
      <el-form ref="productRef" :model="form" :rules="rules" label-width="155px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="产品编码" prop="productCode">
              <el-select v-model="form.productCode" filterable remote placeholder="请准确填写所申请的物料编码"
                :remote-method="remoteMethod" :loading="loading" style="width: 100%" @change="handleChange" clearable>
                <el-option v-for="item in options" :key="item.value" :label="item.value" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="form.productName" placeholder="请输入产品名称" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">

            <el-form-item label="产品规格" prop="productSpec">
              <el-input v-model="form.productSpec" placeholder="请输入产品规格" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品性质" prop="productNature">
              <el-tooltip class="box-item" effect="customized" content="当销售政策中包含返货时，请选填“货返品”" placement="top">
                <el-select v-model="form.productNature" placeholder="请选择产品性质" style="width: 100%" clearable
                  @change="handleChangeNature">
                  <el-option v-for="item in productNatureList" :key="item.value" :label="item.label"
                    :value="item.value" />
                </el-select>
              </el-tooltip>
            </el-form-item>

          </el-col>
          <el-col :span="12">
            <el-form-item label="零售价" prop="retailPrice">
              <el-input v-model="form.retailPrice" placeholder="请输入零售价" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.productNature != 3">
            <el-form-item label="数量" prop="quantity">
              <el-input v-model="form.quantity" placeholder="请输入数量" type="number" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="mainform.channel == '2'">
            <el-form-item label="原供货价" prop="originalSupplyPrice">
              <el-input v-model="form.originalSupplyPrice" placeholder="仅申请调价时填写此项" type="number" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="mainform.channel == '2'">
            <el-form-item label="原供货折扣率" prop="originalSupplyDiscount">
              <el-input v-model="originalSupplyDiscount" disabled>
                <template #suffix>
                  %
                </template>
              </el-input>
            </el-form-item>
          </el-col>

          <el-col :span="12" v-if="form.productNature == 1">
            <el-form-item label="申请单位供货价" prop="appliedSupplyPrice">
              <el-input v-model="form.appliedSupplyPrice" placeholder="请输入申请单位供货价" type="number" :min="0"
               @keyup.enter ="handlePriceBlur" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.productNature == 1">
            <el-form-item label="申请单位供货折扣率" prop="appliedSupplyDiscount">
              <el-input v-model="form.appliedSupplyDiscount" placeholder="请输入申请单位供货折扣率" type="number" :min="0"
                @keyup.enter ="handleDiscountBlur">
                <template #suffix>
                  %
                </template>
              </el-input>
            </el-form-item>
          </el-col>

          <el-col :span="12"
            v-if="mainform.channel == '2' && (mainProform.businessScenario == '1' || mainProform.businessScenario == '2' || mainProform.businessScenario == '5' || mainProform.businessScenario == '6')">
            <el-form-item label="库存总量" prop="totalInventory">
              <el-tooltip class="box-item" effect="customized" content="若因效期问题调整价格，请填写该项；库存总量含电商仓、菜鸟仓、产成品大库的库存可销售数量"
                placement="top">
                <el-input v-model="form.totalInventory" placeholder="请输入库存总量" type="number" :min="0" />
              </el-tooltip>
            </el-form-item>

          </el-col>
          <el-col :span="12"
            v-if="mainform.channel == '2' && (mainProform.businessScenario == '1' || mainProform.businessScenario == '2' || mainProform.businessScenario == '5' || mainProform.businessScenario == '6')">
            <el-form-item label="目标销售量" prop="targetSalesVolume">
              <el-tooltip class="box-item" effect="customized" content="若因效期问题调整价格，请填写该项" placement="top">
                <el-input v-model="form.targetSalesVolume" placeholder="请输入目标销售量" type="number" :min="0" />
              </el-tooltip>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="mainform.channel != '3'">
            <el-form-item label="A价" prop="priceA">
              <el-input v-model="form.priceA" placeholder="请输入A价" disabled />
            </el-form-item>

          </el-col>
          <el-col :span="12" v-if="!(mainform.channel == '3' && mainform.terminalSalesArea == '2')">
            <el-form-item label="二手价" prop="secondHandPrice">
              <el-input v-model="form.secondHandPrice" placeholder="请输入二手价" disabled />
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
import { listPricecontrolrule, } from "@/api/calculation/pricecontrolrule/pricecontrolrule.js";
import { getNameList, getCustomerList } from '@/api/mechanism'
import { watch } from 'vue';
const { proxy } = getCurrentInstance();
const { price_contract_product_nature } = proxy.useDict('price_contract_product_nature');
const title = defineModel("title", "新增产品")
const open = defineModel("open", false)
const editForm = defineModel("editForm", {
  type: Object,
  default: () => ({})
})
const emits = defineEmits(["submitForm"])
const shouldShowContent = ref(false)
const mainform = ref({
  terminalSalesArea: null,
  channel: null,
})
const mainProform = ref({
  businessScenario: null,
})
const data = reactive({
  rules: {
    productCode: [{ required: true, message: '请输入产品编码', trigger: 'blur' }],
    productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
    productSpec: [{ required: true, message: '请输入产品规格', trigger: 'blur' }],
    productNature: [{ required: true, message: '请输入产品性质', trigger: 'blur' }],
    retailPrice: [{ required: true, message: '请输入零售价', trigger: 'blur' }],
    quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
    totalInventory: [{ required: true, message: '请输入库存总量', trigger: 'blur' }],
    targetSalesVolume: [{ required: true, message: '请输入目标销售量', trigger: 'blur' }],
    priceA: [{ required: true, message: '请输入A价', trigger: 'blur' }],
    secondHandPrice: [{ required: true, message: '请输入二手价', trigger: 'blur' }],
    // originalSupplyPrice: [{ required: true, message: '请输入原供货价', trigger: 'blur' }],
    // originalSupplyDiscount: [{ required: true, message: '请输入原供货折扣', trigger: 'blur' }],
    originalSupplyPrice: [],
    originalSupplyDiscount: [],
    appliedSupplyPrice: [{ required: true, message: '请输入申请单位供货价', trigger: 'blur' }, {
      validator: (rule, value, callback) => {
        if (value > 0) {
          callback()
        } else {
          if (form.value.productNature == 1) callback(new Error('请输入申请单位供货价'))
          else callback()
        }
      }, trigger: 'blur'
    }],
    appliedSupplyDiscount: [{ required: true, message: '请输入申请供货折扣', trigger: 'blur' }],
  },
});
const form = ref({
  productCode: null,
  productName: null,
  productSpec: null,
  productNature: null,
  retailPrice: null,
  quantity: null,
  totalInventory: null,
  targetSalesVolume: null,
  priceA: null,
  secondHandPrice: null,
  originalSupplyPrice: null, // 原供货价
  originalSupplyDiscount: null, // 原供货折扣
  appliedSupplyPrice: null, // 申请单位供货价
  appliedSupplyDiscount: null, // 申请供货折扣
})
const { rules } = toRefs(data);
const originalSupplyDiscount = computed(() => {
  if (form.value.productNature == 1) {
    if (form.value.originalSupplyPrice > 0 && form.value.retailPrice > 0) {
      return ((form.value.originalSupplyPrice / form.value.retailPrice) * 100).toFixed(1)
    } return null
  }
  return 0
})

// function submitForm () {
//   form.value.originalSupplyDiscount = (originalSupplyDiscount.value / 100).toFixed(4)
//   form.value.appliedSupplyDiscount = (form.value.appliedSupplyDiscount / 100).toFixed(4)
//   proxy.$refs.productRef.validate((valid) => {
//     if (valid) {
//       form.value.uniqueId = Date.now()

//       emits("submitForm", form.value)
//     }
//   });
// }

function submitForm () {
  // 创建表单数据副本用于提交，避免修改原始数据
  const submitData = { ...form.value };
  submitData.originalSupplyDiscount = (originalSupplyDiscount.value / 100).toFixed(4);
  // 修复浮点数精度问题，使用parseFloat确保数值精度
  submitData.appliedSupplyDiscount = parseFloat((form.value.appliedSupplyDiscount / 100).toFixed(4));
  proxy.$refs.productRef.validate((valid) => {
    if (valid) {
      submitData.uniqueId = Date.now();
      emits("submitForm", submitData);
    }
  });
}
function cancel () {
  open.value = false
}
function reset () {
  form.value = {
    productCode: null,
    productName: null,
    productSpec: null,
    productNature: '1',
    retailPrice: null,
    quantity: 1,
    totalInventory: null,
    targetSalesVolume: null,
    priceA: null,
    secondHandPrice: null,
    originalSupplyPrice: null, // 原供货价
    originalSupplyDiscount: null, // 原供货折扣
    appliedSupplyPrice: 0, // 申请单位供货价
    appliedSupplyDiscount: null, // 申请供货折扣
  }
  proxy.resetForm("productRef");
  editForm.value.productNature = '1';
}

const loading = ref(false)
const options = ref([])
const remoteMethod = (query) => {
  if (query.trim().length >= 2) {
    loading.value = true
    setTimeout(async () => {
      loading.value = false
      const res = await getNameList({ inventoryCode: query })
      if (res.code === 200) {
        if (res.data.length == 0) {
          proxy.$modal.msgError('请联系' + (mainform.value.channel === '3' ? '白羽' : '陈敏茹') + '维护该产品信息');
          return
        }
        options.value = res.data.map(item => ({
          label: item.inventoryName,
          value: item.inventoryCode,
          inventorySpec: item.inventorySpec,
          unitPrice: item.unitPrice,
        }))
      }
    }, 200)
  } else {
    options.value = []
  }
}
async function handleChange () {
  if (!form.value.productCode) return
  form.value.productName = options.value.find(item => item.value == form.value.productCode)?.label
  form.value.productSpec = options.value.find(item => item.value == form.value.productCode)?.inventorySpec
  form.value.retailPrice = options.value.find(item => item.value == form.value.productCode)?.unitPrice
  const res = await listPricecontrolrule({
    pageNum: 1,
    pageSize: 10,
    orderByColumn: "update_time",
    desc: "desc",
    materialCode: form.value.productCode,
    promotionLevelKey: 3
  })
  console.log(res.rows);

  // 当产品未配置二手价时
    if (res.rows.length == 0 || res.rows[0].promotionPriceControl == 0) {
      proxy.$modal.msgError('该产品未配置二手价,请联系李姝璇配置')
      // 清空A价和二手价字段
      form.value.priceA = null;
      form.value.secondHandPrice = null;
      return
    }


  console.log(res.rows);
  if (mainform.value.channel != '3') {
    form.value.priceA = String(res.rows[0].aPriceControl)
  } else {
    form.value.priceA = "0"
  }
  if (!(mainform.value.channel == '3' && mainform.value.terminalSalesArea == '2')) {
    form.value.secondHandPrice = String(res.rows[0].promotionPriceControl)
  } else {
    form.value.secondHandPrice = "0"
  }
}
function handleChangeNature () {
  if (form.value.productNature == 3) form.value.quantity = null
  else form.value.quantity = 1
}
function emitProDate (val) {
  mainProform.value = Object.assign({}, mainProform.value, val)
  console.log(form.value);

}
function emitMainDate (val) {
  mainform.value = Object.assign({}, mainform.value, val)
}
function emitEditItem (val) {
  form.value = Object.assign({}, form.value, val)
  form.value.appliedSupplyDiscount = form.value.appliedSupplyDiscount * 100
}
const productNatureList = computed(() => {
  if (mainform.value.channel == '3') {
    return price_contract_product_nature.value.filter(item => item.value != 3)
  } else if (mainform.value.channel == '2') {
    if (mainProform.value.businessScenario == '1' || mainProform.value.businessScenario == '2' || mainProform.value.businessScenario == '3' || mainProform.value.businessScenario == '4') {
      return price_contract_product_nature.value.filter(item => item.value != 3)
    } else if (mainProform.value.businessScenario == '5' || mainProform.value.businessScenario == '6' || mainProform.value.businessScenario == '7') {
      return price_contract_product_nature.value.filter(item => item.value == 1)
    }
  } else {
    return price_contract_product_nature.value
  }
})

function handlePriceBlur () {
  if (form.value.productNature == 1) {
    if (form.value.appliedSupplyPrice > 0 && form.value.retailPrice > 0) {
      // 计算折扣率：(供货价 / 零售价) * 100
      form.value.appliedSupplyDiscount = parseFloat(((form.value.appliedSupplyPrice / form.value.retailPrice) * 100).toFixed(1));
      console.log('计算出的折扣率:', form.value.appliedSupplyDiscount);
      return;
    }
    form.value.appliedSupplyDiscount = null;
    return;
  }
  form.value.appliedSupplyDiscount = 0;
}

function handleDiscountBlur () {
    if (form.value.appliedSupplyDiscount > 0 && form.value.retailPrice > 0) {
      // 计算供货价：零售价 * (折扣率 / 100)
      form.value.appliedSupplyPrice = parseFloat((form.value.retailPrice * form.value.appliedSupplyDiscount / 100).toFixed(1));
      console.log('计算出的供货价:', form.value.appliedSupplyPrice);
      return;
    }
    form.value.appliedSupplyPrice = null;
    return;
}
defineExpose({
  reset,
  emitProDate,
  emitMainDate,
  emitEditItem
})
</script>
<style>
.el-popper.is-customized {
  padding: 6px 12px;
  max-width: 35vw;
  color: #ff4b4b;
  background: linear-gradient(90deg, rgb(252, 241, 182), rgb(254, 243, 183));
}

.el-popper.is-customized .el-popper__arrow::before {
  background: linear-gradient(45deg, rgb(241, 230, 166), rgb(254, 243, 183));
  right: 0;
}
</style>
