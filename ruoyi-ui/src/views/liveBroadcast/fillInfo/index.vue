<template>
  <div>
    {{ route.meta.title }}
  </div>
</template>

<script setup>
const route = useRoute()
const router = useRouter()
route.meta.title

</script>

<style scoped lang="scss"></style>
