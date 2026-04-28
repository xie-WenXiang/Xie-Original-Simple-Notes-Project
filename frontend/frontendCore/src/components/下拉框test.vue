<template>
  <div class="custom-select" :class="{ 'is-open': isOpen }" ref="selectWrapper">
    <!-- 显示当前选项 -->
    <div class="select-display" @click="toggleDropdown">
      <span>{{ displayText }}</span>
      <span class="arrow">▼</span>
    </div>
    
    <!-- 下拉选项 -->
    <div v-if="isOpen" class="dropdown-menu">
      <div 
        v-for="option in options" 
        :key="option.value"
        class="dropdown-item"
        :class="{ 'selected': keywordType === option.value }"
        @click="selectOption(option.value)"
      >
        {{ option.label }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'

const isOpen = ref(false)
const keywordType = ref('title')
const selectWrapper = ref(null)

// 选项配置
const options = [
  { value: 'title', label: '标题搜索' },
  { value: 'content', label: '内容搜索' }
]

// 计算显示的文本
const displayText = computed(() => {
  const option = options.find(opt => opt.value === keywordType.value)
  return option ? option.label : '请选择'
})

// 切换下拉框
const toggleDropdown = () => {
  isOpen.value = !isOpen.value
}

// 选择选项
const selectOption = (value) => {
  keywordType.value = value
  isOpen.value = false
  // 可以在这里触发搜索
  searchByKeyword()
}

// 点击外部关闭下拉框
const handleClickOutside = (event) => {
  if (selectWrapper.value && !selectWrapper.value.contains(event.target)) {
    isOpen.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.custom-select {
  position: relative;
  min-width: 90px;
  cursor: pointer;
  user-select: none;
}

/* 显示区域 */
.select-display {
  padding: 0 20px 0 8px;
  height: 28px;
  line-height: 28px;
  font-size: 14px;
  font-weight: 500;
  color: #c396f1;
  background: white;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: all 0.3s ease;
}

.select-display:hover {
  color: #8bb9ea;
  background: #f8f9fa;
}

.custom-select.is-open .select-display {
  color: #8bb9ea;
  background: #f0f7ff;
  border-color: #8bb9ea;
}

/* 箭头 */
.arrow {
  font-size: 10px;
  margin-left: 4px;
  transition: transform 0.3s;
  color: #c396f1;
}

.custom-select.is-open .arrow {
  transform: rotate(180deg);
  color: #8bb9ea;
}

/* 下拉菜单 */
.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  margin-top: 4px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  overflow: hidden;
  animation: slideDown 0.2s ease;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 下拉选项 */
.dropdown-item {
  padding: 8px 12px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
}

.dropdown-item:hover {
  background: linear-gradient(135deg, #f0f8ff 0%, #e8f4ff 100%);
  color: #8bb9ea;
}

.dropdown-item.selected {
  background: linear-gradient(135deg, #8bb9ea 0%, #c396f1 100%);
  color: white;
  font-weight: 500;
  position: relative;
}

/* 选中标记 */
.dropdown-item.selected::before {
  content: "✓";
  margin-right: 6px;
  font-size: 12px;
}
</style>