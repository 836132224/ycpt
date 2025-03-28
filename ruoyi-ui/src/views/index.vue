<template>
  <div>




  </div>
</template>

<script setup name="Index">
import { computed } from "vue";
import usePermissionStore from '@/store/modules/permission'

const route = useRoute();

const permissionStore = usePermissionStore()

const sidebarRouters = computed(() => permissionStore.sidebarRouters);
const propsRouters = ref([])
propsRouters.value = sidebarRouters.value.filter(item => item.path != '')
console.log(propsRouters.value);

</script>

<style scoped lang="scss"></style>
