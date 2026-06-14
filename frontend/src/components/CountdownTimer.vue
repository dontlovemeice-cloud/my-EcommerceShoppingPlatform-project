<template>
  <div class="countdown-timer">
    <el-tag type="info">活动倒计时</el-tag>
    <span class="time">{{ displayTime }}</span>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  endTime: { type: String, required: true }
})

const remaining = ref(0)
let intervalId = null

const updateRemaining = () => {
  const end = new Date(props.endTime).getTime()
  const diff = Math.max(0, end - Date.now())
  remaining.value = Math.floor(diff / 1000)
}

const displayTime = computed(() => {
  if (remaining.value <= 0) {
    return '活动已结束'
  }
  const hh = String(Math.floor(remaining.value / 3600)).padStart(2, '0')
  const mm = String(Math.floor((remaining.value % 3600) / 60)).padStart(2, '0')
  const ss = String(remaining.value % 60).padStart(2, '0')
  return `${hh}:${mm}:${ss}`
})

watch(() => props.endTime, updateRemaining, { immediate: true })

onMounted(() => {
  updateRemaining()
  intervalId = setInterval(updateRemaining, 1000)
})

onUnmounted(() => {
  clearInterval(intervalId)
})
</script>

<style scoped>
.countdown-timer {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
}

.time {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 600;
}
</style>
