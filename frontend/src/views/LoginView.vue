<template>
  <div class="login-page">
    <div ref="canvasWrap" class="login-canvas" />
    <div class="login-card-wrap">
      <div class="login-card">
        <h1 class="title">AI Blog</h1>
        <p class="subtitle">登录以继续</p>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          class="login-form"
          size="large"
          @submit.prevent="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              :prefix-icon="User"
              clearable
              autocomplete="username"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              :prefix-icon="Lock"
              show-password
              clearable
              autocomplete="current-password"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              :loading="loading"
              native-type="submit"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import * as THREE from 'three'
import { useAuthStore } from '@/stores/auth'
import { login } from '@/api/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const canvasWrap = ref(null)
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

let scene, camera, renderer, particles, animationId

function initThree() {
  if (!canvasWrap.value) return
  const width = canvasWrap.value.offsetWidth
  const height = canvasWrap.value.offsetHeight

  scene = new THREE.Scene()
  camera = new THREE.PerspectiveCamera(75, width / height, 0.1, 1000)
  camera.position.z = 30

  renderer = new THREE.WebGLRenderer({ alpha: true, antialias: true })
  renderer.setSize(width, height)
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  renderer.setClearColor(0x000000, 0)
  canvasWrap.value.appendChild(renderer.domElement)

  const geometry = new THREE.BufferGeometry()
  const count = 1200
  const positions = new Float32Array(count * 3)
  for (let i = 0; i < count * 3; i++) {
    positions[i] = (Math.random() - 0.5) * 100
  }
  geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  geometry.computeBoundingSphere()

  const material = new THREE.PointsMaterial({
    color: 0x7dd3fc,
    size: 0.2,
    transparent: true,
    opacity: 0.8,
    sizeAttenuation: true,
  })
  particles = new THREE.Points(geometry, material)
  scene.add(particles)

  function animate() {
    animationId = requestAnimationFrame(animate)
    if (particles) particles.rotation.y += 0.0008
    renderer.render(scene, camera)
  }
  animate()
}

function onResize() {
  if (!canvasWrap.value || !camera || !renderer) return
  const width = canvasWrap.value.offsetWidth
  const height = canvasWrap.value.offsetHeight
  camera.aspect = width / height
  camera.updateProjectionMatrix()
  renderer.setSize(width, height)
}

async function handleLogin() {
  await formRef.value?.validate().catch(() => {})
  loading.value = true
  try {
    const res = await login(form.username, form.password)
    if (res.code === 200 && res.data) {
      auth.setLogin(res.data.token, {
        userId: res.data.userId,
        username: res.data.username,
        nickname: res.data.nickname,
      })
      ElMessage.success('登录成功')
      const redirect = route.query.redirect || '/'
      router.replace(redirect)
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initThree()
  window.addEventListener('resize', onResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  if (animationId) cancelAnimationFrame(animationId)
  if (renderer && canvasWrap.value?.contains(renderer.domElement)) {
    canvasWrap.value.removeChild(renderer.domElement)
  }
  renderer?.dispose()
  particles?.geometry?.dispose()
  particles?.material?.dispose()
})
</script>

<style scoped>
.login-page {
  position: fixed;
  inset: 0;
  background: linear-gradient(160deg, var(--bg-dark) 0%, var(--bg-card) 40%, var(--bg-dark) 100%);
  overflow: hidden;
}

.login-canvas {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.login-card-wrap {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 24px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  padding: 48px 40px;
  background: color-mix(in srgb, var(--text-primary), transparent 94%);
  backdrop-filter: blur(20px);
  border: 1px solid var(--border-color);
  border-radius: 20px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
}

.title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 0.02em;
}

.subtitle {
  margin: 0 0 32px;
  font-size: 14px;
  color: var(--text-secondary);
}

.login-form :deep(.el-input__wrapper) {
  background: color-mix(in srgb, var(--text-primary), transparent 94%);
  border: 1px solid var(--border-color);
  box-shadow: none;
  border-radius: 10px;
}

.login-form :deep(.el-input__wrapper:hover),
.login-form :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-accent);
  background: color-mix(in srgb, var(--text-primary), transparent 92%);
}

.login-form :deep(.el-input__inner) {
  color: var(--text-primary);
}

.login-form :deep(.el-input__inner::placeholder) {
  color: var(--text-secondary);
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  border-radius: 10px;
}
</style>
