<template>
  <div class="notfound-container">
    <h1>404</h1>
    <p>抱歉，您访问的页面不存在。</p>
    <button @click="goHome">返回首页</button>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
function goHome() {
  router.push('/products')
}
</script>

<style scoped>
.notfound-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 60vh;
  color: var(--text-color, #333);
}
.notfound-container h1 {
  font-size: 64px;
  margin: 0 0 8px 0;
}
.notfound-container p {
  margin: 0 0 16px 0;
}
.notfound-container button {
  padding: 8px 16px;
  border: none;
  background: #409eff;
  color: #fff;
  border-radius: 4px;
  cursor: pointer;
}
</style>
