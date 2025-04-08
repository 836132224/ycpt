<template>
  <div class="indexPage">
    <el-row :gutter="20" style="width: 100%;">
      <el-col :span="4" v-for="(item, index) in routeList" :key="index" @click="toPage(item)">
        <div class="routerBox">
          <div class="routerBox-icon">
            <img src="@/assets/icons/live.png" alt="" style="width: 50px;height: 50px;">
          </div>
          <div class="routerBox-label">
            <div> {{ item.meta.title }}</div>
            <div></div>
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
  width: 100%;
  height: 100%;
  overflow-y: auto;
  background-color: aqua;
  box-sizing: border-box;
}

.routerBox {
  width: 100%;
  padding: 20px;
  background-color: #fff;
  border-radius: 10px;
  cursor: pointer;
  box-sizing: border-box;
  border: 1px solid #ccc;
  box-shadow: 1 1 10px #ccc;

  &-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    background-color: #a56adc;
  }


  &-label {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: flex-start;
    margin-top: 10px;
  }
}

::v-deep .el-row {
  margin-left: 0 !important;
  margin-right: 0 !important;
}
</style>
