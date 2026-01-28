<template>
  <div class="iframe-container">
    <div class="iframe-wrapper">
      <iframe ref="iframeRef" :src="iframeSrc" :title="title" frameborder="0" class="iframe-content"
        @load="onIframeLoad" @error="onIframeError" />
    </div>
    <div v-if="loading" class="iframe-loading">
      <el-icon class="is-loading">
        <Loading />
      </el-icon>
      <span>正在加载...</span>
    </div>
    <div v-if="error" class="iframe-error">
      <el-result icon="error" title="加载失败" :sub-title="errorMessage">
        <template #extra>
          <el-button type="primary" @click="reload">重新加载</el-button>
        </template>
      </el-result>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Loading } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'
import { encrypt } from '@/utils/jsencrypt'

const route = useRoute()
const router = useRouter()

// 响应式数据
const iframeRef = ref(null)
const loading = ref(true)
const error = ref(false)
const errorMessage = ref('')

// 从路由参数或查询参数获取实际路径
const actualPath = computed(() => {
  // 方式1：从params获取
  // return route.params.path || ''

  // 方式2：从query获取（推荐）
  return route.query.url || route.fullPath
})

const title = computed(() => {
  return route.meta.title || '外部系统'
})

const iframeSrc = computed(() => {
  // 如果是从查询参数获取的完整URL
  if (route.query.url) {
    return route.query.url
  }
  let baseUrl = ''
  // 否则使用本地代理方式
  if (import.meta.env.VITE_APP_ENV === 'development') {
    baseUrl = 'http://localhost:81'
  } else if (import.meta.env.VITE_APP_ENV === 'production') {
    console.log(window.location, 'window.location.href');
    if (window.location.href.includes('pricetest.xajuzi.com')) baseUrl = 'https://pricetest.xajuzi.com/flowabletest'
    if (window.location.href.includes('yc.xajuzi.com')) baseUrl = 'https://yc.xajuzi.com/flowabletest'
  }
  let fullPath = actualPath.value

  // 移除重复的baseUrl
  if (fullPath.startsWith('/workflow')) {
    return `${baseUrl}${fullPath}`
  }

  // 如果没有配置URL
  if (!fullPath) {
    error.value = true
    errorMessage.value = '未配置外部链接'
    return ''
  }

  // 携带token跳转
  const token = getToken()
  if (token) {
    try {
      const encryptedToken = encrypt(token)
      const separator = fullPath.includes('?') ? '&' : '?'
      return `${baseUrl}${fullPath}${separator}token=${encodeURIComponent(encryptedToken)}`
    } catch (e) {
      console.error('加密失败:', e)
      return `${baseUrl}${fullPath}`
    }
  }

  return `${baseUrl}${fullPath}`
})

// 方法
const onIframeLoad = () => {
  loading.value = false
  error.value = false

  // 尝试与iframe通信
  setTimeout(() => {
    sendTokenToIframe()
  }, 500)
}

const onIframeError = (e) => {
  loading.value = false
  error.value = true
  errorMessage.value = '加载外部页面失败，请检查网络连接'
  console.error('iframe加载错误:', e)
}

const reload = () => {
  if (iframeRef.value) {
    loading.value = true
    error.value = false
    iframeRef.value.contentWindow.location.reload()
  }
}

// 向iframe发送token
const sendTokenToIframe = () => {
  if (!iframeRef.value || !iframeRef.value.contentWindow) return

  const token = getToken()
  if (token) {
    try {
      iframeRef.value.contentWindow.postMessage({
        type: 'RUIYI_TOKEN',
        token: token,
        timestamp: Date.now()
      }, '*')
    } catch (e) {
      console.error('postMessage失败:', e)
    }
  }
}

// 监听路由变化
watch(() => route, () => {
  if (route.meta.isExternal) {
    loading.value = true
    error.value = false
  }
}, { immediate: true, deep: true })

// 监听iframe消息
const handleMessage = (event) => {
  // 验证消息来源（可选）
  // if (event.origin !== '目标域名') return

  const data = event.data
  switch (data.type) {
    case 'NEED_TOKEN':
      sendTokenToIframe()
      break
    case 'REDIRECT_TO_LOGIN':
      // 如果外部系统要求重新登录
      router.push('/login')
      break
    case 'CLOSE_IFRAME':
      // 如果外部系统要求关闭iframe
      router.back()
      break
  }
}

onMounted(() => {
  // 添加消息监听
  window.addEventListener('message', handleMessage)


})

// 组件销毁前清理
onUnmounted(() => {
  window.removeEventListener('message', handleMessage)

})
</script>

<style scoped>
.iframe-container {
  width: 98vw;
  height: 85vh;
  position: relative;
}

.iframe-header {
  padding: 0 20px;
  height: 50px;
  display: flex;
  align-items: center;
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.iframe-wrapper {
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.iframe-content {
  width: 100%;
  height: 100%;
  border: none;
  background-color: #fff;
}

.iframe-loading {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  /* position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%); */
  text-align: center;
  color: #909399;
}

.iframe-loading .el-icon {
  font-size: 24px;
  margin-bottom: 10px;
  display: block;
}

.iframe-error {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100%;
  max-width: 400px;
}
</style>