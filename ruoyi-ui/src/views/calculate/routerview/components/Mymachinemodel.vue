<template>
  <teleport to="body" v-loading='loading'>
    <el-dialog v-model="dialogFormVisible" title="详情" width="95vw">

      <!-- 自播查看机制弹出 -->


      <el-table border stripe :data="data" style="width: 100%;   backgroundcolor: #fff" height="460" :header-cell-style="{
        fontSize: '15px',
        backgroundColor: '#eceef1',
        color: '#4682B4',
        borderRight: 'solid .5px #ccc',
      }" @row-click="handleSelectionChanges" :row-key="(row) => row.Mechanism_id" ref="table">
        <el-table-column type="expand">
          <template #default="scope">
            <div style="background-color: #f7f6f6 !important">
              <div class="tableexpand">
                <el-table :data="scope.row.product_info" style="font-size: 12px" class="expandtable"
                  :row-key="(row) => row.goods_no" :header-cell-style="{
                    fontSize: '13px',
                    color: 'rgba(9.9.9.9)',
                  }">
                  <el-table-column prop="" label="" width="50" show-overflow-tooltip />
                  <el-table-column property="goods_no" label="货品编号" width="120" show-overflow-tooltip />
                  <el-table-column property="goods_name" label="货品名称" show-overflow-tooltip />
                  <el-table-column property="specs" label="规格" show-overflow-tooltip />
                  <el-table-column property="retail_price" width="100" label="价格" show-overflow-tooltip />
                  <el-table-column property="goods_qty" label="数量" align="center" width="180">
                    <template #default="{ row }">
                      {{ row.goods_qty }}

                    </template>
                  </el-table-column>
                  <el-table-column property="goods_grade" label="产品性质" width="130" show-overflow-tooltip>
                    <template #default="{ row }">
                      {{ row.goods_grade }}


                    </template>
                  </el-table-column>

                  <el-table-column property="specs" label="零售总价" show-overflow-tooltip>
                    <template #default="{ row }">
                      <div>
                        {{ (row.goods_qty * row.retail_price).toFixed(2) }}
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="mechanism_name" label="机制名称" show-overflow-tooltip />
        <el-table-column prop="total_retail_price" label="零售总价" show-overflow-tooltip />
        <el-table-column prop="page_price" label="页面标价" show-overflow-tooltip />

        <el-table-column prop="customer_on_hand_price" label="机制直播价" show-overflow-tooltip />
        <el-table-column prop="mechanism_participation_activities_describe" label="活动详情" show-overflow-tooltip />

        <el-table-column prop="lowest_price" label="顾客最低到手价" show-overflow-tooltip />
        <el-table-column prop="set_discount_rate" label="套装折扣率" show-overflow-tooltip>
          <template #default="{ row }">

            {{ row.set_discount_rate }}

          </template>

        </el-table-column>


        <el-table-column label="机制有效期" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.start_mechanism_validity + " - " + (row.end_mechanism_validity == "9999-09-09" ? "永久"
              : row.end_mechanism_validity) }}
          </template>

        </el-table-column>


        <el-table-column prop="hand_price_after_tax_total_income" label="直播价税后收入" show-overflow-tooltip />

        <el-table-column prop="lowest_price_after_tax_total_income" label="最低价税后收入" show-overflow-tooltip />
        <el-table-column prop="hand_price_rating_result" label="直播价最终评定结果" show-overflow-tooltip />
        <el-table-column prop="lowest_price_rating_result" label="最低价最终评定结果" show-overflow-tooltip />

        <el-table-column prop="hand_price_gross_margin" label="直播价毛利率" show-overflow-tooltip
          v-if="jurisdictionobj.calculation_user_role == '财务'">
          <template #default="{ row }">
            <span v-if="row.hand_price_gross_margin">
              {{


                row.hand_price_gross_margin
              }}
            </span>

          </template>
        </el-table-column>

        <el-table-column prop="lowest_price_gross_margin" label="最低价毛利率" show-overflow-tooltip
          v-if="jurisdictionobj.calculation_user_role == '财务'">
          <template #default="{ row }">

            <div v-if="row.lowest_price_gross_margin">


              {{ row.lowest_price_gross_margin }}
            </div>

          </template>
        </el-table-column>

        <el-table-column prop="market_average_price" label="市场均价" show-overflow-tooltip />
        <el-table-column prop="average_price" label="平均均价" show-overflow-tooltip />
      </el-table>





      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogFormVisible = false" icon="Close">取消</el-button>
          <el-button type="primary" @click="adddata" color="#4682B4" icon="Check">
            复用
          </el-button>
        </div>
      </template>
    </el-dialog>
  </teleport>
  <!-- <button> <a href="https://applink.feishu.cn/client/mini_program/open?appId=cli_a50aa6733170d00b">跳转</a></button> -->
</template>

<script setup>

import { ref, onMounted, defineEmits, nextTick } from "vue";
import { getAcion, postAcion } from "@/api/api"
import { useRouter } from "vue-router"
import calculate from "@/store/calculate"
import usemyuser from "@/hooks/usemyuser"
const table = ref(null)
const store = calculate()
const jurisdictionobj = ref({})
const Router = useRouter()
const data = ref(null)
const dialogFormVisible = ref(false);
const loading = ref(false)
const ids = ref("")


const created = async (id) => {
  loading.value = true
  let datas = {
    Approve_id: id,
    ...usemyuser()
  }
  try {
    let res = await postAcion("/calculation/zibo_approval_mechanism/", datas)
    if (res.code == 200) {
      data.value = res.result

      data.value.forEach(async (items) => {

        let resa = await getAcion("/calculation/zibo_mechanism_product/", { Mechanism_id: items.Mechanism_id })

        items.product_info = resa.result
      })

    }

  } finally {
    loading.value = false
  }

}



const open = (id) => {
  jurisdictionobj.value = JSON.parse(window.sessionStorage.getItem("jurisdiction")).find((item) => item.calculation_type_name == '自播')
  ids.value = id
  created(id); //打开初始化
  dialogFormVisible.value = true;
};

const handleSelectionChanges = async (value, column, event) => {
  nextTick(() => {
    table.value.toggleRowExpansion(value);
  });
};

const adddata = async () => {

  try {
    let res = await getAcion("/calculation/zibo_multiplex/", { Approve_id: ids.value })
    if (res.code == 200) {
      let data = {
        Platform_id: res.result.Platform_id,
        Discount_Methods_id: res.result.Discount_Methods_id,
        Promotion_Level_id: res.result.Promotion_Level_id,
        influencer_name: res.result.influencer_name,
        Expert_Grade_id: res.result.Expert_Grade_id,
        Cooperation_Frequency_id: res.result.Cooperation_Frequency_id,
        pit_cost: res.result.pit_cost,
        live_time: res.result.live_time,
        commission_rate: res.result.commission_rate,
        live_broadcast: res.result.live_broadcast,
        pit_production_estimation: res.result.pit_production_estimation,
        roi: res.result.roi,
        brand: res.result.brand,
        remark: res.result.remark,
        dabo_mechanism_info: res.result.mechanism_info.map((item, index) => {
          return {
            id: index,
            mechanism_name: item.mechanism_name,
            ProductIn: item.product_info,
          }
        })
      }
      let path = '/calculate/themselves'

      Router.push(path)
      window.sessionStorage.setItem("calculatedata", JSON.stringify(data))




    }

  } finally {

  }



}


defineExpose({
  open,
});
</script>

<style lang="scss" scoped>
/* 适配PC设备的媒体查询 */
@media (min-width: 600px) {
  .el-form {
    .el-form-item {
      width: 40%;
      padding: 10px 0;
    }
  }
}

/* 适配移动设备的媒体查询 */
@media (max-width: 600px) {
  .el-form {
    .el-form-item {
      width: 100%;
      padding: 10px 0;
    }
  }
}
</style>