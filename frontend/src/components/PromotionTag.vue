<template>
  <div class="promotion-tag">
    <el-tag :type="type">{{ label }}</el-tag>
    <span class="promo-text">{{ description }}</span>
  </div>
</template>

<script setup>
const props = defineProps({
  label: { type: String, default: '' },
  type: { type: String, default: 'success' },
  description: { type: String, default: '' }
})
</script>

<style scoped>
.promotion-tag {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
}

.promo-text {
  color: #909399;
  line-height: 1.6;
}
</style>
