<template>
  <div class="login-page">
    <section class="login-panel">
      <div class="login-copy">
        <p class="eyebrow">Spring Boot + Vue 3</p>
        <h1>宠物洗护系统</h1>
        <p>课设演示版，内置客户、员工、管理员三类角色。</p>
        <div class="demo-accounts">
          <span>客户：customer / customer123</span>
          <span>员工：staff / staff123</span>
          <span>管理员：admin / admin123</span>
        </div>
      </div>

      <div class="panel-card">
        <div class="tabs">
          <button :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
          <button :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
        </div>

        <form v-if="mode === 'login'" class="form-grid" @submit.prevent="handleLogin">
          <input v-model="loginForm.username" placeholder="用户名" />
          <input v-model="loginForm.password" type="password" placeholder="密码" />
          <button class="primary-button" type="submit">进入系统</button>
        </form>

        <form v-else class="form-grid" @submit.prevent="handleRegister">
          <input v-model="registerForm.username" placeholder="用户名" />
          <input v-model="registerForm.password" type="password" placeholder="密码" />
          <input v-model="registerForm.displayName" placeholder="昵称" />
          <input v-model="registerForm.phone" placeholder="手机号" />
          <input v-model="registerForm.email" placeholder="邮箱" />
          <button class="primary-button" type="submit">创建客户账号</button>
        </form>

        <p v-if="message" class="message">{{ message }}</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { login, register, authState } from '../stores/auth'

const router = useRouter()
const mode = ref('login')
const message = ref('')
const loginForm = reactive({ username: 'customer', password: 'customer123' })
const registerForm = reactive({ username: '', password: '', displayName: '', phone: '', email: '' })

async function handleLogin() {
  try {
    message.value = ''
    await login(loginForm)
    router.push(authState.user.role === 'CUSTOMER' ? '/client/home' : '/admin/dashboard')
  } catch (error) {
    message.value = error.message
  }
}

async function handleRegister() {
  try {
    message.value = ''
    await register(registerForm)
    mode.value = 'login'
    message.value = '注册成功，请登录'
  } catch (error) {
    message.value = error.message
  }
}
</script>
