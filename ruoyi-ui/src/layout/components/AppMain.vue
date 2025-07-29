<template>
  <div class="app-section">
    <section class="app-main">
      <router-view v-slot="{ Component, route }">
        <transition name="fade-transform" mode="out-in">
          <keep-alive :include="tagsViewStore.cachedViews">
            <component v-if="!route.meta.link" :is="Component" :key="route.path" />
          </keep-alive>
        </transition>
      </router-view>
      <iframe-toggle />
    </section>
  </div>
</template>

<script setup>
import iframeToggle from "./IframeToggle/index"
import useTagsViewStore from '@/store/modules/tagsView'

const route = useRoute()
const tagsViewStore = useTagsViewStore()

onMounted(() => {
  addIframe()
})

watch(route, (route) => {
  addIframe()
})

function addIframe () {
  if (route.meta.link) {
    useTagsViewStore().addIframeView(route)
  }
}
</script>

<style lang="scss" scoped>
.app-section {
  width: 100%;
  padding: 20px 30px;
  background-color: #f7f6f6;
  box-sizing: border-box;
}

.app-main {
  /* 50= navbar  50  */
  // min-height: calc(100vh - 90px);
  height: 100%;
  width: 100%;
  padding: 20px 30px;
  position: relative;
  overflow: hidden;
  background-color: #fff;
  box-sizing: border-box;
  border-radius: 20px;
  box-shadow: 0px 0px 0px 5 rgba(0, 0, 0, 0.3);
}

.fixed-header+.app-main {
  padding-top: 50px;
}

.hasTagsView {
  // .app-main {
  //   /* 84 = navbar + tags-view = 50 + 34 */
  //   // min-height: calc(100vh - 124px);
  // }

  .fixed-header+.app-main {
    padding-top: 104px;
  }
}
</style>

<style lang="scss">
// fix css style bug in open el-dialog
.el-popup-parent--hidden {
  .fixed-header {
    padding-right: 6px;
  }
}

::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background-color: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background-color: #c0c0c0;
  border-radius: 3px;
}
</style>
