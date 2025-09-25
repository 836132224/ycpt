<template>
  <div>
    <el-drawer v-model="activities.dialogVisible" :title="title" direction="rtl" :size="size" destroy-on-close
      @close="handleClose">
      <div class="drawerBox">
        <div style="min-height: 60vh;margin-bottom: 20px;width: 100%;">
          <el-form ref="userRef" :model="activities" :rules="rules" label-width="110px">
            <div class="shopbox" v-for="(item, index) in activities.tableData" :key="index">
              <el-row :gutter="20">
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="机制名称" style="width: 100%;">
                    {{ item.activityName }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="页面标价" :prop="`tableData.${index}.pagePrice`" :rules="rules.pagePrice">
                    <el-input v-model="item.pagePrice" maxlength="30" />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">

                  <el-form-item label="机制直播价" :prop="`tableData.${index}.livePrice`" :rules="rules.livePrice">
                    <el-input v-model="item.livePrice" />
                  </el-form-item>
                </el-col>

                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="机制有效期">
                    <el-radio-group v-model="item.activityType" class="ml-4">
                      <el-radio value="0">永久</el-radio>
                      <el-radio value="1">选择日期</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="机制开始时期" v-if="item.activityType != 1"
                    :prop="`tableData.${index}.activityStartTime`" :rules="rules.activityStartTime">
                    <el-date-picker v-model="item.activityStartTime" type="datetime" placeholder="机制有效期"
                      value-format="YYYY-MM-DD HH:mm:ss" />
                  </el-form-item>
                  <el-form-item label="机制(开始|结束)" v-if="item.activityType == 1"
                    :prop="`tableData.${index}.activityEndTime`" :rules="rules.activityEndTime">
                    <el-date-picker v-model="item.activityTime" type="datetimerange" range-separator="-"
                      start-placeholder="开始日期" end-placeholder="结束日期" @change="handeleTime(item.activityTime, index)"
                      value-format="YYYY-MM-DD HH:mm:ss" />
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8"
                  v-if="activities.formData.platformName == '天猫' || activities.formData.platformName == '小红书'">
                  <el-form-item label="活动详情">
                    <el-button @click="handleView(item, index)">查看</el-button>
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8"
                  v-if="activities.formData.platformName == '天猫' || activities.formData.platformName == '小红书'">
                  <el-form-item label="是否88vip" :prop="`tableData.${index}.has88vip`" :rules="rules.has88vip">
                    <el-radio-group v-model="item.has88vip" class="ml-4">
                      <el-radio value="0">是</el-radio>
                      <el-radio value="1">否</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
                <div
                  v-if="item.isClick && (activities.formData.platformName == '天猫' || activities.formData.platformName == '小红书')">
                  <el-row :gutter="20">
                    <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                      <el-form-item label="跨店满减">
                        <el-row :gutter="10">
                          <el-col :span="12" style="display: flex;align-content: center;">满：
                            <el-input v-model="item.activityCrossStoreFull" disabled /></el-col>
                          <el-col :span="12" style="display: flex;align-content: center;">减：
                            <el-input v-model="item.activityCrossStoreReduction" disabled /></el-col>
                        </el-row>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                      <el-form-item label="优惠券">
                        <el-input v-model.number="item.activityCoupon" disabled>
                        </el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                      <el-form-item label="红包">
                        <el-input v-model.number="item.activityRedEnvelope" disabled>
                        </el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                      <el-form-item label="购物金">
                        <el-row :gutter="10">
                          <el-col :span="12" style="display: flex;align-content: center;">充： <el-input
                              v-model.number="item.activityShoppingGoldRecharge" maxlength="50" disabled /></el-col>
                          <el-col :span="12" style="display: flex;align-content: center;">得： <el-input
                              v-model.number="item.activityShoppingGoldEarned" maxlength="50" disabled /></el-col>
                        </el-row>
                      </el-form-item>
                    </el-col>
                  </el-row>
                </div>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="零售总价">
                    {{ item.retailTotalPrice }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="套装折扣率">
                    {{ item.packageDiscountRate ? (item.packageDiscountRate * 100).toFixed(2) + '%' : '' }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="二手价控制">
                    {{ item.secondHandStatus }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="A价控制">
                    {{ item.aPriceStatus }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="单支核算">
                    {{ item.single1PriceStatus }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="二手单支核算">
                    {{ item.singlePriceStatus }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="顾客最低到手价">
                    {{ item.minPurchasePrice }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="直播价税后收入">
                    {{ item.liveStreamingRevenueAfterTax }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="最低价税后收入">
                    {{ item.lowestPostTaxIncome }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="直播价最终评定">
                    {{ item.liveFinalEvaluationResult }}
                  </el-form-item>
                </el-col>
                <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
                  <el-form-item label="最低价最终评定">
                    {{ item.lowestFinalEvaluationResult }}
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
            <el-form-item>
              <div class="footerBtn">
                <el-button type="primary" plain icon="Tickets" @click="handleSaveTime(1)"
                  v-hasPermi="['system:pricemechanismfillingmain:add']" :loading="loadingSave">暂存</el-button>
                <el-button type="primary" plain icon="Tickets" :disabled="isReport != 2" @click="handleSave(3)"
                  :loading="loading">提交审批</el-button>
                <el-button type="primary" plain icon="Tickets" @click="handleSave(2)"
                  :loading="loadingTime">测算</el-button>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </el-drawer>
    <activteDia v-model:activteVisable="activteVisable" :activityId="activityId" @changeData="changeData"
      :listInfo="listInfo"></activteDia>
  </div>
</template>

<script setup>
import { postPriceMechanismFillingMain, findCalData, getInfo, approvalSubmit } from "@/api/calculation/materialarchive/materialarchive.js";
import activteDia from "../components/activteDia.vue";

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()
const activities = defineModel('activities', { default: {}, type: Object })
const title = route.meta.title + '测算'
const loadingSave = ref(false)
const loading = ref(false)
const loadingTime = ref(false)
const validateNumber = (rule, value, callback) => {
  const reg = /^(?!0\d)\d+(\.\d{1,2})?$/;
  if (value === '' || value === null || value === undefined) {
    callback(new Error('该字段不能为空'));
  } else if (!reg.test(value)) {
    callback(new Error('请输入数字'));
  } else {
    callback();
  }
};
const validateIsTrue = (rule, value, callback) => {
  if (activities.value.formData.platformName == '天猫' || activities.value.formData.platformName == '小红书') {
    callback();
  } else {
    const index = Number(rule.field.split('.')[1])
    if (activities.value.tableData[index].pagePrice == value) {
      callback();
    } else {
      callback(new Error('与页面标价保持一致'));
    }
  }
}
const activteVisable = ref(false)
const isReport = ref(3)
const data = reactive({
  form: {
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
  },
  rules: {
    pagePrice: [
      { required: true, message: "请输入页面标价", trigger: "blur" },
      { validator: validateNumber, trigger: 'blur', message: "请输入数字且小数保留两位", }
    ],
    livePrice: [
      { required: true, message: "请输入直播价", trigger: "blur" },
      { validator: validateNumber, trigger: 'blur', message: "请输入数字且小数保留两位", },
      { validator: validateIsTrue, trigger: 'blur', message: "与页面标价保持一致", },
    ],
    activityStartTime: [
      { required: true, message: "请选择活动开始时间", trigger: "blur" }
    ],
    activityEndTime: [
      { required: true, message: "请选择活动结束时间", trigger: "blur" }
    ],
    // activityCrossStoreFull: [
    //   { required: true, message: "请输入跨店满减", trigger: "blur" },
    //   { validator: validateNumber, trigger: 'blur', message: "请输入数字且小数保留两位", }
    // ],
    // activityCrossStoreReduction: [
    //   { required: true, message: "请输入跨店满减", trigger: "blur" },
    //   { validator: validateNumber, trigger: 'blur', message: "请输入数字且小数保留两位", }
    // ],
    // activityCoupon: [
    //   { required: true, message: "请输入优惠券", trigger: "blur" },
    //   { validator: validateNumber, trigger: 'blur', message: "请输入数字且小数保留两位", }
    // ],
    // activityRedEnvelope: [
    //   { required: true, message: "请输入红包", trigger: "blur" },
    //   { validator: validateNumber, trigger: 'blur', message: "请输入数字且小数保留两位", }
    // ],
    has88vip: [
      { required: true, message: "请选择是否88vip", trigger: "change" }
    ]
  }
});
const { form, rules } = toRefs(data);
const activityId = ref()
const listInfo = ref()
const activityIndex = ref()

const size = computed(() => {
  const width = window.innerWidth
  if (width < 992) { // 平板
    return '100%'
  } else {
    return '60%' // 桌面
  }
});

function handleView (item, index) {
  activityId.value = item.id
  activteVisable.value = true
  activityIndex.value = index
  activities.value.tableData[index].isClick = true
  getInfo(activityId.value).then(res => {
    listInfo.value = res.data
    console.log(res.data);
  })
}

function handleSave (type) {
  proxy.$refs.userRef.validate(async valid => {
    activities.value.formData.mechanismType = route.meta.title == '达播' ? 0 : 1
    activities.value.tableData.forEach(res => res.type = activities.value.formData.platformName == "天猫" || activities.value.formData.platformName == "小红书" ? 0 : 1)
    if (valid) {
      if (type === 2) {
        let params = { ...activities.value.formData }
        params.activities = activities.value.tableData
        console.log(params, '测算');
        const priceNum = params.activities.every(item => {
          if (item.type == 0) {
            if (Number(item.livePrice) === Number(item.pagePrice)) {
              return true
            }
            const full = item.activityCrossStoreFull ? Number(item.activityCrossStoreFull) : 0
            const reduction = item.activityCrossStoreReduction ? Number(item.activityCrossStoreReduction) : 0
            const activityCoupon = item.activityCoupon ? Number(item.activityCoupon) : 0
            const redEnvelope = item.activityRedEnvelope ? Number(item.activityRedEnvelope) : 0
            const goldRecharge = item.activityShoppingGoldRecharge ? Number(item.activityShoppingGoldRecharge) : 0
            const goldEarned = item.activityShoppingGoldEarned ? Number(item.activityShoppingGoldEarned) : 0
            return full !== 0 || reduction !== 0 || activityCoupon !== 0 || redEnvelope !== 0 || goldRecharge !== 0 || goldEarned !== 0;
          }
          return true;
        })
        if (!priceNum) {
          proxy.$modal.msgError("页面价格不一致，请先填写活动详情");
          return false;
        }
        loadingTime.value = true
        findCalData(params).then(response => {
          if (response.code === 200) {
            const responseDataMap = response.data.reduce((map, item) => {
              map[item.id] = item;
              return map;
            }, {});
            activities.value.tableData.forEach(tableItem => {
              const responseItem = responseDataMap[tableItem.id];
              if (responseItem) {
                // 确保字段名称与实际数据一致，以下字段名需根据实际情况调整
                tableItem.packageDiscountRate = responseItem.packageDiscountRate;
                tableItem.minPurchasePrice = responseItem.minPurchasePrice;
                tableItem.liveFinalEvaluationResult = responseItem.liveFinalEvaluationResult;
                tableItem.liveStreamingRevenueAfterTax = responseItem.liveStreamingRevenueAfterTax;
                tableItem.lowestPostTaxIncome = responseItem.lowestPostTaxIncome;
                tableItem.lowestFinalEvaluationResult = responseItem.lowestFinalEvaluationResult;
                tableItem.def1 = responseItem.def1;
                tableItem.def2 = responseItem.def2;
                tableItem.def4 = responseItem.def4;
                tableItem.def5 = responseItem.def5;
                tableItem.secondHandStatus = responseItem.secondHandStatus;
                tableItem.aPriceStatus = responseItem.aPriceStatus;
                tableItem.singlePriceStatus = responseItem.singlePriceStatus;
                tableItem.single1PriceStatus = responseItem.single1PriceStatus;
              }
            });
            proxy.$modal.msgSuccess("操作成功");
            loadingTime.value = false
            isReport.value = 2
          } else {
            loadingTime.value = false
          }
        })
          .catch(error => {
            loadingTime.value = false;
          });
      }

      if (type === 3) {
        loading.value = true
        let params = { ...activities.value.formData }
        params.activities = activities.value.tableData
        params.mechanismStatus = 2
        console.log(params, '审批');
        const isTrue = params.activities.every(res => {
          const minPurchasePrice = res.minPurchasePrice ? Number(res.minPurchasePrice) : 0
          const packageDiscountRate = res.packageDiscountRate ? Number(res.packageDiscountRate) : 0
          const def1 = res.def1 ? Number(res.def1) : 0
          const def2 = res.def2 ? Number(res.def2) : 0
          if (minPurchasePrice <= 0 && packageDiscountRate <= 0 && def1 <= 0 && def2 <= 0) {
            return true
          } else {
            return false
          }
        })
        if (isTrue) {
          proxy.$modal.msgError("请检查机制数据，存在不合理数据");
          loading.value = false
          isReport.value = 1
          return false
        }
        approvalSubmit(params).then(response => {
          proxy.$modal.msgSuccess("操作成功");
          loading.value = false
          router.push('/priceCalculation/liveBroadcast?activeName=' + activities.value.formData.mechanismType)
          if (response.data.id && response.data) {
            activities.value.formData = response.data
            response.data.activities.forEach(res => res.activityType = String(res.activityType))
            activities.value.tableData = response.data.activities
          }
        })
          .catch(error => {
            loading.value = false;
          });
      }
    }
  });
}
function changeData (val) {
  activities.value.tableData.forEach(res => {
    if (res.id === val.activityId) {
      res.activityCrossStoreFull = val.activityCrossStoreFull
      res.activityCrossStoreReduction = val.activityCrossStoreReduction
      res.activityCoupon = val.activityCoupon
      res.activityRedEnvelope = val.activityRedEnvelope
      // res.has88vip = val.has88vip
      res.activityShoppingGoldRecharge = val.activityShoppingGoldRecharge
      res.activityShoppingGoldEarned = val.activityShoppingGoldEarned
      res.isClick = true
    }
  })
  activteVisable.value = false;
}
function handeleTime (val, index) {
  activities.value.tableData[index].activityStartTime = val[0]
  activities.value.tableData[index].activityEndTime = val[1]
}
function handleSaveTime (type) {
  loadingSave.value = true
  if (type === 1) {
    activities.value.formData.mechanismType = route.meta.title == '达播' ? 0 : 1
    activities.value.tableData.forEach(res => res.type = activities.value.formData.platformName == "天猫" || activities.value.formData.platformName == "小红书" ? 0 : 1)
    let params = { ...activities.value.formData }
    params.activities = activities.value.tableData
    params.mechanismStatus = params.id ? params.mechanismStatus : 0
    console.log(params, '暂存');
    postPriceMechanismFillingMain(params).then(response => {
      proxy.$modal.msgSuccess("操作成功");
      loadingSave.value = false
      router.push('/priceCalculation/liveBroadcast?activeName=' + activities.value.formData.mechanismType)
      if (response.data?.id && response.data) {
        activities.value.formData = response.data
        response.data.activities.forEach(res => res.activityType = String(res.activityType))
        activities.value.tableData = response.data.activities
      }
    })
      .catch(error => {
        loadingSave.value = false;
      });
  }
}

function handleClose () {
  isReport.value = 1
}

</script>

<style scoped lang="scss">
.drawerBox {
  position: relative;
  height: 100%;
  overflow-y: auto;
  padding-bottom: 50px;
}

.footerBtn {
  position: fixed;
  bottom: 20px;
  right: 40px;
}

.shopbox {
  margin: 20px;
  padding: 20px;
  background-color: #f9f9f9;
}
</style>
