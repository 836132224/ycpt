<template>
  <div class="box" v-loading="store.loading">

    <div class="menu">
      <el-menu :default-active="store.activeIndex2" class="el-menu-demo" mode="horizontal"
        background-color="rgb(33,39,50)" text-color="#fff" active-text-color="#ffd04b" @select="handleSelect">
        <el-menu-item index="/calculate/histories"> 首页 </el-menu-item>
        <el-sub-menu index="2" @click.prevent.stop>
          <template #title>信息填报</template>
          <el-menu-item :index="item.calculation_type_route" v-for="item in tabrouter"
            :key="item.calculation_type_route">
            {{ item.calculation_type_name }}
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
      <div class="back">
        <el-button role="button" tabindex="0" color="ffd04b" style="color: #fff;" v-envfeishu
          @click="handleSelect('/home')">返回</el-button>
      </div>
    </div>
    <div class="routerview" ref="routerview">
      <router-view></router-view>
    </div>

  </div>
</template>
<script setup>
import { ref, onMounted, watchEffect, watch } from 'vue'
import { useRouter, useRoute } from "vue-router"
import calculate from "@/store/calculate"
import usemyuser from "@/hooks/usemyuser.js"
import { getAvailableStorageSize } from "@/utils"
import { postAcion } from "@/api/api"
const store = calculate()
const Router = useRouter()
const routerview = ref(null)
const Route = useRoute()
const tabrouter = ref([])
const handleSelect = (key, keyPath) => {
  routerview.value.classList.remove('animate__animated', 'animate__fadeIn', 'animate__delay-0s');
  let tiem = setTimeout(() => {
    routerview.value.classList.add('animate__animated', 'animate__fadeIn', 'animate__delay-0s');
    Router.push(key)
    clearTimeout(tiem);
  }, 0);
}

onMounted(() => {
  getauth()


})
const getauth = async () => {
  store.loading = true
  tabrouter.value = JSON.parse(window.sessionStorage.getItem("jurisdiction"))  // 获取权限
  store.loading = false
}
watchEffect(() => {
  store.getActiveIndex2(Route.path)
})


</script>
<style scoped lang="scss">
.box {
  background: #f7f6f6;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;

  .routerview {
    margin: 18px;
    background: #fff;
    border-radius: 2%;
    padding: 20px;
    overflow: hidden;
    overflow-y: auto;
  }
}

/* 适配PC设备的媒体查询 */
@media (min-width: 600px) {
  .back {
    position: absolute;
    right: 50px;
    top: 17px;
  }
}

/* 适配移动设备的媒体查询 */
@media (max-width: 600px) {
  .menu {
    //  padding-top: 1rem ;
  }

  .back {
    display: none;
  }
}
</style>