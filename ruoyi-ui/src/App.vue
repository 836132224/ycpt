<template>
  <router-view />
</template>

<script setup>

import useSettingsStore from '@/store/modules/settings'
import { handleThemeStyle } from '@/utils/theme'
import useUserStore from '@/store/modules/user'

const userStore = useUserStore();
const route = useRoute();
const router = useRouter();
onMounted(() => {
  nextTick(() => {
    // 初始化主题样式
    handleThemeStyle(useSettingsStore().theme)

    const res = window.navigator.userAgent.match(/Lark/i)?.[0] === "Lark"
    if (res) {
      window.h5sdk.error(err => {
        throw ('h5sdk error:', JSON.stringify(err));
      });
      // 通过ready接口确认环境准备就绪后才能调用API
      window.h5sdk.ready(() => {
        console.log("window.h5sdk.ready");
        tt.requestAccess({
          scopeList: ["contact:user.base:readonly"],
          appID: "cli_a76b450c2fe3100c", // 网页应用必传
          async success (res) {
            userStore.feishuLogin(res).then(() => {
              const query = route.query;
              const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
                if (cur !== "redirect") {
                  acc[cur] = query[cur];
                }
                return acc;
              }, {});
              router.push({ path: redirect.value || "/", query: otherQueryParams });
            }).catch(() => {
              loading.value = false;
            });
          },
          fail (res) {
            console.log(`requestAccess fail: ${JSON.stringify(res)}`);
          },
        });
      });
    }
  })
})
</script>
