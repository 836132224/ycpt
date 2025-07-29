<template>
  <div>
    <el-dialog v-model="dialogInfo.dialogVisible" title="详情" width="80%" draggable destroy-on-close>
      <el-table :data="tableData" style="width: 100%" height="40vh" @expand-change="handleCurrentChange" row-key="id"
        :expand-row-keys="expandedKeys">
        <el-table-column type="expand">
          <template #default="props">
            <el-table :data="shopList" :border="true">
              <el-table-column :prop="item.props" :label="item.label" v-for="item in tableItems" show-overflow-tooltip
                align="center">
                <template #default="scope" v-if="item.props == item.slots">
                  <div v-if="item.slots === 'activityStartTime'">
                    {{ scope.row.activityType == 0 ? scope.row.activityStartTime :
                      scope.row.activityStartTime + ' ~ ' + scope.row.activityEndTime }}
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
          <el-button plain icon="Close" @click="dialogInfo.dialogVisible = false">取消</el-button>
          <el-button type="primary" icon="Check" @click="reLoad">
            复用
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { selectActDetailByMechanismId, selectMaterialByActId } from "@/api/calculation/materialarchive/materialarchive.js";
const dialogInfo = defineModel('dialogInfo', { default: {}, type: Object })
const tableData = ref([]);
const shopList = ref([]);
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
watchEffect(async () => {
  getList()
});
const expandedKeys = ref([]);
function getList () {
  if (!dialogInfo.value.dialogVisible) return
  selectActDetailByMechanismId(dialogInfo.value.mechanismId).then(res => {
    tableData.value = res.data
  })
}
function handleCurrentChange (val, expandedRows) {
  if (expandedRows.length !== 0) {
    selectMaterialByActId({ actId: val.id, promotionLevelName: dialogInfo.value.promotionLevelName }).then(res => {
      shopList.value = res.data
      expandedKeys.value = [val.id]
    })
  }
}
function reLoad () {

}
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}
</style>
