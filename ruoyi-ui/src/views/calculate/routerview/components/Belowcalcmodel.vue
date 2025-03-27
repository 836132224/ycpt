<template>
  <teleport to="body">
    <div class="drawerbox">
      <el-drawer v-model="drawer" title="线下测算">
        <div v-loading='loading'>
          <el-form :inline="true" ref="form" :model="calculatedata.dabo_mechanism_info" class="demo-form-inline"
            label-position="left" label-width="110px">
            <div v-for="(item, index) in calculatedata.dabo_mechanism_info" :key="index" class="calcmain">
              <el-form-item label="机制名称">
                <div class="wid">
                  <span style="color: #7092b5;"> {{ item.mechanism_name }}</span>

                </div>

              </el-form-item>
              <el-form-item label="渠道供货价" :prop="index + '.channel_supply_price'" :rules="[
                {
                  required: true,
                  message: '请填写渠道供货价',
                  trigger: 'blur',
                },
              ]">
                <el-input v-model.number="item.channel_supply_price" @change="disabledtrue" :formatter="(value) =>
                  `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
                  " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')" clearable style="width: 240px;" />
              </el-form-item>
              <el-form-item label="产品控价" :prop="index + '.product_price_control'" :rules="[
                {
                  required: true,
                  message: '请填写产品控价',
                  trigger: 'blur',
                },
              ]">
                <el-input v-model.number="item.product_price_control" @change="disabledtrue" :formatter="(value) =>
                  `￥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
                  " :parser="(value) => value.replace(/\￥\s?|(,*)/g, '')" clearable style="width: 240px;" />
              </el-form-item>
              <el-form-item label="毛利率(%)" :prop="index + '.channel_gross_profit_margin'" :rules="[
                {
                  required: true,
                  message: '请填写毛利率(%)',
                  trigger: 'blur',
                },

              ]">
                <el-input v-model.number="item.channel_gross_profit_margin" clearable style="width: 240px;" />
              </el-form-item>

              <el-form-item label="零售总价">
                <div class="wid">
                  {{ item.total_retail_price }}
                </div>
              </el-form-item>
              <el-form-item label="套装折扣率">
                <div class="wid">
                  {{ item.set_discount_rate }}
                </div>
              </el-form-item>
              <el-form-item label="税后收入">
                <div class="wid">
                  {{ item.total_after_tax_income }}
                </div>
              </el-form-item>
              <el-form-item label="最终评定结果">
                <div class="wid">
                  {{ item.rating_result }}
                </div>
              </el-form-item>
              <el-form-item label="终端售价测算值">
                <div class="wid">
                  {{ item.terminal_selling_price }}
                </div>
              </el-form-item>
              <el-form-item label="终端售价是否高于控价">
                <div class="wid">
                  {{ item.price_control_risk ? "是" : "否" }}
                </div>
              </el-form-item>
            </div>
          </el-form>
          <div class='calcbox'>

            <el-button color="#000" icon="Tickets" @click="calcfn">测算</el-button>
          </div>
        </div>
      </el-drawer>
    </div>
  </teleport>
</template>

<script setup>
import { ref } from "vue"
import { postAcion } from "@/api/api"
import usemyuser from "@/hooks/usemyuser"
const calculatedata = ref()
const drawer = ref(false)
const form = ref(null)
const loading = ref(false)
const calcfn = () => {
  form.value.validate(async (valid) => {

    let dabo_mechanism_info = JSON.parse(JSON.stringify(calculatedata.value.dabo_mechanism_info))
    loading.value = true
    try {
      let res = await Promise.all(dabo_mechanism_info.map(async (item) => {
        item.name = usemyuser().name
        item.phone = usemyuser().phone
        item.Promotion_Level_id = calculatedata.value.Promotion_Level_id
        item.product_info = item.ProductIn
        item.channel_gross_profit_margin = item.channel_gross_profit_margin / 100
        let resa = await postAcion('/calculation/xianxia_calculation/', item)
        if (resa.code == 200) {
          item.set_discount_rate = resa.result.set_discount_rate
          item.price_control_risk = resa.result.price_control_risk
          item.rating_result = resa.result.rating_result
          item.total_after_tax_income = resa.result.total_after_tax_income
          item.terminal_selling_price = resa.result.terminal_selling_price
          item.total_retail_price = resa.result.total_retail_price

          item.channel_gross_profit_margin = item.channel_gross_profit_margin * 100
          return item
        } else {
          ElMessage({
            message: resa.message,
            type: 'warning',
            offset: 250
          })
          return
        }
      }))
      res.forEach((item) => {
        let index = calculatedata.value.dabo_mechanism_info.findIndex((items) => items.id == item?.id)
        if (index != -1) {
          calculatedata.value.dabo_mechanism_info[index] = item
        }
      })
    } finally {
      loading.value = false
    }





  })
}




const open = () => {
  drawer.value = true
  calculatedata.value = JSON.parse(window.sessionStorage.getItem("calculatedata"))
  calculatedata.value.dabo_mechanism_info.forEach((item) => {
    item.total_retail_price = item.ProductIn.reduce((accumulator, currentValue) => {
      return accumulator += (currentValue.retail_price * currentValue.goods_qty)
    }, 0).toFixed(2)
  })
}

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