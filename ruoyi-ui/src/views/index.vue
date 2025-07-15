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
    <aside v-if="isPrice">
      <div class="box-header">
        <h2 style="font-weight: 600;" class="model-title">
          <div class="imgbgc">
            <img src="/public/icon/calc.png" alt="" style="width: 20px;height: 20px;">
          </div>
          直播价格测算
        </h2>
        <!-- <div class="toView" @click="toPage('priceCalculation')">查看详情
          <el-icon style="margin-left: 5px;margin-top: 3px;">
            <ArrowRight />
          </el-icon>
        </div> -->
      </div>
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
    </aside>
    <aside v-if="isCost">
      <div class="box-header">
        <h2 style="font-weight: 600;" class="model-title">
          <div class="imgbgc">
            <img src="/public/icon/cost.png" alt="" style="width: 20px;height: 20px;">
          </div>
          新品成本测算
        </h2>
        <!-- <div class="toView" @click="toPage('costCalculation')">查看详情
          <el-icon style="margin-left: 5px;margin-top: 3px;">
            <ArrowRight />
          </el-icon>
        </div> -->
      </div>
      <el-row :gutter="30">
        <el-col :xs="24" :sm="12" :md="12" :lg="12" v-for="(key, index) in costStats" :key="index">
          <div class="stat-item">
            <div class="stat-label">{{ key.title }}</div>
            <div class="stat-icon" :style="{ background: key.iconbgc }">
              <img :src="key.icon" alt="" style="width: 20px;height: 20px;">
            </div>
            <div class="stat-value">{{ costValueMap[key.column] || 0 }}</div>
            <div class="stat-title">{{ key.label }}</div>
          </div>
        </el-col>
      </el-row>
    </aside>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { getUserDetail, getUserApprovalInfo } from "@/api/index.js";
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permission'
const { proxy } = getCurrentInstance();
const userStore = useUserStore()
proxy.createBlobUrl(userStore.avatar)
const router = useRouter();
const route = useRoute();
const loading = ref(false)
const permissionStore = usePermissionStore()
const routeMap = ref(permissionStore.routes.map(res => res.path))
const isPrice = routeMap.value.some(item => ["/priceCalculation", "/dataManagement"].includes(item))
const isCost = routeMap.value.some(item => ["/cost"].includes(item))
console.log(isPrice, isCost);
// 模拟统计数据
const priceStats = ref([
  { title: '机制总数', icon: '/public/icon/total.png', label: '累计提交', column: '机制总数', iconbgc: '#dbeafe', },
  { title: '待提交', icon: '/public/icon/cslist-copy.png', label: '待提交', column: '未提交审批个数', iconbgc: '#ffedd5', },
  { title: '审批中', icon: '/public/icon/cs.png', label: '进行中', column: '审批中个数', iconbgc: '#f3e8ff', },
  { title: '审批通过', icon: '/public/icon/finish.png', label: '已完成', column: '已通过个数', iconbgc: '#dcfce7', },
  { title: '自播机制', icon: '/public/icon/group-line.png', label: '自播', column: '自播个数', iconbgc: '#e0e7ff', },
  { title: '达播机制', icon: '/public/icon/number.png', label: '达播', column: '达播个数', iconbgc: '#fee2e2', },
]);
const costStats = ref([
  { title: '待处理任务', icon: '/public/icon/cslist-copy.png', label: '待提交', column: 'ing', iconbgc: '#ffedd5', },
  { title: '已完成', icon: '/public/icon/finish.png', label: '已完成', column: 'done', iconbgc: '#dcfce7', },
]);
// （0:未发起 1:已取消 2:审批中 3:已通过 4:已拒绝）
const typeValueMap = ref({})
const costValueMap = ref({})
function getList () {
  loading.value = true;
  getUserDetail().then(res => {
    typeValueMap.value = res.data
  })
}
function getDate () {
  getUserApprovalInfo().then(res => {
    costValueMap.value = res.data
  })
}
getDate()
getList()
// 计算除机制总数外的其他统计项的键
// const otherStatsKeys = computed(() => {
//   return userStats.value.filter(item => item.label !== '机制总数')
// });
// const totalStatsKeys = computed(() => {
//   return userStats.value.filter(item => item.label === '机制总数')
// });

function toPage (type) {
  if (type === 'priceCalculation') router.push({ path: '/priceCalculation/liveBroadcast' })
  if (type === 'costCalculation') router.push({ path: '/cost/product' })
  // if (row.typeValue === 'total') {
  //   router.push({ path: '/priceCalculation/liveBroadcast' })
  //   return
  // }
  // if (row.typeValue === 'collab') {
  //   router.push({ path: '/priceCalculation/liveBroadcast', query: { activeName: '0' } })
  //   return
  // }
  // if (row.typeValue === 'self') {
  //   router.push({ path: '/priceCalculation/liveBroadcast', query: { activeName: '1' } })
  //   return
  // }
  // if (row.typeValue !== 'collab' && row.typeValue !== 'self' && row.typeValue !== 'total') {
  //   let hasSelf = false;
  //   let hasCollab = false;
  //   userStats.value.forEach(item => {
  //     if (item.typeValue === 'collab' && item.value > 0) {
  //       hasCollab = true;
  //     } else if (item.typeValue === 'self' && item.value > 0) {
  //       hasSelf = true;
  //     }
  //   });
  //   if (hasCollab) {
  //     router.push({ path: '/priceCalculation/liveBroadcast', query: { typeValue: row.typeValue, activeName: '0' } })
  //   } else if (hasSelf) {
  //     router.push({ path: '/priceCalculation/liveBroadcast', query: { typeValue: row.typeValue, activeName: '1' } })
  //   } else if (hasCollab && hasSelf) {
  //     router.push({ path: '/priceCalculation/liveBroadcast', query: { typeValue: row.typeValue, activeName: '0' } })
  //   } else {
  //     router.push({ path: '/priceCalculation/liveBroadcast' })
  //   }
  // }
}
</script>

<style scoped>
.admin-homepage {
  padding: 20px;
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

.box-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .toView {
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    color: #40a0ff;
  }

  .model-title {
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .imgbgc {
    width: 35px;
    height: 35px;
    margin-right: 15px;
    background-color: #dbeafe;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 5px;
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
  box-shadow: 0 2px 8px #40a0ff1f;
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

  &:hover {
    transform: translateY(-2px);
    transition: transform 0.3s;
    /* border: 1px solid #40a0ff; */
    box-shadow: 0 2px 8px #40a0ff91;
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

aside {
  margin-top: 30px;
  background-color: #fff;
  border: 1px solid #a9a9aa36;
  border-radius: 10px;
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