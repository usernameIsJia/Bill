<template>
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
</template>

<script setup>
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
</script>

<style>
/* 主题变量默认值 (赛博朋克主题) */
:root {
  --color-primary: #06b6d4;
  --color-success: #10b981;
  --color-warning: #f59e0b;
  --color-danger: #ef4444;
  --color-info: #3b82f6;
  --bg-dark: #0f172a;
  --bg-card: #1e293b;
  --text-primary: #f1f5f9;
  --text-secondary: #94a3b8;
  --border-color: rgba(255, 255, 255, 0.06);
  --color-accent: #7dd3fc;
}

#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  background: var(--bg-dark);
  min-height: 100vh;
  transition: background-color 0.3s ease;
}

html, body {
  margin: 0;
  padding: 0;
  background: var(--bg-dark);
  transition: background-color 0.3s ease;
}

/* Element Plus 主题覆盖 */
.el-button--primary {
  --el-button-bg-color: var(--color-primary);
  --el-button-border-color: var(--color-primary);
  --el-button-hover-bg-color: color-mix(in srgb, var(--color-primary), transparent 20%);
  --el-button-active-bg-color: color-mix(in srgb, var(--color-primary), black 10%);
}

.el-tag {
  --el-tag-bg-color: color-mix(in srgb, var(--color-primary), transparent 90%);
  --el-tag-border-color: color-mix(in srgb, var(--color-primary), transparent 70%);
  --el-tag-text-color: var(--color-primary);
}

.el-tag--danger {
  --el-tag-bg-color: color-mix(in srgb, var(--color-danger), transparent 90%);
  --el-tag-border-color: color-mix(in srgb, var(--color-danger), transparent 70%);
  --el-tag-text-color: var(--color-danger);
}

.el-tag--success {
  --el-tag-bg-color: color-mix(in srgb, var(--color-success), transparent 90%);
  --el-tag-border-color: color-mix(in srgb, var(--color-success), transparent 70%);
  --el-tag-text-color: var(--color-success);
}

.el-tag--warning {
  --el-tag-bg-color: color-mix(in srgb, var(--color-warning), transparent 90%);
  --el-tag-border-color: color-mix(in srgb, var(--color-warning), transparent 70%);
  --el-tag-text-color: var(--color-warning);
}

/* 全局文本颜色 */
h1, h2, h3, h4, h5, h6 {
  color: var(--text-primary);
}

p, span, label {
  color: var(--text-secondary);
}

/* 确保下拉菜单、弹窗等组件的背景和文字清晰 */
.el-dropdown-menu,
.el-dialog,
.el-message-box {
  background: var(--bg-card) !important;
  border-color: var(--border-color) !important;
}

.el-dropdown-menu__item {
  color: var(--text-primary) !important;
}

.el-dialog__title,
.el-dialog__header,
.el-message-box__title {
  color: var(--text-primary) !important;
}
</style>
