<template>
  <div>
    <el-form :model="itemdetail" ref="userRef" :label-width="labelWidth" :label-position="labelPosition"
      class="responsive-detail-form">
      <el-row :gutter="20">
        <template v-for="(col, index) in visibleColumns" :key="index">
          <el-col :xs="24" :sm="12" :md="12" :lg="8" :xl="6" v-if="col.visible">
            <el-form-item :label="col.label" :prop="col.prop" class="detail-form-item">
              <div class="form-content">
                {{ formatContent(col) }}
              </div>
            </el-form-item>
          </el-col>
        </template>
      </el-row>
    </el-form>
    <el-table :data="itemdetail.activities" style="width: 100%" height="50vh" row-key="id"
      :expand-row-keys="expandedKeys">
      <el-table-column type="expand">
        <template #default="props">
          <el-table :data="props.row.materials" :border="true">
            <el-table-column :prop="item.props" :label="item.label" v-for="item in tableItems" show-overflow-tooltip
              align="center">
              <template #default="scope">
                {{ getFormattedValue(item, scope.row[item.props], scope.row) }}
              </template>
            </el-table-column>
          </el-table>
        </template>
      </el-table-column>
      <el-table-column :prop="item.props" :label="item.label" v-for="item in visibleTableProps" show-overflow-tooltip
        align="center">
        <template #default="scope">
          <div :style="{ color: item?.style?.(scope.row[item.props]) }">
            {{ getFormattedValue(item, scope.row[item.props], scope.row) }}
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, computed, onBeforeUnmount } from 'vue';
import { getMechanismById } from "@/api/calculation/materialarchive/materialarchive.js";
import { getCurrentInstance } from 'vue';
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()
const { proxy } = getCurrentInstance();
const itemdetail = ref({})
const tableData = ref([]);
const shopList = ref([]);
const activeName = ref('')
const expandedKeys = ref([]);
const tableProps = ref([
  { props: 'activityName', label: '机制名称', formatter: v => v },
  { props: 'retailTotalPrice', label: '零售总价', slots: 'retailTotalPrice', formatter: v => proxy.$formatNumber(v) },
  { props: 'pagePrice', label: '页面标价', slots: 'pagePrice', formatter: v => proxy.$formatNumber(v) },
  { props: 'livePrice', label: '机制直播价', slots: 'livePrice', formatter: v => proxy.$formatNumber(v) },
  { props: 'activityDetails', label: '活动详情', slots: 'activityDetails', formatter: v => v },
  { props: 'minPurchasePrice', label: '顾客最低到手价', slots: 'minPurchasePrice', formatter: v => proxy.$formatNumber(v) },
  { props: 'packageDiscountRate', label: '套装折扣率', slots: 'packageDiscountRate', formatter: v => (v * 100).toFixed(2) + '%' },
  { props: 'activityStartTime', label: '机制有效期', slots: 'activityStartTime', formatter: v => v },
  { props: 'liveStreamingRevenueAfterTax', label: '直播价税后收入', slots: 'liveStreamingRevenueAfterTax', formatter: v => proxy.$formatNumber(v) },
  { props: 'lowestPostTaxIncome', label: '最低价税后收入', slots: 'lowestPostTaxIncome', formatter: v => proxy.$formatNumber(v) },
  { props: 'def4', label: '单支价格', slots: 'def4', formatter: v => proxy.$formatNumber(v) },
  { props: 'def5', label: '二手核算单支价格', slots: 'def5', formatter: v => proxy.$formatNumber(v) },
  { props: 'single1PriceStatus', label: '单支控价最终结果', slots: 'secondHandStatus', formatter: v => v, style: v => formatStyle(v) },
  { props: 'singlePriceStatus', label: '二手单支控价最终结果', slots: 'liveFinalEvaluationResult', formatter: v => v, style: v => formatStyle(v) },
  { props: 'secondHandStatus', label: '二手控价最终结果', slots: 'secondHandStatus', formatter: v => v, style: v => formatStyle(v) },
  { props: 'liveFinalEvaluationResult', label: '直播价最终评定结果', slots: 'liveFinalEvaluationResult', formatter: v => v, style: v => formatStyle(v) },
  { props: 'lowestFinalEvaluationResult', label: '最低价最终评定结果', slots: 'lowestFinalEvaluationResult', formatter: v => v, style: v => formatStyle(v) },
  { props: 'def1', label: '直播价毛利率', slots: 'def1', formatter: v => (v * 100).toFixed(2) + '%' },
  { props: 'def2', label: '最低价毛利率', slots: 'def2', formatter: v => (v * 100).toFixed(2) + '%' },
])
const tableItems = [
  { props: 'materialCode', label: '货品编号', formatter: v => v },
  { props: 'materialName', label: '货品名称', slots: 'materialName', formatter: v => v },
  { props: 'materialSpecification', label: '规格', slots: 'materialSpecification', formatter: v => v },
  { props: 'materialPrice', label: '价格', slots: 'materialPrice', formatter: v => proxy.$formatNumber(v) },
  { props: 'promotionPriceControl', label: '二手价控价', slots: 'promotionPriceControl', formatter: v => proxy.$formatNumber(v) },
  { props: 'materialNum', label: '数量', slots: 'materialNum', formatter: v => v },
  { props: 'materialPropertiesName', label: '产品性质', slots: 'materialPropertiesName', formatter: v => v },
  { props: 'retailTotalPrice', label: '零售总价', slots: 'retailTotalPrice', formatter: v => proxy.$formatNumber(v) },
]
const getFormattedValue = (column, value, row) => {
  if (typeof column.formatter === 'function') {
    if (column.props === 'activityStartTime') {
      return row.activityType === 0 ? row.activityStartTime : `${row.activityStartTime}~${row.activityEndTime}`;
    }
    return column.formatter(value);
  }
  return value ?? '--'; // 默认空值处理
};
const visibleTableProps = computed(() => {
  return tableProps.value.filter(prop => {
    const hasPermission = userStore.permissions.includes(`disable:PriceMechanismActivity:${prop.props}`) || userStore.permissions.includes(`disable:PriceMechanismActivityDto:${prop.props}`);
    return !hasPermission;
  });
});
const formatStyle = (value) => {
  const statusMap = {
    '不通过': '#f56c6c',
    '调整': '#e6a23c',
    '通过': '#67c23a'
  }
  return statusMap[value] || '#606266'
}
function getDetail (id) {
  getMechanismById(id).then(res => {
    itemdetail.value = res.data
    expandedKeys.value = itemdetail.value?.activities.map(res => res.id)
  })
}
watchEffect(async () => {
  const urlParams = new URLSearchParams(window.location.search);
  const mechanismId = urlParams.get("mechanismId");
  console.log(mechanismId);

  if (mechanismId) {
    activeName.value = urlParams.get("activeType");
    await getDetail(mechanismId)
  }
});
// 响应式布局控制
const labelWidth = ref('106px')
const labelPosition = ref('left')

// 列配置数据
const columns = computed(() => [
  { label: '手机号', prop: 'userPhone', visible: true },
  { label: '填报人', prop: 'userName', visible: true },
  { label: '平台', prop: 'platformName', visible: true },
  { label: '大促等级', prop: 'promotionLevelName', visible: true },
  { label: '达人名称', prop: 'expertName', visible: activeName.value == '0' },
  { label: '达人等级', prop: 'expertLevelName', visible: activeName.value == '0' },
  { label: '合作频次', prop: 'cooperationFrequencyName', visible: activeName.value == '0' },
  { label: '优惠方式', prop: 'discountMethodsName', visible: true },
  { label: '坑位费', prop: 'pitFee', visible: activeName.value == '0', formatter: v => proxy.$formatNumber(v) },
  { label: '直播时间', prop: 'liveTime', visible: activeName.value == '0' },
  {
    label: '佣金比例',
    prop: 'commissionRate',
    visible: activeName.value == '0',
    formatter: v => `${(v * 100).toFixed(2)}%`
  },
  { label: '直播间名称', prop: 'liveRoomName', visible: true },
  { label: '坑产预估', prop: 'pitProductionEstimation', visible: activeName.value == '0', formatter: v => proxy.$formatNumber(v) },
  { label: 'Roi', prop: 'roi', visible: activeName.value == '0', formatter: v => proxy.$formatNumber(v) },
  { label: '品牌', prop: 'brandDictionaryName', visible: true },
  { label: '备注', prop: 'remark', visible: true, fullWidth: true }
])

// 过滤可见列
const visibleColumns = computed(() =>
  columns.value.filter(col => col.visible)
)

// 内容格式化
const formatContent = (col) => {
  const value = itemdetail.value[col.prop]
  return col.formatter ? col.formatter(value) : value
}

// 响应式处理
const handleResize = () => {
  const width = window.innerWidth
  if (width < 768) { // 移动端
    labelPosition.value = 'top'
    labelWidth.value = 'auto'
  } else { // PC端
    labelPosition.value = 'left'
    labelWidth.value = '106px'
  }
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  handleResize()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
::v-deep .el-table__expanded-cell {
  padding: 0 20px;
}

.responsive-detail-form {
  padding: 20px;
  background: #ffffff;
  border-radius: 4px;
}

.detail-form-item {
  margin-bottom: 12px;
}

.form-content {
  word-break: break-word;
  min-height: 24px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .responsive-detail-form {
    padding: 12px;
  }

  .detail-form-item :deep(.el-form-item__label) {
    padding-bottom: 4px;
    line-height: 1.4;
  }

  .form-content {
    font-size: 14px;
  }
}

/* 超小屏幕优化 */
@media (max-width: 480px) {
  .detail-form-item {
    margin-bottom: 8px;
  }

  .form-content {
    white-space: pre-wrap;
    line-height: 1.5;
  }
}

.red {
  color: #ce1414;
}
</style>
