<template>
  <div class="admin-homepage">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="12" :lg="8" class="user-col">
        <div class="user-info">
          <el-avatar :src="userStore.avatar" class="user-avatar" />
          <div class="user-details">
            <p class="detail-item">姓名: {{ userStore.name }}</p>
            <p class="detail-item">手机: {{ userStore.userInfo.phonenumber }}</p>
            <p class="detail-item">部门: {{ userStore.userInfo.dept.deptName }}</p>
          </div>
        </div>
      </el-col>


      <el-col :xs="24" :sm="24" :md="12" :lg="16" class="stats-col">
        <el-row :gutter="15">

          <el-col :xs="24" :sm="24" :md="24" :lg="8" class="stat-item-tall-col">
            <div class="stat-item-tall">
              <p class="stat-label">机制总数</p>
              <p class="stat-value">{{ userStats['机制总数'] }}</p>
            </div>
          </el-col>


          <el-col :xs="24" :sm="24" :md="24" :lg="16" class="stats-group-col">
            <el-row :gutter="15">
              <el-col :xs="12" :sm="8" :md="8" :lg="8" v-for="(key, index) in otherStatsKeys" :key="index">
                <div class="stat-item">
                  <p class="stat-label">{{ key }}</p>
                  <p class="stat-value">{{ userStats[key] }}</p>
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
console.log(userStore);
// 模拟用户数据
const user = ref({
  avatar: 'https://picsum.photos/50/50',
  name: '张三',
  phone: '13800138000',
  department: '技术部'
});

// 模拟统计数据
const userStats = ref({});
function getList () {
  getUserDetail().then(res => {
    userStats.value = res.data;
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
  height: 100%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);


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
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 15px;
  height: 100%;

  &:hover {
    transform: translateY(-2px);
    transition: transform 0.3s;
  }
}

.stat-item-tall {
  min-height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: center;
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

.stat-item-tall-col {
  margin-bottom: 15px;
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


@media (min-width: 1600px) {
  .admin-homepage {
    max-width: 1500px;
    margin: 0 auto;
  }
}
</style>