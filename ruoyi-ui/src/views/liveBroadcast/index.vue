<template>
  <div>
    <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
      <el-tab-pane label="达播" name="0"></el-tab-pane>
      <el-tab-pane label="自播" name="1"></el-tab-pane>
    </el-tabs>
    <el-form :model="queryParams" ref="queryRef" class="responsive-form" label-width="96px">
      <el-row :gutter="20">
        <!-- 达人名称 -->
        <el-col v-if="activeName == '0'" :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="达人名称" prop="expertName" class="form-item-responsive">
            <el-input v-model="queryParams.expertName" placeholder="请输入达人名称" clearable @keyup.enter="handleQuery" />
          </el-form-item>
        </el-col>

        <!-- 审批日期 -->
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6" v-if="innerwidth > 992">
          <el-form-item label="审批创建日期" prop="approvalTime" class="form-item-responsive">
            <el-date-picker v-model="queryParams.approvalTime" type="datetimerange" range-separator="-"
              start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6" v-if="innerwidth <= 992">
          <el-form-item label="审批创建日期" prop="approvalTime" class="form-item-responsive">
            <div class="datetimes" v-if="queryParams.approvalTime.length > 0" @click="showPicker = true">
              {{ queryParams.approvalTime[0] + ' - ' + queryParams.approvalTime[0] }}
            </div>
            <div class="datetime" v-if="queryParams.approvalTime.length === 0" @click="showPicker = true">点击选择日期 </div>
            <!-- @blur="showPicker = true"  -->
            <!-- <van-field readonly clickable :value="" @click="showPicker = true" placeholder="点击选择日期" /> -->
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="8" :xl="6">
          <el-form-item label="平台" prop="platformName" class="form-item-responsive">
            <el-select v-model.trim="queryParams.platformName" placeholder="请选择平台" clearable>
              <el-option v-for="dict in platform_options" :key="dict.value" :label="dict.label"
                :value="dict.label"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <!-- 操作按钮 -->
        <el-col :xs="24" :sm="24" :md="24" :lg="8" :xl="6">
          <el-form-item class="form-item-responsive">
            <el-button type="primary" plain icon="Search" @click="handleQuery"
              style="margin-right: 10px;margin-bottom: 10px;">
              搜索
            </el-button>
            <el-button type="primary" plain icon="Refresh" @click="resetQuery" style="margin-bottom: 10px;">
              重置
            </el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <el-row style="margin-bottom: 10px;">
      <el-button type="warning" plain icon="Download" @click="handleExport"
        v-hasPermi="['system:pricemechanismfillingmain:export']">导出</el-button>
      <el-button type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
    </el-row>
    <el-table :data="tableData" style="width: 100%">
      <el-table-column label="ID" width="110" align="center" show-overflow-tooltip>
        <template #default="{ row, $index }">
          <div @click="handleCurrentChange(row)" class="point"> {{ row.id }} </div>
        </template>
      </el-table-column>
      <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps" show-overflow-tooltip
        :width="item.width" align="center" v-if="activeName == 0">
        <template #default="scope" v-if="item.props == item.slots">
          <div v-if="item.slots === 'mechanismStatus'">
            <dict-tag :options="approve_status" :value="scope.row[item.props]" />
          </div>
          <!-- <div v-if="item.slots === 'mechanismStatus'">{{ formatVal(scope.row[item.props]) }}</div> -->
          <div v-if="item.slots === 'createTime'">{{ parseTime(scope.row[item.props], '{y}-{m}-{d}') }}</div>
          <div v-if="item.slots === 'liveTime'">{{ parseTime(scope.row[item.props], '{y}-{m}-{d}') }}</div>
        </template>
      </el-table-column>
      <el-table-column :prop="item.props" :label="item.label" v-for="item in tableProps1" show-overflow-tooltip
        :width="item.width" align="center" v-if="activeName == 1">
        <template #default="scope" v-if="item.props == item.slots">
          <div v-if="item.slots === 'mechanismStatus'">
            <dict-tag :options="approve_status" :value="scope.row[item.props]" />
          </div>
          <div v-if="item.slots === 'createTime'">{{ parseTime(scope.row[item.props], '{y}-{m}-{d}') }}</div>
          <div v-if="item.slots === 'liveTime'">{{ parseTime(scope.row[item.props], '{y}-{m}-{d}') }}</div>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="150" align="center">
        <template #default="scope">
          <el-link :underline="false" type="primary" @click="handleCurrentChange(scope.row)">查看</el-link>
          <el-link :underline="false" type="primary" @click="toPage(scope.row, 'reuse')"
            v-hasPermi="['system:scope:toPage']">复用</el-link>
          <el-link :underline="false" type="primary" v-if="scope.row.mechanismStatus == 0"
            @click="toPage(scope.row, 'edit')" v-hasPermi="['system:scope:toPage']">去编辑</el-link>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />
    <dialogInfoVis v-model:dialogInfo="dialogInfo" />
    <watchDetail v-model:itemdetail="itemdetail" />
    <van-calendar v-model:show="showPicker" type="range" @confirm="onConfirm" color="#1989fa" safe-area-inset-bottom
      :min-date="mindate" />
  </div>
</template>

<script setup>
import { listPriceMechanism, copyMechanism, getMechanismById } from "@/api/calculation/materialarchive/materialarchive.js";
import dialogInfoVis from "./components/dialogInfo.vue";
import watchDetail from "./components/watchDetail.vue";
import { parseTime } from "@/utils/ruoyi.js";
const { proxy } = getCurrentInstance();
const { approve_status, platform_options } = proxy.useDict("approve_status", "platform_options");
const route = useRoute();
const router = useRouter();
const total = ref(10);
const activeName = ref('0');
const innerwidth = ref(window.innerWidth)
const showPicker = ref(false)
const mindate = ref(new Date(2022, 0, 1))

const queryParams = ref({
  pageNum: 1, // 当前页码
  pageSize: 10, // 每页显示条数
  mechanismType: undefined, // 达播、自播
  expertName: undefined, // 达人名称
  approvalCreationTime: undefined, // 审批创建日期
  approvalTime: [], // 审批创建日期
  mechanismType: activeName.value,
  mechanismStatus: undefined, // 审批状态
});
const dialogInfo = ref({
  dialogVisible: false,
  mechanismId: null,
  promotionLevelName: null,
});
const itemdetail = ref({
  dialogVisible: false,
  detail: {},
  activeName: '0',
});
const loading = ref(true);
const tableData = ref([]);
const tableProps = [
  { props: 'createTime', label: '审批创建日期', width: 120, slots: 'createTime' },
  { props: 'mechanismStatus', label: '审批状态', width: 120, slots: 'mechanismStatus' },
  { props: 'approvalResult', label: '审批结果', width: 120, slots: 'approvalResult' },
  { props: 'expertName', label: '达人名称', width: 120, slots: 'expertName', },
  { props: 'platformName', label: '平台', width: 120, slots: 'platformName' },
  { props: 'promotionLevelName', label: '大促等级', width: 120, slots: 'promotionLevelName' },
  { props: 'expertLevelName', label: '达人等级', width: 120, slots: 'expertLevelName', },
  { props: 'cooperationFrequencyName', label: '合作频次', width: 120, slots: 'cooperationFrequencyName', },
  { props: 'discountMethodsName', label: '优惠方式', width: 120, slots: 'discountMethodsName' },
  { props: 'pitFee', label: '坑位费', width: 120, slots: 'pitFee', },
  { props: 'liveTime', label: '直播日期', width: 120, slots: 'liveTime', },
  { props: 'liveRoomName', label: '直播间名称', slots: 'liveRoomName', width: 120 },
  { props: 'commissionRate', label: '佣金比例', width: 120, slots: 'commissionRate', },
  { props: 'pitProductionEstimation', label: '坑产预估', width: 120, slots: 'pitProductionEstimation', },
  { props: 'roi', label: 'Roi', width: 120, slots: 'roi' },
  { props: 'userPhone', label: '手机号', width: 120, slots: 'userPhone' },
  { props: 'userName', label: '填报人', width: 120, slots: 'userName' },
  { props: 'remark', label: '备注', slots: 'remark' },
]
const tableProps1 = [
  { props: 'createTime', label: '审批创建日期', width: 120, slots: 'createTime' },
  { props: 'mechanismStatus', label: '审批状态', width: 120, slots: 'mechanismStatus' },
  { props: 'approvalResult', label: '审批结果', width: 120, slots: 'approvalResult' },
  { props: 'platformName', label: '平台', width: 120, slots: 'platformName' },
  { props: 'promotionLevelName', label: '大促等级', width: 120, slots: 'promotionLevelName' },
  { props: 'discountMethodsName', label: '优惠方式', width: 120, slots: 'discountMethodsName' },
  { props: 'liveRoomName', label: '直播间名称', slots: 'liveRoomName', width: 120 },
  { props: 'userPhone', label: '手机号', width: 120, slots: 'userPhone' },
  { props: 'userName', label: '填报人', width: 120, slots: 'userName' },
  { props: 'remark', label: '备注', slots: 'remark' },
]
const formatVal = (val) => {
  const obj = {
    0: '未发起',
    1: '已取消',
    2: '审批中',
    3: '已通过',
    4: '已拒绝'
  }
  return obj[val]
}
watch(() => route.query, async (val) => {
  if (val && val.activeName) {
    activeName.value = val.activeName
    queryParams.value.mechanismStatus = val?.typeValue
    queryParams.value.mechanismType = activeName.value
    await getList()
  }
}, { immediate: true, deep: true })
const handleClick = (tab, event) => {
  activeName.value = tab.props.name
  queryParams.value.pageNum = 1;
  queryParams.value.mechanismType = activeName.value
  queryParams.value.approvalTime = []
  queryParams.value.expertName = undefined // 达人名称
  queryParams.value.platformName = undefined
  getList()
};
/** 搜索按钮操作 */
function handleQuery () {
  queryParams.value.pageNum = 1;
  queryParams.value.mechanismType = activeName.value
  getList();
}
function getList () {
  loading.value = true;
  const params = { ...queryParams.value }
  if (queryParams.value.approvalTime.length > 0) {
    params.approvalTime = undefined
    params.startTime = queryParams.value.approvalTime[0]
    params.endTime = queryParams.value.approvalTime[1]
  }
  listPriceMechanism(params).then(res => {
    if (res.code == 200) {
      tableData.value = res.rows;
      total.value = res.total;
      loading.value = true;
    }
  })
}
const resetQuery = () => {
  queryParams.value = {
    pageNum: 1, // 当前页码
    pageSize: 10, // 每页显示条数
    mechanismType: activeName.value,
    expertName: undefined, // 手机号码
    approvalCreationTime: undefined, // 审批创建日期
    approvalTime: [], // 审批创建日期
  }
  getList()
};


function toWatch (row) {
  dialogInfo.value.dialogVisible = true;
  dialogInfo.value.mechanismId = row.id;
  dialogInfo.value.promotionLevelName = row.promotionLevelName
}
function handleExport () {
  proxy.download('system/pricemechanismfillingmain/export', {
    ...queryParams.value
  }, `${activeName.value == 0 ? "达播" : "自播"}价格测算机制_${new Date().getTime()}.xlsx`)
}

async function toPage (row, isUpdata) {
  let id = row.id;
  if (activeName.value == 0) {
    router.push('/priceCalculation/fillInfo/exSupport?mechanismId=' + id + '&isUpdata=' + isUpdata)
  } else {
    router.push('/priceCalculation/fillInfo/selfSupport?mechanismId=' + id + '&isUpdata=' + isUpdata)
  }
}
function handleAdd () {
  if (activeName.value == 0) {
    router.push('/priceCalculation/fillInfo/exSupport')
  } else {
    router.push('/priceCalculation/fillInfo/selfSupport')
  }
}
function handleCurrentChange (val) {
  const width = window.innerWidth
  // if (width < 992) { // 平板
  router.push('/priceCalculation/watchView?mechanismId=' + val.id + '&activeType=' + activeName.value)
  // } else { // 桌面
  //   getDetail(val.id)
  // }
}
function getDetail (id) {
  getMechanismById(id).then(res => {
    itemdetail.value.detail = res.data
    itemdetail.value.dialogVisible = true
    itemdetail.value.activeName = activeName.value
  })
}
// 确认选择
const onConfirm = (value) => {
  const res = value.map(item => item = formatDateTime(item))
  queryParams.value.approvalTime = res
  showPicker.value = false;
};
const formatDateTime = (date) => {
  const datatime = new Date(date)
  const pad = n => n.toString().padStart(2, '0');
  const formatted =
    `${datatime.getFullYear()}-` +
    `${pad(datatime.getMonth() + 1)}-` +  // 注意月份要 +1
    `${pad(datatime.getDate())} ` +
    `${pad(datatime.getHours())}:` +
    `${pad(datatime.getMinutes())}:` +
    `${pad(datatime.getSeconds())}`;
  return formatted
};
getList()
</script>

<style scoped lang="scss">
.el-link {
  margin-right: 8px;
}

.point {
  color: var(--el-color-primary);
  cursor: pointer;
}

.responsive-form {
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

/* 小屏幕下按钮组换行 */
@media (max-width: 768px) {
  .button-group {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }

  .button-group .el-button {
    flex: 1 0 45%;
    margin-left: 0 !important;
  }
}

/* 超小屏幕优化 */
@media (max-width: 480px) {
  .form-item-responsive :deep(.el-form-item__content) {
    flex-wrap: nowrap;
  }

  .button-group .el-button {
    flex: 1 0 100%;
  }
}

.datetime {
  width: 100%;
  border: 1px solid var(--el-border-color);
  height: 30px;
  line-height: 30px;
  padding-left: 10px;
  color: var(--el-text-color-placeholder);
  border-radius: var(--el-input-border-radius, var(--el-border-radius-base));
  cursor: pointer;
}

.datetimes {
  width: 100%;
  border: 1px solid var(--el-border-color);
  height: 30px;
  line-height: 30px;
  padding-left: 10px;
  color: var(--el-text-color-regular);
  border-radius: var(--el-input-border-radius, var(--el-border-radius-base));
  cursor: pointer;
}
</style>
