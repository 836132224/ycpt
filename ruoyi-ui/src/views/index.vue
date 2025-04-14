<template>
  <div class="admin-homepage">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="12" :lg="8" class="user-col">
        <div class="user-info">
          <el-avatar :src="userStore.avatar" class="user-avatar" />
          <div class="user-details">
            <p class="detail-item">姓名: {{ userStore.userInfo.nickName }}</p>
            <p class="detail-item">手机: {{ userStore.userInfo.phonenumber }}</p>
            <p class="detail-item">部门: {{ userStore.userInfo.dept.deptName }}</p>
          </div>
        </div>
      </el-col>


      <el-col :xs="24" :sm="24" :md="12" :lg="16" class="stats-col">
        <el-row :gutter="15">
          <el-col :xs="24" :sm="24" :md="24" :lg="8">
            <div class="stat-item-tall">
              <div class="stat-label">机制总数</div>
              <div class="stat-value">{{ userStats['机制总数'] }}</div>
            </div>
          </el-col>


          <el-col :xs="24" :sm="24" :md="24" :lg="16" class="stats-group-col">
            <el-row :gutter="15">
              <el-col :xs="12" :sm="8" :md="8" :lg="8" v-for="(key, index) in otherStatsKeys" :key="index">
                <div class="stat-item">
                  <div class="stat-label">{{ key }}</div>
                  <div class="stat-value">{{ userStats[key] }}</div>
                </div>
              </el-col>
            </el-row>
          </el-col>
        </el-row>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { getUserDetail } from "@/api/index.js";
import useUserStore from '@/store/modules/user'


const userStore = useUserStore()
// 模拟统计数据
const userStats = ref({
  '机制总数': 0,
  '审批中': 0,
  '自播': 0,
  '达播': 0,
  '已通过': 0,
  '未提交审批': 0,
  '未通过': 0,
});
function getList () {
  getUserDetail().then(res => {
    userStats.value = {
      '机制总数': res.data.机制总数,
      '自播': res.data.自播个数,
      '达播': res.data.达播个数,
      '审批中': res.data.审批中个数,
      '已通过': res.data.已通过个数,
      '未提交审批': res.data.未提交审批个数,
      '未通过': res.data.未通过个数
    };
  })
}
getList()
// 计算除机制总数外的其他统计项的键
const otherStatsKeys = computed(() => {
  return Object.keys(userStats.value).filter(key => key !== '机制总数');
});
</script>

<style scoped>
.admin-homepage {
  padding: 20px;
  box-sizing: border-box;

  @media (max-width: 768px) {
    padding: 10px;
  }
}

.user-info {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  /* height: 100%; */
  min-height: 220px;
  box-shadow: 0 2px 8px #40a0ff1f;
  border: 1px solid #40a0ff49;

  @media (min-width: 992px) {
    flex-direction: row;
    align-items: flex-start;
    gap: 25px;
  }
}

.user-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 15px;


  @media (min-width: 1200px) {
    width: 120px;
    height: 120px;
  }
}

.detail-item {
  margin: 8px 0;
  font-size: 14px;
  color: #606266;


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

/* .stat-item-tall-col {
  margin-bottom: 15px;
} */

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


@media (min-width: 1600px) {
  .admin-homepage {
    max-width: 1500px;
    margin: 0 auto;
  }
}

::v-deep .el-avatar {
  background-color: #fff;
}
</style>