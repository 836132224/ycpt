<template>
  <div>
    <el-dialog v-model="itemdetail.dialogVisible" title="预览详情" width="80%" draggable destroy-on-close>
      <el-form :model="itemdetail.detail" ref="userRef" label-width="106px">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="手机号" prop="userPhone" style="width: 100%;">
              {{ itemdetail.detail.userPhone }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="填报人" prop="userName">
              {{ itemdetail.detail.userName }}
            </el-form-item>
          </el-col>

          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="平台" prop="platformKey">
              {{ itemdetail.detail.platformName }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="大促等级" prop="promotionLevelKey">
              {{ itemdetail.detail.promotionLevelName }}
            </el-form-item>
          </el-col>


          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8" v-if="itemdetail.activeName == '0'">
            <el-form-item label="达人名称" prop="expertName">
              {{ itemdetail.detail.expertName }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8" v-if="itemdetail.activeName == '0'">
            <el-form-item label="达人等级" prop="expertLevelKey">
              {{ itemdetail.detail.expertLevelName }}
            </el-form-item>
          </el-col>

          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8" v-if="itemdetail.activeName == '0'">
            <el-form-item label="合作频次" prop="cooperationFrequencyKey">
              {{ itemdetail.detail.cooperationFrequencyName }}
            </el-form-item>
          </el-col>

          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="优惠方式" prop="discountMethodsKey">
              {{ itemdetail.detail.discountMethodsName }}
            </el-form-item>
          </el-col>

          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8" v-if="itemdetail.activeName == '0'">
            <el-form-item label="坑位费" prop="pitFee">
              {{ $formatNumber(itemdetail.detail.pitFee) }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8" v-if="itemdetail.activeName == '0'">
            <el-form-item label="直播时间" prop="liveTime">
              {{ itemdetail.detail.liveTime }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8" v-if="itemdetail.activeName == '0'">
            <el-form-item label="佣金比例" prop="commissionRate" style="width: 100%;">
              {{ (itemdetail.detail.commissionRate * 100).toFixed(2) + '%' }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="直播间名称" prop="liveRoomName">
              {{ itemdetail.detail.liveRoomName }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8" v-if="itemdetail.activeName == '0'">
            <el-form-item label="坑产预估" prop="pitProductionEstimation">
              {{ $formatNumber(itemdetail.detail.pitProductionEstimation) }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8" v-if="itemdetail.activeName == '0'">
            <el-form-item label="Roi" prop="roi">
              {{ $formatNumber(itemdetail.detail.roi) }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="品牌" prop="brandDictionaryKey">
              {{ itemdetail.detail.brandDictionaryName }}
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="8">
            <el-form-item label="备注">
              {{ itemdetail.detail.remark }}
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <el-table :data="itemdetail.detail.activities" style="width: 100%" height="50vh" row-key="id"
        :expand-row-keys="expandedKeys">
        <el-table-column type="expand">
          <template #default="props">
            <el-table :data="props.row.materials" :border="true">
              <el-table-column :prop="item.props" :label="item.label" v-for="item in tableItems" show-overflow-tooltip
                align="center">
                <template #default="scope" v-if="item.props == item.slots">
                  <div v-if="item.slots === 'activityStartTime'">
                    {{ scope.row.activityType == 0 ? scope.row.activityStartTime :
                      scope.row.activityStartTime + ' ~ ' + scope.row.activityEndTime }}
                  </div>
                  <div v-if="item.slots === 'retailTotalPrice'">
                    {{ $formatNumber(scope.row.retailTotalPrice) }}
                  </div>
                  <div v-if="item.slots === 'materialPrice'">
                    {{ $formatNumber(scope.row.materialPrice) }}
                  </div>
                  <div v-if="item.slots === 'promotionPriceControl'">
                    {{ $formatNumber(scope.row.promotionPriceControl) }}
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </template>
        </el-table-column>
        <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps" show-overflow-tooltip
          align="center">
          <template #default="scope" v-if="item.props == item.slots">
            <div v-if="item.slots === 'packageDiscountRate'">
              {{ (scope.row.packageDiscountRate * 100).toFixed(2) + '%' }}
            </div>
            <div v-if="item.slots === 'retailTotalPrice'"> {{ $formatNumber(scope.row.retailTotalPrice) }}</div>
            <div v-if="item.slots === 'pagePrice'"> {{ $formatNumber(scope.row.pagePrice) }}</div>
            <div v-if="item.slots === 'livePrice'"> {{ $formatNumber(scope.row.livePrice) }}</div>
            <div v-if="item.slots === 'minPurchasePrice'"> {{ $formatNumber(scope.row.minPurchasePrice) }}</div>
            <div v-if="item.slots === 'liveStreamingRevenueAfterTax'">
              {{ $formatNumber(scope.row.liveStreamingRevenueAfterTax) }}
            </div>
            <div v-if="item.slots === 'lowestPostTaxIncome'"> {{ $formatNumber(scope.row.lowestPostTaxIncome) }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="def1" label="直播价毛利率" show-overflow-tooltip align="center"
          v-hasPermi="['system:pricemechanismfillingmain:isTrue']">
          <template #default="scope">
            {{ (scope.row.def1 * 100).toFixed(2) + '%' }}
          </template>
        </el-table-column>
        <el-table-column prop="def2" label="最低价毛利率" show-overflow-tooltip align="center"
          v-hasPermi="['system:pricemechanismfillingmain:isTrue']">
          <template #default="scope">
            {{ (scope.row.def2 * 100).toFixed(2) + '%' }}
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <span class="dialog-footer">
          <el-button plain icon="Close" @click="itemdetail.dialogVisible = false">取消</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { selectActDetailByMechanismId, selectMaterialByActId } from "@/api/calculation/materialarchive/materialarchive.js";
import { getCurrentInstance } from 'vue';

const { proxy } = getCurrentInstance();
const itemdetail = defineModel('itemdetail', { default: {}, type: Object })
const tableData = ref([]);
const shopList = ref([]);
const expandedKeys = ref([]);
const tableProps = [
  { props: 'activityName', label: '机制名称' },
  { props: 'retailTotalPrice', label: '零售总价' },
  { props: 'pagePrice', label: '页面标价', slots: 'pagePrice' },
  { props: 'livePrice', label: '机制直播价', slots: 'livePrice' },
  { props: 'activityDetails', label: '活动详情', slots: 'activityDetails' },
  { props: 'minPurchasePrice', label: '顾客最低到手价', slots: 'minPurchasePrice' },
  { props: 'packageDiscountRate', label: '套装折扣率', slots: 'packageDiscountRate' },
  { props: 'activityStartTime', label: '机制有效期', slots: 'activityStartTime' },
  { props: 'liveStreamingRevenueAfterTax', label: '直播价税后收入', slots: 'liveStreamingRevenueAfterTax' },
  { props: 'lowestPostTaxIncome', label: '最低价税后收入', slots: 'lowestPostTaxIncome' },
  { props: 'liveFinalEvaluationResult', label: '直播价最终评定结果', slots: 'liveFinalEvaluationResult' },
  { props: 'lowestFinalEvaluationResult', label: '最低价最终评定结果', slots: 'lowestFinalEvaluationResult' },
  // { props: 'marketAveragePrice', label: '市场均价', slots: 'marketAveragePrice' },
  // { props: 'averageAveragePrice', label: '平均均价', slots: 'averageAveragePrice' },
]
const tableItems = [
  { props: 'materialCode', label: '货品编号' },
  { props: 'materialName', label: '货品名称', slots: 'materialName' },
  { props: 'materialSpecification', label: '规格', slots: 'materialSpecification' },
  { props: 'materialPrice', label: '价格', slots: 'materialPrice' },
  { props: 'promotionPriceControl', label: '二手价控价', slots: 'promotionPriceControl' },
  { props: 'materialNum', label: '数量', slots: 'materialNum' },
  { props: 'materialPropertiesName', label: '产品性质', slots: 'materialPropertiesName' },
  { props: 'retailTotalPrice', label: '零售总价', slots: 'retailTotalPrice' },
]
function getDetail () {
  if (itemdetail.value?.dialogVisible) {
    expandedKeys.value = itemdetail.value?.detail?.activities.map(res => res.id)
  }
}
watchEffect(async () => {
  getDetail()
});
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}
</style>
