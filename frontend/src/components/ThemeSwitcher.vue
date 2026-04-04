<template>
  <el-dropdown trigger="click" @command="handleThemeChange">
    <div class="theme-switcher">
      <el-icon :size="20"><MagicStick /></el-icon>
    </div>
    <template #dropdown>
      <el-dropdown-menu>
        <div class="theme-menu-header">选择主题</div>
        <el-dropdown-item
          v-for="(theme, key) in themes"
          :key="key"
          :command="key"
          :class="{ active: currentTheme === key }"
        >
          <div class="theme-option">
            <div class="theme-preview" :style="{ background: theme.primary }" />
            <span>{{ theme.name }}</span>
            <el-icon v-if="currentTheme === key" class="check-icon"><Check /></el-icon>
          </div>
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { MagicStick, Check } from '@element-plus/icons-vue'
import { themes, getCurrentTheme, applyTheme } from '@/utils/theme'

const currentTheme = ref('')

onMounted(() => {
  currentTheme.value = getCurrentTheme()
})

function handleThemeChange(themeKey) {
  currentTheme.value = themeKey
  applyTheme(themeKey)
}
</script>

<style scoped>
.theme-switcher {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  cursor: pointer;
  color: var(--text-secondary);
  transition: all 0.3s ease;
}

.theme-switcher:hover {
  background: color-mix(in srgb, var(--text-primary), transparent 96%);
  color: var(--color-accent);
}

.theme-menu-header {
  padding: 12px 16px 8px;
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.theme-option {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 180px;
}

.theme-preview {
  width: 16px;
  height: 16px;
  border-radius: 4px;
  flex-shrink: 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.check-icon {
  margin-left: auto;
  color: var(--color-primary);
}

:deep(.el-dropdown-menu__item) {
  padding: 8px 12px;
  background: var(--bg-card);
}

:deep(.el-dropdown-menu__item.active) {
  background: color-mix(in srgb, var(--color-accent), transparent 90%);
}

:deep(.el-dropdown-menu__item:hover) {
  background: color-mix(in srgb, var(--text-primary), transparent 98%);
}

:deep(.el-dropdown-menu) {
  background: var(--bg-card);
  border-color: var(--border-color);
}
</style>
