<template>
  <div class="indexPage">
    <el-row :gutter="20" style="width: 100%;">
      <el-col :span="4" v-for="(item, index) in routeList" :key="index" @click="toPage(item)"
        style="display: flex;justify-content: center;">
        <div class="routerBox">
          <div class="routerBox-icon">
            <img src="@/assets/icons/live.png" alt="" style="width: 40px;height:35px;">
          </div>
          <div class="routerBox-label">
            <div class="routerBox-label-title"> {{ item.meta.title }}</div>
            <div class="routerBox-label-info">限达播、线下、店铺/自播的大型IP活动，走外部审批</div>
          </div>
        </div>
      </el-col>
    </el-row>

  </div>
</template>

<script setup name="Index">
import { getRouters } from '@/api/menu'
import { computed } from "vue";
import usePermissionStore from '@/store/modules/permission'

const route = useRoute();
const router = useRouter();

const permissionStore = usePermissionStore()
const routeList = ref([])
const sidebarRouters = computed(() => permissionStore.sidebarRouters);
const propsRouters = ref([])
propsRouters.value = sidebarRouters.value.filter(item => item.path != '')
console.log(propsRouters.value);
function getList () {
  getRouters().then(res => {
    routeList.value = res.data
  })
}
getList()
function toPage (item) {
  router.push({ path: item.path + '/' + item.children[0].path })
}
</script>

<style scoped lang="scss">
.indexPage {
  padding-top: 10px;
  width: 100%;
  height: 100%;
  overflow-y: auto;
  box-sizing: border-box;
}

.routerBox {
  width: 60%;
  padding-top: 40px;
  background-color: #fff;
  border-radius: 10px;
  cursor: pointer;
  box-sizing: border-box;
  border: 1px solid #c5e2ff;
  box-shadow: 6px 6px 10px 5px #c5e2ff2a;
  display: flex;
  flex-direction: column;
  align-items: center;

  &-icon {
    width: 80px;
    height: 80px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #a56adc;
    border-radius: 10px;
  }

  &-label {
    padding: 40px 20px;
    padding-top: 10px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: flex-start;
    margin-top: 50px;
    height: 180px;

    &-title {
      font-size: 20px;
      font-weight: 600;
      color: #409eff;
    }

    &-info {
      text-indent: 1em;
      line-height: 1.5em;
      margin-top: 10px;
    }
  }
}

.routerBox:hover {
  transform: translateY(-5px);
  transition: all 0.3s ease-in-out;
  border: 1px solid #409eff;

  .routerBox-icon {
    transform: scale(1.1);
    transition: all 0.3s ease-in-out;
  }

  .routerBox-label {
    background-image: linear-gradient(-135deg, #40a0ff50, #40a0ff0e, #40a0ff0e, #40a0ff50);
  }

  .routerBox-label-info {
    color: #409eff;
  }
}

::v-deep .el-row {
  margin-left: 0 !important;
  margin-right: 0 !important;
}
</style>
