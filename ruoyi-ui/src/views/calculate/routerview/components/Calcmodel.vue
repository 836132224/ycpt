<template>
  <teleport to="body">
    <div class="drawerbox">
      <el-drawer v-model="drawer" title="达播测算">
        <div v-loading='loading'>
          <el-form :inline="true" ref="form" :model="calculatedata.dabo_mechanism_info" class="demo-form-inline"
            label-position="left" label-width="110px">

            <div v-for="(item, index) in calculatedata.dabo_mechanism_info" :key="index" class="calcmain">
              <el-form-item label="机制名称">
                <div class="wid">
                  <span style="color: #7092b5;"> {{ item.mechanism_name }}</span>

                </div>

              </el-form-item>


              <el-form-item label="页面标价" :prop="index + '.page_price'" :rules="[
                {
                  required: true,
                  message: '请填写页面标价',
                  trigger: 'blur',
                },
              ]">
                <el-input v-model="item.page_price" @change="disabledtrue" :formatter="(value) =>
                  `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
                  " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')" clearable style="width: 240px;" />
              </el-form-item>

              <el-form-item label="机制直播价" :prop="index + '.customer_on_hand_price'" :rules="[
                {
                  required: true,
                  message: '请填写机制直播价',
                  trigger: 'blur',
                },
              ]">
                <el-input v-model="item.customer_on_hand_price" @change="disabledtrue" :formatter="(value) =>
                  `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
                  " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')" clearable style="width: 240px;" />
              </el-form-item>
              <el-form-item label="机制有效期">
                <el-radio-group fill="#7092b5" v-model="item.iflig" style="width: 240px;" @change="disabledtrue">
                  <el-radio label="永久">永久</el-radio>
                  <el-radio label="选择日期">选择日期</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="机制开始时期" v-if="item.iflig == '永久'" :prop="'' + index + '.mechanism_validitys'" :rules="[
                {
                  required: true,
                  message: '请选择机制有效期',
                  trigger: 'blur',
                },
              ]">
                <el-date-picker v-model="item.mechanism_validitys" @change="disabledtrue" type="date"
                  placeholder="机制有效期" value-format="YYYY-MM-DD" style="width: 240px;" />

              </el-form-item>
              <el-form-item label="机制 (开始|结束)" :prop="'' + index + '.mechanism_validitya'" v-if="item.iflig == '选择日期'"
                :rules="[
                  {
                    required: true,
                    message: '请选择机制有效期',
                    trigger: 'blur',
                  },
                ]">

                <el-date-picker style="width: 240px;" v-model="item.mechanism_validitya" @change="disabledtrue"
                  type="daterange" range-separator="To" start-placeholder="开始日期" end-placeholder="结束日期"
                  value-format="YYYY-MM-DD" />
              </el-form-item>


              <el-form-item label="活动详情" v-if="item.mechanism_participation_activities && Object.values(item.mechanism_participation_activities).some(value =>
                Array.isArray(value) && value.length > 0
              )">
                <span style="width: 260px;">
                  <el-button @click="() => {
                    item.show = !item.show

                  }">查看</el-button></span>
              </el-form-item>


              <div style="margin-top: 20px">
                <el-collapse-transition>
                  <div v-show="item.show" style="display: flex; flex-wrap: wrap">
                    <div v-for="(items, indexs) in item.mechanism_participation_activities?.mj_activities" :key="indexs"
                      class="as">
                      <span style="width:70px;"> {{ items.activity_name }}:</span>
                      <el-form-item label="满:" label-width="35"
                        :prop="index + '.mechanism_participation_activities.mj_activities[' + indexs + '].full'"
                        :rules="{ required: items.reduce, message: '请输入金额', trigger: 'blur' }">
                        <el-input v-model.number="items.full" @change="disabledtrue" :parser="parseCurrency"
                          style="width: 80px;" />
                      </el-form-item>
                      <el-form-item label="减:" label-width="35"
                        :prop="index + '.mechanism_participation_activities.mj_activities[' + indexs + '].reduce'"
                        :rules="getObtainRulesl(indexs, items.full)">
                        <el-input v-model.number="items.reduce" @change="disabledtrue" :parser="parseCurrency"
                          style="width: 80px;" />
                      </el-form-item>
                    </div>

                    <el-form-item v-for="(items, index) in item.mechanism_participation_activities?.yhj_activities"
                      :key="index" :label="items.activity_name + ':'" label-width="80">

                      <el-input v-model.number="items.money" style="width: 200px" @change="disabledtrue" clearable
                        :formatter="(value) =>
                          `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
                          " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')" />
                    </el-form-item>

                    <el-form-item v-for="(items, index) in item.mechanism_participation_activities?.hb_activities"
                      :key="index" :label="items.activity_name + ':'" label-width="80">
                      <el-input v-model.number="items.hb_money" style="width: 200px" @change="disabledtrue" clearable
                        :formatter="(value) =>
                          `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
                          " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')" />
                    </el-form-item>

                    <el-form-item v-for="(items, index) in item.mechanism_participation_activities?.zk_activities"
                      :key="index" :label="items.activity_name + ':'" label-width="80">
                      <el-radio-group v-model="items.discount_selection" @change="disabledtrue" style="width: 200px;">
                        <el-radio :label="true">是</el-radio>
                        <el-radio :label="false">否</el-radio>
                      </el-radio-group>
                    </el-form-item>


                    <!-- <el-form-item v-for="(items,index) in item.mechanism_participation_activities.cd_activities" :key="index" :label="items.activity_name+':'" label-width="80" >
          <div style="width: 200px;">
            充 <el-input v-model.number="items.recharge"  :formatter="(value) =>
          `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
        " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')"  clearable    style="width: 80px;" />
                     得  <el-input v-model.number="items.obtain"  :formatter="(value) =>
          `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
        " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')"  clearable    style="width: 80px;" />

          </div>
        </el-form-item> -->

                    <div v-for="(items, indexs) in item.mechanism_participation_activities?.cd_activities" :key="indexs"
                      class="as">
                      <span style="width:70px;"> {{ items.activity_name }}:</span>
                      <el-form-item label="充:" label-width="35"
                        :prop="index + '.mechanism_participation_activities.cd_activities[' + indexs + '].recharge'"
                        :rules="{ required: items.obtain, message: '请输入金额', trigger: 'blur' }">
                        <el-input v-model.number="items.recharge" @change="disabledtrue" :parser="parseCurrency"
                          style="width: 80px;" />
                      </el-form-item>
                      <el-form-item label="得:" label-width="35"
                        :prop="index + '.mechanism_participation_activities.cd_activities[' + indexs + '].obtain'"
                        :rules="getObtainRules(indexs, items.recharge)">
                        <el-input v-model.number="items.obtain" @change="disabledtrue" :parser="parseCurrency"
                          style="width: 80px;" />
                      </el-form-item>
                    </div>



                  </div>
                </el-collapse-transition>
              </div>






              <el-form-item label="零售总价">
                <div class="wid">
                  {{ item.total_retail_price }}

                </div>
              </el-form-item>
              <el-form-item label="套装折扣率">
                <div class="wid">
                  {{ item.calcresult?.set_discount_rate }}
                </div>
              </el-form-item>
              <el-form-item label="顾客最低到手价">
                <div class="wid">
                  {{ item.calcresult?.lowest_price }}
                </div>
              </el-form-item>

              <el-form-item label="直播价税后收入">
                <div class="wid">
                  {{ item.calcresult?.hand_price_after_tax_total_income }}
                </div>
              </el-form-item>

              <el-form-item label="最低价税后收入">
                <div class="wid">
                  {{ item.calcresult?.lowest_price_after_tax_total_income }}
                </div>
              </el-form-item>
              <el-form-item label="直播价最终评定结果">
                <div class="wid">
                  {{ item.calcresult?.hand_price_rating_result }}
                </div>
              </el-form-item>


              <el-form-item label="最低价最终评定结果">
                <div class="wid">
                  {{ item.calcresult?.lowest_price_rating_result }}
                </div>
              </el-form-item>




            </div>
          </el-form>
          <div class='calcbox'>
            <el-button color="#000" icon="Promotion" @click="tjadd" :disabled="disabled">提交审批</el-button>
            <el-button color="#000" icon="Tickets" @click="calcfn">测算</el-button>
          </div>
        </div>
      </el-drawer>
    </div>
  </teleport>
</template>

<script setup>
import { ref, watch } from 'vue'
import { getAcion, postAcion } from "@/api/api"
import calculate from '@/store/calculate.js'
import { useRouter } from "vue-router"
const Router = useRouter()
const store = calculate()
const drawer = ref(false)
const form = ref(null)
const calculatedata = ref()
const disabled = ref(true)
const loading = ref(false)
const getdata = (bol) => {

  if (bol) {

    let data = {
      name: calculatedata.value.name,
      phone: calculatedata.value.phone,
      brand: calculatedata.value.brand,
      remark: calculatedata.value.remark,
      Platform_id: calculatedata.value.Platform_id,
      influencer_name: calculatedata.value.influencer_name,
      Cooperation_Frequency_id: calculatedata.value.Cooperation_Frequency_id,
      Discount_Methods_id: calculatedata.value.Discount_Methods_id,
      pit_cost: calculatedata.value.pit_cost,
      live_time: calculatedata.value.live_time,
      commission_rate: calculatedata.value.commission_rate,
      Expert_Grade_id: calculatedata.value.Expert_Grade_id,
      pit_production_estimation: calculatedata.value.pit_production_estimation,
      live_broadcast: calculatedata.value.live_broadcast,
      roi: calculatedata.value.roi,
      Promotion_Level_id: calculatedata.value.Promotion_Level_id,
    }
    data.dabo_mechanism_info = calculatedata.value.dabo_mechanism_info.map((item) => {
      if (item.iflig == '永久') {
        return {
          id: item.id,
          dabo_product_info: item.ProductIn,
          mechanism_name: item.mechanism_name,
          customer_on_hand_price: item.customer_on_hand_price,
          page_price: item.page_price,
          start_mechanism_validity: item.mechanism_validitys,
          end_mechanism_validity: "9999-09-09",
          mechanism_participation_activities: item.mechanism_participation_activities,
          ...item.calcresult

        }
      } else {
        return {
          id: item.id,
          dabo_product_info: item.ProductIn,
          mechanism_name: item.mechanism_name,
          customer_on_hand_price: item.customer_on_hand_price,
          page_price: item.page_price,
          start_mechanism_validity: item.mechanism_validitya[0],
          nd_mechanism_validity: item.mechanism_validitya[1],
          mechanism_participation_activities: item.mechanism_participation_activities,
          ...item.calcresult
        }
      }
    })
    return data
  }


  let data = {
    name: calculatedata.value.name,
    phone: calculatedata.value.phone,
    brand: calculatedata.value.brand,
    remark: calculatedata.value.remark,
    Platform_id: calculatedata.value.Platform_id,
    influencer_name: calculatedata.value.influencer_name,
    Cooperation_Frequency_id: calculatedata.value.Cooperation_Frequency_id,
    Discount_Methods_id: calculatedata.value.Discount_Methods_id,
    pit_cost: calculatedata.value.pit_cost,
    live_time: calculatedata.value.live_time,
    commission_rate: calculatedata.value.commission_rate,
    Expert_Grade_id: calculatedata.value.Expert_Grade_id,
    pit_production_estimation: calculatedata.value.pit_production_estimation,
    live_broadcast: calculatedata.value.live_broadcast,
    roi: calculatedata.value.roi,
    Promotion_Level_id: calculatedata.value.Promotion_Level_id,
  }
  data.dabo_mechanism_info = calculatedata.value.dabo_mechanism_info.map((item) => {
    if (item.iflig == '永久') {
      return {
        id: item.id,
        dabo_product_info: item.ProductIn,
        mechanism_name: item.mechanism_name,
        customer_on_hand_price: item.customer_on_hand_price,
        page_price: item.page_price,
        start_mechanism_validity: item.mechanism_validitys,
        end_mechanism_validity: "9999-09-09",
        mechanism_participation_activities: item.mechanism_participation_activities,
      }
    } else {
      return {
        id: item.id,
        dabo_product_info: item.ProductIn,
        mechanism_name: item.mechanism_name,
        customer_on_hand_price: item.customer_on_hand_price,
        page_price: item.page_price,
        start_mechanism_validity: item.mechanism_validitya[0],
        nd_mechanism_validity: item.mechanism_validitya[1],
        mechanism_participation_activities: item.mechanism_participation_activities,

      }
    }
  })

  return data
}
const calcfn = () => {
  form.value.validate(async (valid) => {
    if (valid) {
      //数据整合
      let data = getdata()

      //数据校验---------------------------------------------------
      let obj = data.dabo_mechanism_info.find((item) => {
        return item.page_price != item.customer_on_hand_price
          && !item.mechanism_participation_activities.cd_activities.find((item) => item.recharge && item.obtain)
          && !item.mechanism_participation_activities.yhj_activities.find((item) => item.money)
          && !item.mechanism_participation_activities.mj_activities.find((item) => item.full && item.reduce)
          && !item.mechanism_participation_activities.zk_activities.find((item) => item.discount_selection)
          && !item.mechanism_participation_activities.hb_activities.find((item) => item.hb_money)
      })
      if (obj) {
        let index = calculatedata.value.dabo_mechanism_info.findIndex((item) => item.id == obj.id)
        calculatedata.value.dabo_mechanism_info[index].show = true
        ElMessage({
          message: `机制名称为${obj.mechanism_name} 页面价和顾客到手价不符合，并没有参加任何活动，请检查`,
          type: 'warning',
          offset: 250
        })
        return
      }
      //调用的计算接口
      loading.value = true
      try {
        let res = await Promise.all(data.dabo_mechanism_info.map(async (item) => {
          item.Promotion_Level_id = data.Promotion_Level_id
          let rec = await postAcion("/calculation/dabo_calculation/", item)
          if (rec.code == 200) {
            item.calcresult = rec.result
            return item
          } else {
            ElMessage({
              message: rec.message,
              type: 'warning',
              offset: 250
            })
            return
          }
        }))
        const flg = res.every((value) => {
          return value
        })
        if (flg) {
          disabled.value = false
          res.forEach((item) => {
            let index = calculatedata.value.dabo_mechanism_info.findIndex((items) => items.id == item.id)
            if (index != -1) {
              calculatedata.value.dabo_mechanism_info[index].calcresult = item.calcresult
            }
          })
        } else {
          disabled.value = true
          res.forEach((item, index) => {
            calculatedata.value.dabo_mechanism_info[index].calcresult = {}
          })
        }
      } finally {
        loading.value = false
      }
    } else {

    }
  });
}
const tjadd = () => {
  form.value.validate(async (valid) => {
    if (valid) {
      store.loading = true
      loading.value = true
      let data = getdata(1)
      try {
        let res = await postAcion("/calculation/dabo_approve/", data)
        if (res.code == 200) {
          ElMessage({
            message: res.message,
            type: 'success',
            offset: 250
          })
          let Tiem = setTimeout(() => {
            store.loading = false
            loading.value = false
            Router.go(0)
            window.sessionStorage.removeItem("calculatedata")
            clearTimeout(Tiem)
          }, 1000)

        } else {
          ElMessageBox.alert(res.message, '提示', {
            confirmButtonText: '确定',
            callback: (action) => {


            },
          })
          store.loading = false
          loading.value = false
        }
      } finally {
      }
    }
  })
}
const getactivity_type = async () => {
  loading.value = true
  try {
    let res = await postAcion(`/calculation/activity_type/`, {
      Platform_id: calculatedata.value.Platform_id
    })
    if (res.code == 200) {

      calculatedata.value.dabo_mechanism_info.forEach((item) => {
        item.mechanism_participation_activities = JSON.parse(JSON.stringify({
          mj_activities: res.result.filter((item) => item.activity_fill_id == 1),
          yhj_activities: res.result.filter((item) => item.activity_fill_id == 2),
          hb_activities: res.result.filter((item) => item.activity_fill_id == 5),
          zk_activities: res.result.filter((items) => {
            items.discount_selection = false
            return items.activity_fill_id == 3
          }),
          cd_activities: res.result.filter((item) => item.activity_fill_id == 4),
        }))
      })

    }
  } finally {
    loading.value = false
  }

}
const validateObtainGreaterThanRecharge = (rule, value, recharge) => {
  if (parseFloat(value) <= recharge) {
    return Promise.reject('得的数额必须大于充的数额');
  } else {
    return Promise.resolve();
  }
};
const getObtainRules = (indexs, recharge) => {
  return [
    {
      required: parseFloat(recharge) > 0,
      message: '充项已填，则此项必填',
      trigger: 'blur'
    },
    {
      validator: (rule, value) => validateObtainGreaterThanRecharge(rule, value, parseFloat(recharge)),
      trigger: 'blur'
    }
  ];
};
const validateObtainGreaterThanRecharges = (rule, value, full) => {
  if (parseFloat(value) >= full) {
    return Promise.reject('减的数额不可大于满');
  } else {
    return Promise.resolve();
  }
}
const getObtainRulesl = (indexs, full) => {
  return [
    {
      required: parseFloat(full) > 0,
      message: '充项已填，则此项必填',
      trigger: 'blur'
    },
    {
      validator: (rule, value) => validateObtainGreaterThanRecharges(rule, value, parseFloat(full)),
      trigger: 'blur'
    }
  ];
}
const disabledtrue = () => {
  disabled.value = true
}
const open = async () => {

  disabled.value = true
  drawer.value = true
  calculatedata.value = JSON.parse(window.sessionStorage.getItem("calculatedata"))
  calculatedata.value.dabo_mechanism_info.forEach((item) => {
    item.iflig ? item.iflig = item.iflig : item.iflig = "永久"
    item.show ? item.show = item.show : item.show = false
    item.total_retail_price = item.ProductIn.reduce((accumulator, currentValue) => {
      return accumulator += (currentValue.retail_price * currentValue.goods_qty)
    }, 0).toFixed(2)
    delete item.calcresult
  })
  await getactivity_type()
}
//监听数据源做缓存
watch(
  calculatedata,
  (newVal, oldVal) => {
    window.sessionStorage.setItem("calculatedata", JSON.stringify(newVal));

  },
  { deep: true }
);
defineExpose({
  open,
});
</script>
<style lang="scss" scoped>
.as {

  font-size: 14px !important;
  display: flex;
  align-items: baseline;

}

::v-deep .el-drawer__title {
  font-size: 18px !important;
}

.wid {
  width: 240px;
}

.calcbox {
  text-align: right;
  padding: 25px;
  position: sticky;
  bottom: 0;
  left: 0;
}

.calcmain {
  width: 100%;
  display: flex;
  flex-wrap: wrap;
  margin-top: 20px;
  background: #f9f9f9;
  padding: 10px;
}

/* 适配PC设备的媒体查询 */
@media (min-width: 600px) {
  ::v-deep .el-drawer {
    width: 70% !important;
    font-size: 18px !important;
  }
}

/* 适配移动设备的媒体查询 */
@media (max-width: 600px) {
  ::v-deep .el-drawer {
    width: 100% !important;
  }

  ::v-deep .el-drawer__header {
    padding-top: 100px;
    font-size: 18px !important;
  }

  .calcmain {
    padding: 0;
  }
}
</style>