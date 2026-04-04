// 主题配置
export const themes = {
  // 赛博朋克 - 蓝青色系
  cyberpunk: {
    name: '赛博朋克',
    primary: '#06b6d4',      // cyan-500
    success: '#10b981',       // emerald-500
    warning: '#f59e0b',       // amber-500
    danger: '#ef4444',        // red-500
    info: '#3b82f6',          // blue-500
    bgDark: '#0f172a',        // slate-900
    bgCard: '#1e293b',        // slate-800
    textPrimary: '#f1f5f9',   // slate-100
    textSecondary: '#94a3b8', // slate-400
    border: 'rgba(255, 255, 255, 0.06)',
    accent: '#7dd3fc',        // sky-300
  },
  
  // 星际迷航 - 紫蓝色系
  startrek: {
    name: '星际迷航',
    primary: '#8b5cf6',       // violet-500
    success: '#34d399',       // emerald-400
    warning: '#fbbf24',       // amber-400
    danger: '#f87171',        // red-400
    info: '#60a5fa',          // blue-400
    bgDark: '#1e1b4b',        // indigo-950
    bgCard: '#312e81',        // indigo-900
    textPrimary: '#e0e7ff',   // indigo-100
    textSecondary: '#a5b4fc', // indigo-300
    border: 'rgba(167, 139, 250, 0.08)',
    accent: '#c4b5fd',        // violet-300
  },
  
  // 黑客帝国 - 绿色系
  matrix: {
    name: '黑客帝国',
    primary: '#22c55e',       // green-500
    success: '#4ade80',       // green-400
    warning: '#a3e635',       // lime-400
    danger: '#dc2626',        // red-600
    info: '#34d399',          // emerald-400
    bgDark: '#022c22',        // emerald-950
    bgCard: '#064e3b',        // emerald-900
    textPrimary: '#d1fae5',   // emerald-100
    textSecondary: '#6ee7b7', // emerald-300
    border: 'rgba(52, 211, 153, 0.08)',
    accent: '#34d399',        // emerald-400
  },
  
  // 炽热橙光 - 橙红色系
  fieryorange: {
    name: '炽热橙光',
    primary: '#f97316',       // orange-500
    success: '#fb923c',       // orange-400
    warning: '#fbbf24',       // amber-400
    danger: '#ef4444',        // red-500
    info: '#fb923c',          // orange-400
    bgDark: '#1a0f00',        // custom dark
    bgCard: '#2a1a0a',        // custom card
    textPrimary: '#fff7ed',   // orange-50
    textSecondary: '#fdba74', // orange-300
    border: 'rgba(251, 191, 36, 0.08)',
    accent: '#fb923c',        // orange-400
  },
  
  // 极光白 - 亮色系
  aurorawhite: {
    name: '极光白',
    primary: '#0ea5e9',       // sky-500
    success: '#10b981',       // emerald-500
    warning: '#f59e0b',       // amber-500
    danger: '#ef4444',        // red-500
    info: '#6366f1',          // indigo-500
    bgDark: '#f8fafc',        // slate-50 (主背景)
    bgCard: '#ffffff',        // white (卡片背景)
    textPrimary: '#0f172a',   // slate-900 (主要文字)
    textSecondary: '#64748b', // slate-500 (次要文字)
    border: 'rgba(0, 0, 0, 0.06)',
    accent: '#38bdf8',        // sky-400
  },
}

// CSS 变量映射
export const themeCssVars = {
  '--color-primary': 'primary',
  '--color-success': 'success',
  '--color-warning': 'warning',
  '--color-danger': 'danger',
  '--color-info': 'info',
  '--bg-dark': 'bgDark',
  '--bg-card': 'bgCard',
  '--text-primary': 'textPrimary',
  '--text-secondary': 'textSecondary',
  '--border-color': 'border',
  '--color-accent': 'accent',
}

/**
 * 应用主题到页面
 */
export function applyTheme(themeKey) {
  const theme = themes[themeKey]
  if (!theme) {
    console.warn(`Theme "${themeKey}" not found, using default theme`)
    // 如果主题不存在，使用默认主题
    return applyTheme('cyberpunk')
  }
  
  const root = document.documentElement
  
  Object.entries(themeCssVars).forEach(([cssVar, themeProp]) => {
    const value = theme[themeProp]
    if (value) {
      root.style.setProperty(cssVar, value)
    } else {
      console.warn(`Property "${themeProp}" not found in theme "${themeKey}"`)
    }
  })
  
  // 存储主题选择
  try {
    localStorage.setItem('selected-theme', themeKey)
  } catch (e) {
    console.warn('Failed to save theme preference:', e)
  }
}

/**
 * 获取当前主题
 */
export function getCurrentTheme() {
  const saved = localStorage.getItem('selected-theme')
  // 如果是空的或者不存在，返回默认主题
  if (!saved || !themes[saved]) {
    return 'cyberpunk' // 默认赛博朋克主题
  }
  return saved
}

/**
 * 初始化主题
 */
export function initTheme() {
  const currentTheme = getCurrentTheme()
  applyTheme(currentTheme)
}
