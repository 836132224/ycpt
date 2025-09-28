<template>
  <div>
    <el-form :model="form" :rules="rules" ref="userRef" label-width="106px">
      <el-row :gutter="20" class="mb8">
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="手机号" prop="userPhone" style="width: 100%;">
            <el-input v-model.trim="form.userPhone" disabled />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="填报人" prop="userName">
            <el-input v-model.trim="form.userName" disabled />
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="平台" prop="platformKey">
            <el-select v-model.trim="form.platformKey" placeholder="请选择平台"
              @change="changeDict(platform_options, 'platformKey', 'platformName')" clearable>
              <el-option v-for="dict in platform_options" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="大促等级" prop="promotionLevelKey">
            <el-select v-model.trim="form.promotionLevelKey" placeholder="请选择大促等级"
              @change="changeDict(promotion_level, 'promotionLevelKey', 'promotionLevelName')" clearable>
              <el-option v-for="dict in promotion_level" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>


        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6" v-if="route.meta.title == '达播'">
          <el-form-item label="达人名称" prop="expertName">
            <!-- <el-input v-model.trim="form.expertName" placeholder="请输入达人名称" /> -->
            <el-select v-model="form.expertName" filterable remote allow-create default-first-option
              :reserve-keyword="false" placeholder="请输入达人名称" :remote-method="getNameHistory" clearable>
              <el-option v-for="item in nameList" :key="item.id" :label="item.expertName" :value="item.expertName" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6" v-if="route.meta.title == '达播'">
          <el-form-item label="达人等级" prop="expertLevelKey">
            <el-select v-model.trim="form.expertLevelKey" placeholder="请选择达人等级"
              @change="changeDict(expert_level, 'expertLevelKey', 'expertLevelName')" clearable>
              <el-option v-for="dict in expert_level" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6" v-if="route.meta.title == '达播'">
          <el-form-item label="合作频次" prop="cooperationFrequencyKey">
            <el-select v-model.trim="form.cooperationFrequencyKey" placeholder="请选择合作频次"
              @change="changeDict(cooperation_frequency, 'cooperationFrequencyKey', 'cooperationFrequencyName')"
              clearable>
              <el-option v-for="dict in cooperation_frequency" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="优惠方式" prop="discountMethodsKey">
            <el-select v-model.trim="form.discountMethodsKey" placeholder="请选择优惠方式"
              @change="changeDict(discount_methods, 'discountMethodsKey', 'discountMethodsName')" clearable>
              <el-option v-for="dict in discount_methods" :key="dict.value" :label="dict.label"
                :value="dict.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6" v-if="route.meta.title == '达播'">
          <el-form-item label="坑位费" prop="pitFee">
            <!-- @input="handleInput" ref="inputRef" -->
            <el-input v-model.trim="form.pitFee" placeholder="请输入坑位费" clearable />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6" v-if="route.meta.title == '达播'">
          <el-form-item label="直播时间" prop="liveTime">
            <el-date-picker v-model.trim="form.liveTime" type="datetime" placeholder="请选择直播时间"
              value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" clearable />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6" v-if="route.meta.title == '达播'">
          <el-form-item label="佣金比例(%)" prop="commissionRate" style="width: 100%;">
            <el-input v-model.trim="form.commissionRate" placeholder="请输入佣金比例" clearable />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="直播间名称" prop="liveRoomName">
            <el-select v-model="form.liveRoomName" filterable remote allow-create default-first-option
              :reserve-keyword="false" placeholder="请输入直播间名称" :remote-method="getliveNameHistory" clearable>
              <el-option v-for="item in liveNameList" :key="item.id" :label="item.liveRoomName"
                :value="item.liveRoomName" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6" v-if="route.meta.title == '达播'">
          <el-form-item label="坑产预估" prop="pitProductionEstimation">
            <el-input v-model.trim="form.pitProductionEstimation" placeholder="请输入坑产预估" clearable />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6" v-if="route.meta.title == '达播'">
          <el-form-item label="Roi" prop="roi">
            <el-input v-model.trim="calculatedValue" disabled />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="品牌" prop="brandDictionaryKey">
            <el-select v-model.trim="form.brandDictionaryKey" placeholder="请选择品牌"
              @change="changeDict(brand_choice, 'brandDictionaryKey', 'brandDictionaryName')" clearable>
              <el-option v-for="item in brand_choice" :key="item.value" :label="item.label"
                :value="item.value"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="6">
          <el-form-item label="备注">
            <el-input v-model.trim="form.remark" type="textarea" placeholder="请输入备注" maxlength="80"
              show-word-limit></el-input>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <el-button type="primary" plain icon="Plus" @click="onAddItem">添加机制</el-button>
    <el-tag type="danger" style="margin-left: 20px;">
      重要提示：若需随单配赠包材或周边物料，请务必在机制提交时一并填写，禁止派送未经审批的物料！
    </el-tag>

    <tableItem v-model:activities="activities"></tableItem>
    <div style="float: right;">
      <el-button type="primary" plain icon="Tickets" @click="toCalculation">测算
      </el-button>
    </div>
    <calculationDialog v-model:activities="activities"></calculationDialog>
    <el-dialog title="产品形态" v-model="open" width="40%" append-to-body draggable destroy-on-close>
      <el-form ref="tableDataruleRef" :model="tableForm" :rules="tableDatarules" label-width="">
        <el-form-item label="" prop="def3">
          <el-radio-group v-model="tableForm.def3" size="small">
            <el-radio :label="dict.label" :value="dict.value" v-for="dict in sales_type"></el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="单品机制中只能选择一个SKU作为主品" required label-width=""></el-form-item>
        <el-form-item label="套组机制中需选择两个及以上SKU作为主品" required label-width=""></el-form-item>
        <el-form-item label="秒杀品只能选择一个或者多个为主品的SKU" required label-width=""></el-form-item>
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
import tableItem from "./tableItem.vue";
import calculationDialog from "./calculation.vue";
import useUserStore from "@/store/modules/user";
import { getId, getDetailData, getDataNoId, getExpertNameAndLiveName } from "@/api/calculation/materialarchive/materialarchive.js";
const { userInfo } = useUserStore();
const { proxy } = getCurrentInstance();
const { brand_choice, discount_methods, cooperation_frequency, expert_level, promotion_level, platform_options, sales_type } = proxy.useDict("brand_choice", "discount_methods", "cooperation_frequency", "expert_level", "promotion_level", "platform_options", "sales_type");
const route = useRoute()
const router = useRouter()

const open = ref(false)
const liveNameList = ref(null)
const nameList = ref([])
const mechanismId = ref(null)
const inputRef = ref()
const activities = ref({
  tableData: [],
  formData: {},
  dialogVisible: false
})
const tableDatarules = {
  def3: [
    { required: true, message: "产品形态不能为空", trigger: "blur" }
  ],
}
const tableForm = ref({})
const validateRoi = (rule, value, callback) => {
  // const result = value?.split(',').join('')
  const regex = /^\d+(\.\d{1,2})?$/; // 正则表达式，匹配整数或两位小数
  console.log(value);
  if (!regex.test(value)) {
    callback(new Error('只能输入数字格式，小数保留两位'));
  } else {
    callback()
  }
}
const validateRate = (rule, value, callback) => {
  const regex = /^[+]{0,1}(\d+)$/;
  if (!regex.test(value)) {
    callback(new Error('只能输入正整数'));
  } else {
    callback()
  }
}
watch(() => route, (newVal) => {
  if (newVal.query?.isUpdata === 'edit' && newVal.query) {
    // 编辑
    mechanismId.value = newVal.query.mechanismId;
    getInfoList()
  } else if (newVal.query?.isUpdata === 'reuse' && newVal.query) {
    // 复用
    mechanismId.value = newVal.query.mechanismId;
    getDataNoIdList()
  } else {
    mechanismId.value = null;
  }
}, {
  immediate: true,
  deep: true
})
const data = reactive({
  form: {
    userPhone: userInfo.phonenumber,
    userId: userInfo.userId,
    userName: userInfo.nickName,
    mechanismType: null,
    platformKey: null,
    platformName: null,
    promotionLevelKey: null,
    promotionLevelName: null,
    expertName: null,
    expertLevelKey: null,
    expertLevelName: null,
    cooperationFrequencyKey: null,
    cooperationFrequencyName: null,
    discountMethodsKey: null,
    discountMethodsName: null,
    brandDictionaryKey: null,
    brandDictionaryName: null,
    pitFee: '',
    liveTime: null,
    commissionRate: '',
    liveRoomName: null,
    pitProductionEstimation: '',
    roi: null,
    remark: null,
    activityName: null,
    materialCode: null,
    materialName: null,
    materialBrand: null,
    materialSpecification: null,
    materialPrice: null,
    materialNum: null,
    materialPropertiesKey: null,
    materialPropertiesName: null,
    retailTotalPrice: null,
  },
  rules: {
    platformKey: [{ required: true, message: "平台不能为空", trigger: ["blur", "change"] }],
    brandDictionaryKey: [{ required: true, message: "品牌不能为空", trigger: ["blur", "change"] }],
    roi: [{ required: true, message: "Roi不能为空", trigger: "blur" }],
    liveRoomName: [{ required: true, message: "直播间名称不能为空", trigger: "blur" }],
    // { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }
    pitProductionEstimation: [{ required: true, message: "坑产预估不能为空", trigger: "blur" }, { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }],
    commissionRate: [{ required: true, message: "佣金比例不能为空", trigger: "blur" }, { validator: validateRate, trigger: 'blur', message: '请输入正整数' }],
    liveTime: [{ required: true, message: "直播时间不能为空", trigger: ["blur", "change"] }],
    //{ validator: validateRoi, trigger: 'change', message: '请输入数字且小数保留两位' }
    pitFee: [{ required: true, message: "坑位费不能为空", trigger: "blur" }, { validator: validateRoi, trigger: 'blur', message: '请输入数字且小数保留两位' }],
    discountMethodsKey: [{ required: true, message: "优惠方式不能为空", trigger: ["blur", "change"] }],
    promotionLevelKey: [{ required: true, message: "大促等级不能为空", trigger: ["blur", "change"] }],
    cooperationFrequencyKey: [{ required: true, message: "合作频次不能为空", trigger: ["blur", "change"] }],
    expertLevelKey: [{ required: true, message: "达人等级不能为空", trigger: ["blur", "change"] }],
    expertName: [{ required: true, message: "达人名称不能为空", trigger: "blur" }]
  }
});
const { form, rules } = toRefs(data);
const now = new Date()


const calculatedValue = computed(() => {
  // ROI=坑产预估/（坑位费+（坑产预估*佣金比例））
  const estimation = Number(form.value.pitProductionEstimation) || 0;
  const fee = Number(form.value.pitFee) || 0;
  const rate = Number(form.value.commissionRate) / 100 || 0;
  if (estimation == 0 || fee == 0 || rate == 0) {
    return '0.00'; // 如果任何一个值为0，返回0.00 
  } else {
    const denominator = fee + (estimation * rate);
    if (denominator <= 0) return '0.00'; // 避免除以 0 或负数
    const result = estimation / denominator;
    return isNaN(result) ? '0.00' : result.toFixed(2);
  }
})
watch(() => form.value, (newValue) => {
  activities.value.formData = { ...newValue };
}, { deep: true, immediate: true })
const onAddItem = () => {
  form.value.roi = calculatedValue.value
  proxy.$refs.userRef.validate(valid => {
    if (valid) {
      getId().then(res => {
        const obj = {
          activityName: undefined,
          pagePrice: undefined,
          livePrice: undefined,
          activityType: "0",
          activityStartTime: undefined,
          activityEndTime: undefined,
          activityCrossStoreFull: undefined,
          activityCrossStoreReduction: undefined,
          activityCoupon: undefined,
          activityRedEnvelope: undefined,
          has88vip: undefined,
          activityShoppingGoldRecharge: undefined,
          activityShoppingGoldEarned: undefined,
          retailTotalPrice: undefined,
          packageDiscountRate: undefined,
          minPurchasePrice: undefined,
          liveStreamingRevenueAfterTax: undefined,
          lowestPostTaxIncome: undefined,
          liveFinalEvaluationResult: undefined,
          isClick: false,
          materials: [],
          id: res.data.id,
          def1: undefined,
          def2: undefined,
          def4: undefined,
          def5: undefined,
          secondHandStatus: undefined,
          aPriceStatus: undefined,
          singlePriceStatus: undefined,
        }
        activities.value.tableData.push(obj)
        tableForm.value = Object.assign({}, obj)
        tableForm.value.def3 = '1'
        open.value = true;
        // activities.value.formData = Object.assign({}, form.value)
      })
    } else {
      proxy.$message.error('请将基础信息填写完整')
    }
  });
}
function cancel () {
  open.value = false;
  proxy.resetForm("tableDataruleRef");
}
function submitForm () {
  proxy.$refs.tableDataruleRef.validate(valid => {
    if (valid) {
      const index = activities.value.tableData.findIndex(item => item.id === tableForm.value.id)
      if (index !== -1) {
        activities.value.tableData[index].def3 = tableForm.value.def3
        open.value = false;
        proxy.resetForm("tableDataruleRef");
      } else {
        proxy.$message.error('请选择要修改的机制')
      }
    }
  })
}
function getInfoList () {
  getDetailData(mechanismId.value).then(res => {
    form.value = { ...res.data }
    activities.value.formData = { ...res.data }
    res.data.activities.forEach(item => {
      item.activityType = String(item.activityType)
      item.has88vip = String(item.has88vip)
      item.def3 = String(item.def3)
    })
    activities.value.tableData = res.data.activities
  })
}
function getDataNoIdList () {
  getDataNoId(mechanismId.value).then(res => {
    res.data.id = null
    form.value = { ...res.data }
    activities.value.formData = { ...res.data }
    res.data.activities.forEach(item => {
      item.activityType = String(item.activityType)
      item.has88vip = String(item.has88vip)
      item.def3 = String(item.def3)
    })
    activities.value.tableData = res.data.activities
  })
}
function changeDict (list, val, label) {
  form.value[label] = list.find(item => item.value === form.value[val]).label
}
const toCalculation = () => {
  if (activities.value.tableData.length == 0) {
    proxy.$message.error('请添加机制')
    return
  }
  const brandList = activities.value.tableData.map(activity => activity.materials.every(res =>
    res.materialBrand === "无" ||
    res.materialBrand === activities.value.formData.brandDictionaryName
  ))
  const isBrand = brandList.every(res => res)
  if (!isBrand) {
    proxy.$message.error('主品的品牌必须和表单填写的品牌一致')
    return
  }
  form.value.roi = calculatedValue.value
  const validator = activities.value.tableData.map(activity => {
    let hasValidKey = true;
    let isActivityName = true;
    if (!activity.activityName) isActivityName = false
    let countNum = true;
    let countRes = true;
    if (!activity.def3) countNum = false
    if (activity.def3 == 1) {
      const count = activity.materials.reduce((acc, material) => {
        return material.materialPropertiesKey == '0' ? acc += 1 : acc;
      }, 0);
      if (count > 1) countNum = false
    } else if (activity.def3 == 3) {
      const count = activity.materials.some(material => material.materialPropertiesKey == '1');
      if (count) countRes = false
    }
    // 遍历物料并校验
    const materialValidations = activity.materials.map(material => {
      const errors = [];
      if (material.materialNum === undefined || material.materialNum < 1) {
        errors.push('数量必须≥1');
        material.materialNum = Math.max(1, material.materialNum || 1); // 自动修正为1
      }
      if (material.materialPropertiesKey === undefined || material.materialPropertiesKey === null || material.materialPropertiesKey === '') {
        errors.push('产品性质未选择');
      }
      return {
        valid: errors.length === 0,
      };
    });
    const propertiesKeyres = activity.materials.some(res => res.materialPropertiesKey == "0")
    hasValidKey = materialValidations.every(m => m.valid);
    return {
      result: hasValidKey && isActivityName && propertiesKeyres && isBrand && countNum && countRes,
    }
  });
  const flagRes = validator.every(res => res.result)
  if (!flagRes) {
    proxy.$message.error('请将商品信息填写完整且商品分类必须对应商品的产品形态')
  } else {
    activities.value.tableData.forEach(activity => {
      console.log();
      if (activity.activityType == 1) {
        activity.activityTime = [activity.activityStartTime, activity.activityEndTime]
      }
      activity.materials.forEach(material => {
        material.retailTotalPrice = Number(material.materialNum) * Number(material.materialPrice)
      })
      activity.retailTotalPrice = activity.materials.reduce((total, material) =>
        total + Number(material.retailTotalPrice || 0), 0);
      // total + (material.materialPropertiesKey != 1 ? Number(material.retailTotalPrice || 0) : 0)
    })
    activities.value.dialogVisible = true
  }
}

function getNameHistory (query) {
  if (query) {
    console.log(query, form.value.expertName, 'sssss');
    form.value.expertName = query
    getExpertNameAndLiveName({ expertName: form.value.expertName, liveName: null }).then(res => {
      console.log(res.data);
      nameList.value = res.data
      // form.value.liveRoomName = res.data.liveRoomName
    })
  } else {
    nameList.value = []
  }
}

function getliveNameHistory (query) {
  if (query) {
    form.value.liveRoomName = query
    getExpertNameAndLiveName({ liveName: form.value.liveRoomName, expertName: null }).then(res => {
      liveNameList.value = res.data
    })
  } else {
    liveNameList.value = []
  }
}
function handleInput (value) {
  const inputEl = inputRef.value?.input; // 获取原生输入框元素
  if (!inputEl) return;

  // 保存当前光标位置
  const cursorPosition = inputEl.selectionStart;
  const originalValue = inputEl.value;

  // 计算左边非格式字符的数量（忽略逗号和负号）
  let leftCharCount = 0;
  for (let i = 0; i < cursorPosition; i++) {
    const char = originalValue[i];
    if (char !== ',' && char !== '-') leftCharCount++;
  }

  // 清理非法字符（只允许数字、负号、小数点）
  let cleaned = value.replace(/[^-\d.]/g, '');

  // 处理多个负号：只保留第一个
  const hasNegative = cleaned.startsWith('-');
  cleaned = cleaned.replace(/-/g, '');
  if (hasNegative) cleaned = '-' + cleaned;

  // 拆分整数和小数部分
  let [integerPart, decimalPart] = cleaned.split('.');

  // 处理整数部分
  integerPart = integerPart.replace(/-/g, '') || '0'; // 移除内部的负号
  if (integerPart === '') integerPart = undefined; // 避免空字符串

  // 添加千位分隔符（排除负号）
  const formattedInteger = integerPart.replace(/\B(?=(\d{3})+(?!\d))/g, ',');
  let formattedValue = hasNegative ? `-${formattedInteger}` : formattedInteger;

  // 处理小数部分（最多两位）
  if (decimalPart !== undefined) {
    formattedValue += `.${decimalPart.slice(0, 2)}`;
  }

  // 更新显示值
  form.value.pitFee = formattedValue;

  // 计算并设置新光标位置
  nextTick(() => {
    let newPos = 0;
    let count = 0;
    for (let i = 0; i < formattedValue.length; i++) {
      const char = formattedValue[i];
      if (char !== ',' && char !== '-') count++;
      if (count === leftCharCount) {
        newPos = i + 1; // 光标置于当前计数后
        break;
      }
    }
    newPos = Math.min(newPos, formattedValue.length); // 确保不越界
    inputEl.setSelectionRange(newPos, newPos);
  });
}
</script>

<style scoped lang="scss">
::v-deep .el-input-number {
  width: 100%;
}
</style>
