<template>

  <div>



    <el-tabs v-model="activeName">


      <el-tab-pane :label="item.calculation_type_name" :name="item.calculation_type_name" v-for="item in tabrouter"
        :key="item.calculation_type_route">
        <!-- <Datapodtable></Datapodtable> -->


      </el-tab-pane>


    </el-tabs>

    <div v-if="activeName == '达播'">
      <Datapodtable></Datapodtable>
    </div>

    <div v-if="activeName == '自播'">
      <Selfplaytable></Selfplaytable>
    </div>
    <div v-if="activeName == '线下'">
      <el-empty description="暂未开发" />
    </div>


    <div v-if="activeName == '运营'">
      <el-empty description="暂未开发" />
    </div>

  </div>

</template>

<script setup>
import { onMounted, ref } from "vue"
import calculate from "@/store/calculate"
import Selfplaytable from "@/views/calculate/routerview/components/Selfplaytable.vue"
import Datapodtable from "@/views/calculate/routerview/components/Datapodtable.vue"
const activeName = ref("达播")
const tabrouter = ref([])
const store = calculate()
onMounted(() => {
  getauth()
})

const getauth = async () => {
  store.loading = true
  tabrouter.value = JSON.parse(window.sessionStorage.getItem("jurisdiction"))

  store.loading = false
}

</script>

<style lang="scss" scoped></style>