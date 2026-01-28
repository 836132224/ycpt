<template>
  <div class="admin-homepage">
    <header class="user-header">
      <div class="user-info">
        <el-avatar :src="userStore.avatar" class="user-avatar" />
        <div class="user-details">
          <h1 style="font-weight: 600;font-family: '微软雅黑';">欢迎回来， {{ userStore.userInfo.nickName }}</h1>
          <p class="detail-item">部门：
            <el-tag class="mx-1" effect="light" type="warning" round>
              {{ userStore.userInfo.dept.deptName }}
            </el-tag>
          </p>
          <p class="detail-item">今天是
            {{ new Date().toLocaleDateString('zh-CN', {
              year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
            }) }}
          </p>
        </div>
      </div>
      <div>
        <el-button icon="Setting" @click="router.push('/user/profile')">个人中心</el-button>
      </div>
    </header>
    <el-row :gutter="20" style="width: 100%;margin:10px 0; margin-left: 0px;margin-right: 0px;" v-loading="loading"
      v-if="isPrice">
      <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24" style="margin: 10px 0;">
        <el-card style="width: 100%;">
          <template #header>
            <div class="card-header">
              <div class="card-image">
                <img src="/icon/calc.png" alt="" style="width: 20px;height: 20px;">
                <div class="title"> 直播价格测算</div>
              </div>
            </div>
          </template>
          <el-row :gutter="30">
            <el-col :xs="24" :sm="12" :md="8" :lg="4" v-for="(key, index) in priceStats" :key="index">
              <div class="stat-item">
                <div class="stat-label">{{ key.title }}</div>
                <div class="stat-icon" :style="{ background: key.iconbgc }">
                  <img :src="key.icon" alt="" style="width: 20px;height: 20px;">
                </div>
                <div class="stat-value">{{ typeValueMap[key.column] }}</div>
                <div class="stat-title">{{ key.label }}</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="width: 100%;margin:10px 0; margin-left: 0px;margin-right: 0px;" v-loading="loading"
      v-if="isCost">
      <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24" style="margin: 10px 0;">
        <el-card style="width: 100%;">
          <template #header>
            <div class="card-header">
              <div class="card-image">
                <img src="/icon/calc.png" alt="" style="width: 20px;height: 20px;">
                <div class="title">成本价格测算</div>
              </div>
              <div style="display: flex;flex-direction: column;align-items: center;">
                <div style="font-size: 14px;color: #6b7280;">已提交</div>
                <div style="margin-top: 8px;color: #2563eb;">{{ costList?.成本测算系统已提交审批数 || 0 }}</div>
              </div>
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
              <div style="margin-bottom: 10px;">待办列表：{{ costList?.成本测算待审批数据?.length || 0 }} 条 </div>
              <div class="card-content">
                <div v-for="item in costList?.成本测算待审批数据" :key="item.id" class="card-item" @click="toCostPage(item)">
                  <div style="width: 100%;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;">
                    {{ item.nickName || '' }}
                    {{ item.createTime ? " " + item.createTime : '' }}
                    {{ item.productName ? " " + item.productName : '' }}
                  </div>
                  <div>
                    <el-icon>
                      <ArrowRightBold />
                    </el-icon>
                  </div>
                </div>
              </div>
            </el-col>
            <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12" v-loading="copyLoading">
              <div style="margin-bottom: 10px;">抄送列表：{{ constTotal || 0 }} 条 </div>
              <div class="card-content">
                <div v-for="item in constCopyList" :key="item.id" class="card-item" @click="toCostPage(item)">
                  <div style="width: 100%;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;">
                    {{ item.nickName || '' }}
                    {{ item.createTime ? " " + item.createTime : '' }}
                    {{ item.costEstimationApprovalDetailsList[0]?.productName ? " " +
                      item.costEstimationApprovalDetailsList[0].productName : '' }}
                  </div>
                  <div>
                    <el-icon>
                      <ArrowRightBold />
                    </el-icon>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>

        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="width: 100%;margin:10px 0; margin-left: 0px;margin-right: 0px;" v-loading="loading"
      v-if="isTOB">
      <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24" style="margin: 10px 0;">
        <el-card style="width: 100%;">
          <template #header>
            <div class=" card-header">
              <div class="card-image">
                <img src="/icon/calc.png" alt="" style="width: 20px;height: 20px;">
                <div class="title">TOB价格测算</div>
              </div>
              <div style="display: flex;flex-direction: column;align-items: center;">
                <div style="font-size: 14px;color: #6b7280;">已提交</div>
                <div style="margin-top: 8px;color: #2563eb;">{{ list?.TOB销售价格管理系统已提交审批数 || 0 }}</div>
              </div>
            </div>
          </template>
          <div style="margin-bottom: 10px;">待办事项：{{ list?.TOB线下销售价格待审批数据?.length || 0 }} 条 </div>
          <div class="card-content">
            <div v-for="item in list.TOB线下销售价格待审批数据" :key="item.id" class="card-item" @click="toPage(item)">
              <div style="width: 100%;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;">
                {{ item.nickName || '' }} {{ item.createTime ? " " + item.createTime : '' }} {{item.channel ? " "
                  +
                  price_contract_channel.find(res => res.value
                    ==
                    item.channel)?.label || '' : ''}} {{ item.customerName ? " " + item.customerName : '' }}
              </div>
              <div>
                <el-icon>
                  <ArrowRightBold />
                </el-icon>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { getIndexDetail, getUserDetail, getCostTodoList } from "@/api/index.js";
import { listMain, mainnewList } from "@/api/cost/calculation/main.js";
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permission'
const { proxy } = getCurrentInstance();
const { price_contract_channel } = proxy.useDict('price_contract_channel');
const userStore = useUserStore()
proxy.createBlobUrl(userStore.avatar)
const router = useRouter();
const loading = ref(false)
const permissionStore = usePermissionStore()
const routeMap = ref(permissionStore.routes.map(res => res.path))
const isPrice = routeMap.value.some(item => ["/priceCalculation", "/dataManagement"].includes(item))
const isCost = routeMap.value.some(item => ["/cost"].includes(item))
const isTOB = routeMap.value.some(item => ["/priceOffline"].includes(item))
console.log(isPrice, isCost, isTOB);
const typeValueMap = ref({})
const list = ref({})
const costList = ref([])
const constTotal = ref(0)
const constCopyList = ref([])
const copyLoading = ref(false)
function getList () {
  loading.value = true;
  getIndexDetail().then(res => {
    list.value = res.data
  }).finally(() => {
    loading.value = false;
  })
  getCostTodoList().then(res => {
    costList.value = res.data
  }).finally(() => {
    loading.value = false;
  })
}
// 模拟统计数据
const priceStats = ref([
  { title: '机制总数', icon: '/icon/total.png', label: '累计提交', column: '机制总数', iconbgc: '#dbeafe', },
  { title: '待提交', icon: '/icon/cslist-copy.png', label: '待提交', column: '未提交审批个数', iconbgc: '#ffedd5', },
  { title: '审批中', icon: '/icon/cs.png', label: '进行中', column: '审批中个数', iconbgc: '#f3e8ff', },
  { title: '审批通过', icon: '/icon/finish.png', label: '已完成', column: '已通过个数', iconbgc: '#dcfce7', },
  { title: '自播机制', icon: '/icon/group-line.png', label: '自播', column: '自播个数', iconbgc: '#e0e7ff', },
  { title: '达播机制', icon: '/icon/number.png', label: '达播', column: '达播个数', iconbgc: '#fee2e2', },
]);
function getDate () {
  getUserDetail().then(res => {
    typeValueMap.value = res.data
  })
}
getDate()
getList()
getmainnewList()
function toPage (row) {
  router.push({
    path: '/pricecontract/mechanism-item/mechanism/' + row.id,
  })
}
function toCostPage (item) {
  router.push({
    path: '/cost/approval-item/approval/' + item.approvalNo,
  })
}
function getmainnewList () {
  copyLoading.value = true
  mainnewList({ pageNum: 1, pageSize: 50, copy: 1 }).then(res => {
    constCopyList.value = res.rows
    constTotal.value = res.total || 0
  }).finally(() => {
    copyLoading.value = false;
  })
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .card-image {
    display: flex;
    align-items: center;
  }

  .title {
    margin-left: 10px;
    font-size: 20px;
    font-weight: bold;
    line-height: 45px;
    color: #303133;
  }
}

.card-item {
  margin: 3px 0;
  padding: 10px 70px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease-in-out;

  &:hover {
    color: #40a0ff;
    border-radius: 10px;
    box-shadow: 0 2px 8px #eff6ff;
    background-color: #eff6ff;
    transform: scale(1.05);
  }
}

.card-content {
  min-height: 15vh;
  max-height: 20vh;
  overflow-y: auto;
  overflow-x: hidden;
}

.admin-homepage {
  padding-bottom: 20px;
  box-sizing: border-box;

  @media (max-width: 768px) {
    padding: 10px;
  }
}

.user-header {
  padding: 20px;
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 8px;
  box-shadow: 0 2px 8px #eff6ff;
  border: 1px solid #eff6ff;
  background: linear-gradient(to right, #eff6ff, #f4f5ff, #f9f5ff);

  @media (max-width: 768px) {
    flex-direction: column;
  }
}

.user-info {
  display: flex;
  align-items: center;
  height: 100%;

  @media (max-width: 768px) {
    flex-direction: column;
    gap: 20px;
  }
}

.user-avatar {
  margin-right: 20px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;

  @media (max-width: 750px) {
    margin-right: 0;
    width: 120px;
    height: 120px;
  }
}

.detail-item {
  margin: 8px 0;
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #606266;

  .partClass {
    display: inline-block;
    margin-left: 10px;
    padding: 3px 8px;
    background-color: #fff;
    box-shadow: 0 2px 8px #6b6b6b1f;
    border-radius: 10px;
  }

  @media (max-width: 768px) {
    font-size: 13px;
    margin: 6px 0;
  }
}

.stat-item-tall,
.stat-item {
  display: flex;
  flex-direction: column;
  justify-content: space-evenly;
  align-items: center;
  background: #fff;
  border-radius: 8px;
  padding: 15px;
  /* box-shadow: 0 2px 8px #40a0ff1f; */
  border: 1px solid #bbbaba49;

  .stat-label {
    color: #4b5563;
    font-size: 16px;
    font-weight: 500;
  }

  .stat-title {
    padding-left: 20px;
    align-self: start;
    font-size: 14px;
    color: #6b7280;
  }

  .stat-icon {
    width: 35px;
    height: 35px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 5px;
  }
}

.stat-item-tall,
.user-info,
.stat-item {
  margin-bottom: 20px;
}

.stat-item-tall {
  height: 220px;
  display: flex;
  flex-direction: column;
  justify-content: space-evenly;
}

.stat-label {
  color: #909399;
  font-size: 14px;
  margin-bottom: 8px;

  @media (max-width: 768px) {
    font-size: 13px;
  }
}

.stat-value {
  margin-top: 20px;
  padding-left: 20px;
  align-self: start;
  font-size: 30px;
  font-weight: 600;
  color: #303133;

  @media (max-width: 768px) {
    font-size: 20px;
  }
}

@media (max-width: 992px) {
  .stat-item-tall {
    min-height: auto;
    margin-bottom: 15px;
  }

  .stats-group-col {
    margin-top: 0 !important;
  }
}

@media (max-width: 768px) {
  .el-col-xs-12 {
    width: 100%;
  }

  .stat-item {
    margin-bottom: 10px;
  }
}

::v-deep .el-avatar {
  background-color: #fff;
}
</style>