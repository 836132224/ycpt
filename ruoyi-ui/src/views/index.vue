<template>
  <div>
    <div v-for="(item, index) in routeList" :key="index" @click="toPage(item)">


      {{ item.meta.title }}

    </div>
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

<style scoped lang="scss"></style>
