<template>
  <div class="box" v-loading='loading'>
    <!-- 达播审批查看页面 -->
    <el-form :model="data" label-width="100" ref="form">
      <el-form-item label="手机号">
        <el-input v-model="data.phone" disabled style="width: 200px" />
      </el-form-item>
      <el-form-item label="填报人">
        <el-input v-model="data.name" disabled style="width: 200px" />
      </el-form-item>

      <el-form-item label="平台">
        <el-select v-model="data.platform" placeholder=" " disabled style="width: 200px">
          <el-option v-for="item in platformlist" :key="item.platform" :label="item.platform" :value="item.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="大促等级">
        <el-select placeholder=" " v-model="data.promotion_level" disabled style="width: 200px">
          <el-option v-for="item in promotion_levellist" :key="item.promotion_level" :label="item.promotion_level"
            :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="达人名称">
        <el-input v-model="data.influencer_name" disabled clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="达人等级">
        <el-select v-model="data.expert_grade" disabled style="width: 200px" placeholder=" ">
          <el-option v-for="item in expert_gradelisst" :key="item.expert_grade" :label="item.expert_grade"
            :value="item.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="合作频次">
        <el-select v-model="data.Cooperation_Frequency_id" disabled style="width: 200px">
          <el-option v-for="item in cooperation_frequencylist" :key="item.cooperation_frequency"
            :label="item.cooperation_frequency" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="优惠方式">
        <el-select placeholder=" " v-model="data.discount_methods" disabled style="width: 200px">
          <el-option v-for="item in discount_methodslist" :key="item.discount_methods" :label="item.discount_methods"
            :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="坑位费">
        <el-input v-model.number="data.pit_cost" disabled clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="直播时间">
        <el-date-picker disabled v-model="data.live_time" type="date" placeholder="" value-format="YYYY-MM-DD"
          style="width: 200px" />
      </el-form-item>
      <el-form-item label="佣金比例(%)">
        <el-input v-model.number="data.commission_rate" disabled clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="直播间名称">
        <el-input v-model="data.live_broadcast" disabled clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="坑产预估">
        <el-input v-model.number="data.pit_production_estimation" disabled clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="Roi">
        <el-input v-model="data.roi" disabled clearable style="width: 200px" />
      </el-form-item>

      <el-form-item label="品牌" prop="brand">
        <el-select v-model="data.brand" placeholder="" disabled clearable style="width: 200px">
          <el-option v-for="item in brandlist" :key="item.brand" :label="item.brand" :value="item.brand" />
        </el-select>
      </el-form-item>

      <el-form-item label="备注">
        <el-input style="width: 200px" disabled v-model="data.remark" placeholder="" clearable show-word-limit
          :autosize="{ minRows: 2, maxRows: 4 }" type="textarea" maxlength="80" resize="none" />
      </el-form-item>
    </el-form>

    <div class="table">
      <el-table border :data="data.mechanism_info" style="width: 100%; height: 455px; " max-height="460"
        :header-cell-style="{
          fontSize: '15px',
          backgroundColor: '#eceef1',
          color: '#4682B4',
          borderRight: 'solid .5px #ccc',
        }" @row-click="handleSelectionChanges" :row-key="(row) => row.Mechanism_id" ref="table">
        <el-table-column type="expand">
          <template #default="scope">
            <div style="  background-color: #f7f6f6 !important;">
              <div>
                <el-table :data="scope.row.product_info" style="font-size: 12px" class="expandtable" stripe
                  :row-key="(row) => row.goods_no" :header-cell-style="{
                    fontSize: '13px',
                    color: 'rgba(9.9.9.9)',
                  }">
                  <el-table-column prop="" label="" width="50" />
                  <el-table-column property="goods_no" label="货品编号" width="120" />
                  <el-table-column property="goods_name" label="货品名称" />
                  <el-table-column property="specs" label="规格" />
                  <el-table-column property="retail_price" width="100" label="价格" />
                  <el-table-column property="goods_qty" label="数量" align="center" width="180">
                    <template #default="{ row }">
                      {{ row.goods_qty }}

                    </template>
                  </el-table-column>
                  <el-table-column property="goods_grade" label="产品性质" width="130">
                    <template #default="{ row }">
                      {{ row.goods_grade }}


                    </template>
                  </el-table-column>

                  <el-table-column property="specs" label="零售总价">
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

        <el-table-column prop="mechanism_name" label="机制名称" />
        <el-table-column prop="total_retail_price" label="零售总价" />
        <el-table-column prop="page_price" label="页面标价" />

        <el-table-column prop="customer_on_hand_price" label="机制直播价" />
        <el-table-column prop="mechanism_participation_activities_describe" label="活动详情" />

        <el-table-column prop="lowest_price" label="顾客最低到手价" />
        <el-table-column prop="set_discount_rate" label="套装折扣率">
          <template #default="{ row }">
            {{ row.set_discount_rate }}
          </template>

        </el-table-column>


        <el-table-column label="机制有效期">
          <template #default="{ row }">
            {{ row.start_mechanism_validity + " - " + (row.end_mechanism_validity == "9999-09-09" ? "永久"
              : row.end_mechanism_validity) }}
          </template>

        </el-table-column>


        <el-table-column prop="hand_price_after_tax_total_income" label="直播价税后收入" />

        <el-table-column prop="lowest_price_after_tax_total_income" label="最低价税后收入" />
        <el-table-column width="100" label="直播价最终评定结果"> <template #default="scope">
            <el-tag :type="scope.row.hand_price_rating_result == '通过'
              ? 'success'
              : 'danger'
              " disable-transitions>
              {{ scope.row.hand_price_rating_result }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最低价最终评定结果" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.lowest_price_rating_result == '通过'
              ? 'success'
              : 'danger'
              " disable-transitions>
              {{ scope.row.lowest_price_rating_result }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="hand_price_gross_margin" label="直播价毛利率">
          <template #default="{ row }">
            <span v-if="row.hand_price_gross_margin">
              {{ row.hand_price_gross_margin }}
            </span>

          </template>
        </el-table-column>

        <el-table-column prop="lowest_price_gross_margin" label="最低价毛利率">
          <template #default="{ row }">

            <div v-if="row.lowest_price_gross_margin">
              {{ row.lowest_price_gross_margin }}
            </div>

          </template>
        </el-table-column>

        <el-table-column prop="market_average_price" label="市场均价" />
        <el-table-column prop="average_price" label="平均均价" />
      </el-table>


    </div>

  </div>
</template>
<script setup>
import { useRoute, useRouter } from "vue-router";
import { onMounted, ref, nextTick } from "vue";
import { postAcion, getAcion } from "@/api/api";
const Route = useRoute();
const Router = useRouter();
const table = ref(null);
const loading = ref(null)
const Machinemodels = ref(null)
const data = ref({
  dabo_mechanism_info: [

  ],
});

onMounted(() => {

  if (!Route.query.code) {
    Router.push("/login");
    return;
  }

  getlist()

});

const setex = () => {
  nextTick(() => {
    data.value.mechanism_info.forEach((item) => {
      table.value.toggleRowExpansion(item);
    })
  })
}

const handleSelectionChanges = (value) => {
  nextTick(() => {
    table.value.toggleRowExpansion(value);
  });
};
const getlist = async () => {
  loading.value = true
  try {
    let res = await getAcion("/calculation/approval_details/", Route.query)
    if (res.code == 201) {
      loading.value = false
      ElMessage('授权账号失效，请重新点击链接授权' + res.message)
      return
    }
    data.value = res.result

    setex()
  } finally {
    loading.value = false
  }


};
</script>
<style lang="scss" scoped>
.el-form {
  display: flex;
  flex-wrap: wrap;
}

.box {
  padding: 10px;
  padding-top: 50px;
}

::v-deep .expandtable .el-table__cell {
  font-weight: normal;
  background-color: #f7f6f6 !important;
}
</style>
