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
    <el-row :gutter="20" style="width: 100%;margin:10px 0; margin-left: 0px;margin-right: 0px;" v-loading="loading">
      <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24" v-if="isPrice" style="margin: 10px 0;">
        <el-card style="width: 100%;">
          <template #header>
            <div class="card-header">
              <div class="card-image">
                <img src="/icon/calc.png" alt="" style="width: 20px;height: 20px;">
                <div class="title">直播价格测算</div>
              </div>
              <div style="display: flex;flex-direction: column;align-items: center;">
                <div style="font-size: 14px;color: #6b7280;">已提交</div>
                <div style="margin-top: 8px;color: #2563eb;">{{ list?.电商价格管理系统已提交机制数 }}</div>
              </div>
            </div>
          </template>
          <div style="margin-bottom: 10px;">待办事项：{{ list?.电商价格待审批数据?.length || 0 }} 条 </div>
          <div class="card-content">
            <div v-for="item in list.电商价格待审批数据" :key="item.id" class="card-item"
              @click="toPage('/priceCalculation/watchView', 'mechanismId', item)">
              <div style="width: 100%;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;">
                {{ item.nickName || '' }} {{ item.createTime ? " " + item.createTime : '' }} {{ item.activityName ? " "
                  +
                  item.activityName : '' }}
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
    <el-row :gutter="20" style="width: 100%;margin:10px 0; margin-left: 0px;margin-right: 0px;" v-loading="loading">
      <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24" v-if="isCost" style="margin: 10px 0;">
        <el-card style="width: 100%;">
          <template #header>
            <div class="card-header">
              <div class="card-image">
                <img src="/icon/calc.png" alt="" style="width: 20px;height: 20px;">
                <div class="title">成本价格测算</div>
              </div>
              <div style="display: flex;flex-direction: column;align-items: center;">
                <div style="font-size: 14px;color: #6b7280;">已提交</div>
                <div style="margin-top: 8px;color: #2563eb;">{{ list?.成本测算系统已提交审批数 || 0 }}</div>
              </div>
            </div>
          </template>
          <div style="margin-bottom: 10px;">待办事项：{{ list?.成本测算待审批数据?.length || 0 }} 条 </div>
          <div class="card-content">
            <div v-for="item in list.成本测算待审批数据" :key="item.id" class="card-item"
              @click="toPage('/cost/calculation', 'approvalNo', item)">
              <div style="width: 100%;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;">
                {{ item.nickName || '' }} {{ item.createTime ? " " + item.createTime : '' }} {{ item.productName ? " "
                  +
                  item.productName : '' }}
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
    <el-row :gutter="20" style="width: 100%;margin:10px 0; margin-left: 0px;margin-right: 0px;" v-loading="loading">
      <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24" v-if="isTOB" style="margin: 10px 0;">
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
            <div v-for="item in list.TOB线下销售价格待审批数据" :key="item.id" class="card-item"
              @click="toPage('/pricecontract/mechanism-item/mechanism/', '', item)">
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
import { getIndexDetail } from "@/api/index.js";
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
const list = ref({})
function getList () {
  loading.value = true;
  getIndexDetail().then(res => {
    console.log(res.data);
    list.value = res.data
  }).finally(() => {
    loading.value = false;
  })
}
getList()
function toPage (type, item, row) {
  if (item) {
    router.push({
      path: type,
      query: {
        [item]: item === 'approvalNo' ? row[item] : row.id
      }
    })
  } else {
    router.push({
      path: type + row.id,
    })
  }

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

::v-deep .el-avatar {
  background-color: #fff;
}
</style>