<template>
  <router-view v-slot="{ Component }">
    <keep-alive>
      <component :is="Component" />
    </keep-alive>
  </router-view>

</template>

<script setup>

import useSettingsStore from '@/store/modules/settings'
import { handleThemeStyle } from '@/utils/theme'
import useUserStore from '@/store/modules/user'
import { ElLoading } from 'element-plus'
const userStore = useUserStore();
const route = useRoute();
const router = useRouter();
const { proxy } = getCurrentInstance();
const loading = ref()
onMounted(() => {
  nextTick(() => {
    // 初始化主题样式
    handleThemeStyle(useSettingsStore().theme)
  })
})
console.log(import.meta.env.VITE_APP_ENV);

// if (import.meta.env.VITE_APP_ENV !== 'development') {
//   console.log('当前环境----', import.meta.env.VITE_APP_ENV);
//   // 禁止键盘F12
//   document.addEventListener("keydown", function (e) {
//     if (e.key == "F12") {
//       e.preventDefault();
//     }
//   });

//   // 禁止浏览器右键
//   document.oncontextmenu = function (event) {
//     if (window.event) {
//       event = window.event
//     }
//     try {
//       var the = event.srcElement
//       if (
//         !(
//           (the.tagName == 'INPUT' && the.type.toLowerCase() == 'text') ||
//           the.tagName == 'TEXTAREA'
//         )
//       ) {
//         return false
//       }
//       return true
//     } catch (e) {
//       return false
//     }
//   }

//   // 如果进入开发者模式设置debugger，跳空白页
//   setInterval(function () {
//     var startTime = performance.now();
//     // 设置断点
//     debugger;
//     var endTime = performance.now();
//     // 设置一个阈值，例如100毫秒
//     if (endTime - startTime > 100) {
//       window.location.href = 'about:blank';
//     }
//   }, 100);
// }

</script>
<style></style>
