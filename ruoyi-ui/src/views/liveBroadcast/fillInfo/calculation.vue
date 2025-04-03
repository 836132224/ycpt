<template>
  <div>
    <el-drawer v-model="activities.dialogVisible" :title="title" direction="rtl" size="60%" destroy-on-close>
      <div class="drawerBox">
        <div style="min-height: 60vh;margin-bottom: 20px;width: 100%;">
          <el-form ref="userRef" :model="activities" :rules="rules" label-width="96px">
            <div class="shopbox" v-for="(item, index) in activities.tableData" :key="index">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-form-item label="机制名称" style="width: 100%;">
                    {{ item.activityName }}
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="页面标价" :prop="`tableData.${index}.pagePrice`" :rules="rules.pagePrice">
                    <el-input v-model="item.pagePrice" maxlength="30" />
                  </el-form-item>
                </el-col>
                <el-col :span="6">

                  <el-form-item label="机制直播价" :prop="`tableData.${index}.livePrice`" :rules="rules.livePrice">
                    <el-input v-model="item.livePrice" />
                  </el-form-item>
                </el-col>

                <el-col :span="6">
                  <el-form-item label="机制有效期">
                    <el-radio-group v-model="item.activityType" class="ml-4">
                      <el-radio value="0">永久</el-radio>
                      <el-radio value="1">选择日期</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
                <el-col :span="6">

                  <el-form-item label="机制开始时期" v-if="item.activityType != 1"
                    :prop="`tableData.${index}.activityStartTime`" :rules="rules.activityStartTime">
                    <el-date-picker v-model="item.activityStartTime" type="datetime" placeholder="机制有效期"
                      value-format="YYYY-MM-DD HH:mm:ss" />
                  </el-form-item>
                  <el-form-item label="机制(开始|结束)" v-if="item.activityType == 1"
                    :prop="`tableData.${index}.activityEndTime`" :rules="rules.activityEndTime">
                    <el-date-picker v-model="item.activityTime" type="datetimerange" range-separator="To"
                      start-placeholder="开始日期" end-placeholder="结束日期" @change="handeleTime(item.activityTime, index)"
                      value-format="YYYY-MM-DD HH:mm:ss" />
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="活动详情">
                    <el-button @click="handleView(item, index)">查看</el-button>
                  </el-form-item>
                </el-col>
                <div v-if="item.isClick">
                  <el-row :gutter="20">
                    <el-col :span="6">
                      <el-form-item label="跨店满减">
                        <el-row :gutter="10">
                          <el-col :span="12" style="display: flex;align-content: center;">满：<el-input
                              v-model.number="item.activityCrossStoreFull" /></el-col>
                          <el-col :span="12" style="display: flex;align-content: center;">减：<el-input
                              v-model.number="item.activityCrossStoreReduction" /></el-col>
                        </el-row>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="优惠券">
                        <el-input v-model.number="item.activityCoupon">
                        </el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="红包">
                        <el-input v-model.number="item.activityRedEnvelope">
                        </el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="88vip">
                        <el-radio-group v-model="item.has88vip" class="ml-4">
                          <el-radio value="0">是</el-radio>
                          <el-radio value="1">否</el-radio>
                        </el-radio-group>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="购物金">
                        <el-row :gutter="10">
                          <el-col :span="12" style="display: flex;align-content: center;">充： <el-input
                              v-model.number="item.activityShoppingGoldRecharge" maxlength="50" /></el-col>
                          <el-col :span="12" style="display: flex;align-content: center;">得： <el-input
                              v-model.number="item.activityShoppingGoldEarned" maxlength="50" /></el-col>
                        </el-row>
                      </el-form-item>
                    </el-col>
                  </el-row>
                </div>
                <el-col :span="6">
                  <el-form-item label="零售总价">
                    {{ item.retailTotalPrice }}
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="套装折扣率">
                    {{ item.packageDiscountRate }}
                  </el-form-item>
                </el-col>

                <el-col :span="6">
                  <el-form-item label="顾客最低到手价">
                    {{ item.minPurchasePrice }}
                  </el-form-item>
                </el-col>

                <el-col :span="6">
                  <el-form-item label="直播价税后收入">
                    {{ item.liveStreamingRevenueAfterTax }}
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="最低价税后收入">
                    {{ item.lowestPostTaxIncome }}
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="直播价最终评定结果">
                    {{ item.liveFinalEvaluationResult }}
                  </el-form-item>
                </el-col>
                <el-col :span="6">
                  <el-form-item label="最低价最终评定结果">
                    {{ item.lowestFinalEvaluationResult }}
                  </el-form-item>
                </el-col>

              </el-row>
            </div>
            <el-form-item>
              <div class="footerBtn">
                <el-button type="primary" plain icon="Tickets" @click="handleSave(1)">保存</el-button>
                <el-button type="primary" plain icon="Tickets" :disabled="isReport"
                  @click="handleSave(3)">提交审批</el-button>
                <el-button type="primary" plain icon="Tickets" @click="handleSave(2)">测算</el-button>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { postPriceMechanismFillingMain } from "@/api/calculation/materialarchive/materialarchive.js";
const { proxy } = getCurrentInstance()
const route = useRoute()
const activities = defineModel('activities', { default: {}, type: Object })
const title = route.meta.title + '测算'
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

const isReport = ref(false)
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
      { validator: validateNumber, trigger: 'blur', message: "请输入数字且小数保留两位", }
    ],
    activityStartTime: [
      { required: true, message: "请选择活动开始时间", trigger: "blur" }
    ],
    activityEndTime: [
      { required: true, message: "请选择活动结束时间", trigger: "blur" }
    ],
  }
});
const { form, rules } = toRefs(data);

function handleView (item, index) {
  activities.value.tableData[index].isClick = !activities.value.tableData[index].isClick
}
function handleSave (type) {
  console.log(activities.value.formData);
  activities.value.formData.mechanismType = route.meta.title == '达播' ? 0 : 1
  let params = Object.assign({}, activities.value.formData)
  params.activities = activities.value.tableData
  postPriceMechanismFillingMain(params).then(response => {
    proxy.$modal.msgSuccess("保存成功");
  })
  // try {
  //   proxy.$refs.userRef.validate(valid => {
  //     if (valid) {
  //       // updateUserProfile(form.value).then(response => {
  //       //   proxy.$modal.msgSuccess("修改成功");
  //       //   props.user.phonenumber = form.value.phonenumber;
  //       //   props.user.email = form.value.email;
  //       // });
  //       isReport.value = false
  //     }
  //   });
  // } catch (error) {
  //   console.log(error);
  // }
}
function handeleTime (val, index) {
  activities.value.tableData[index].activityStartTime = val[0]
  activities.value.tableData[index].activityEndTime = val[1]
}
</script>

<style scoped lang="scss">
.drawerBox {
  position: relative;
  height: 90vh;
  overflow-y: auto;
  padding-bottom: 50px;

  .footerBtn {
    position: fixed;
    bottom: 20px;
    right: 40px;
  }
}

.shopbox {
  margin: 20px;
  padding: 20px;
  background-color: #f9f9f9;
}
</style>
