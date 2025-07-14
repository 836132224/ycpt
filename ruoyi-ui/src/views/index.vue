<template>
  <div class="admin-homepage">
    <header class="user-header">
      <div class="user-info">
        <el-avatar :src="userStore.avatar" class="user-avatar" />
        <div class="user-details">
          <h1 style="font-weight: 600;">欢迎回来， {{ userStore.userInfo.nickName }}</h1>
          <p class="detail-item">部门：
            <el-tag class="mx-1" effect="light" round>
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
    <aside>
      <el-row :gutter="15">
        <!-- @click="toPage(key)" -->
        <el-col :xs="12" :sm="8" :md="4" :lg="4" v-for="(key, index) in userStats" :key="index">
          <div class="stat-item">
            <div class="stat-label">{{ key.label }}</div>
            <div class="stat-value">{{ key.value }}</div>
          </div>
        </el-col>
      </el-row>
    </aside>
    <!-- <el-col :xs="24" :sm="24" :md="12" :lg="16" class="stats-col" v-loading="loading" v-if="isPrice">
      <el-row :gutter="15">
        <el-col :xs="24" :sm="24" :md="24" :lg="8">
          <div class="stat-item-tall" @click="toPage(totalStatsKeys[0])">
            <div class="stat-label">机制总数</div>
            <div class="stat-value">{{ totalStatsKeys[0]?.value }}</div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="24" :md="24" :lg="16" class="stats-group-col">
          <el-row :gutter="15">
            <el-col :xs="12" :sm="8" :md="8" :lg="8" v-for="(key, index) in userStats" :key="index">
              <div class="stat-item" @click="toPage(key)">
                <div class="stat-label">{{ key.label }}</div>
                <div class="stat-value">{{ key.value }}</div>
              </div>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
    </el-col> -->
    <!--   <el-col :xs="24" :sm="24" :md="12" :lg="16" class="stats-col" v-if="!isPrice"></el-col> -->

  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { getUserDetail } from "@/api/index.js";
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permission'

const router = useRouter();
const route = useRoute();
const loading = ref(false)
const userStore = useUserStore()
const permissionStore = usePermissionStore()


const routeMap = ref(permissionStore.routes.map(res => res.path))
const isPrice = routeMap.value.some(item => ["/priceCalculation", "/dataManagement"].includes(item))
console.log(isPrice);
// 模拟统计数据
const userStats = ref([]);
const labelMap = {
  '机制总数': '机制总数',
  '自播个数': '自播',
  '达播个数': '达播',
  '审批中个数': '审批中',
  '已通过个数': '审批已通过',
  '未提交审批个数': '审批未提交',
  '未通过个数': '审批已拒绝'
}
// （0:未发起 1:已取消 2:审批中 3:已通过 4:已拒绝）
const typeValueMap = {
  '机制总数': 'total',
  '自播': 'self',
  '达播': 'collab',
  '审批中': 2,
  '审批已通过': 3,
  '审批未提交': 0,
  '审批已拒绝': 4
};
function getList () {
  loading.value = true;
  getUserDetail().then(res => {
    for (const key in res.data) {
      if (res.data.hasOwnProperty(key)) {
        const label = labelMap[key];
        const value = res.data[key];
        const typeValue = typeValueMap[label]; // 假设根据label获取typeValue
        userStats.value.push({ label, value, typeValue });
      }
      loading.value = false;
    }
  })
}
getList()
// 计算除机制总数外的其他统计项的键
// const otherStatsKeys = computed(() => {
//   return userStats.value.filter(item => item.label !== '机制总数')
// });
// const totalStatsKeys = computed(() => {
//   return userStats.value.filter(item => item.label === '机制总数')
// });

function toPage (row) {
  if (row.typeValue === 'total') {
    router.push({ path: '/priceCalculation/liveBroadcast' })
    return
  }
  if (row.typeValue === 'collab') {
    router.push({ path: '/priceCalculation/liveBroadcast', query: { activeName: '0' } })
    return
  }
  if (row.typeValue === 'self') {
    router.push({ path: '/priceCalculation/liveBroadcast', query: { activeName: '1' } })
    return
  }
  if (row.typeValue !== 'collab' && row.typeValue !== 'self' && row.typeValue !== 'total') {
    let hasSelf = false;
    let hasCollab = false;
    userStats.value.forEach(item => {
      if (item.typeValue === 'collab' && item.value > 0) {
        hasCollab = true;
      } else if (item.typeValue === 'self' && item.value > 0) {
        hasSelf = true;
      }
    });
    if (hasCollab) {
      router.push({ path: '/priceCalculation/liveBroadcast', query: { typeValue: row.typeValue, activeName: '0' } })
    } else if (hasSelf) {
      router.push({ path: '/priceCalculation/liveBroadcast', query: { typeValue: row.typeValue, activeName: '1' } })
    } else if (hasCollab && hasSelf) {
      router.push({ path: '/priceCalculation/liveBroadcast', query: { typeValue: row.typeValue, activeName: '0' } })
    } else {
      router.push({ path: '/priceCalculation/liveBroadcast' })
    }
  }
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

  @media (min-width: 1200px) {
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
  height: 100px;
  display: flex;
  flex-direction: column;
  justify-content: space-evenly;
  align-items: center;
  background: #fff;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 8px #40a0ff1f;
  border: 1px solid #40a0ff49;

  &:hover {
    transform: translateY(-2px);
    transition: transform 0.3s;
    border: 1px solid #40a0ff;
    box-shadow: 0 2px 8px #40a0ff91;
    background-color: #40a0ff38;

    .stat-label {
      color: #40a0ff;
    }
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
  font-size: 24px;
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