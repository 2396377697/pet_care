<template>
  <div class="admin-shell">
    <aside class="sidebar">
      <div>
        <p class="eyebrow">Pet Care Studio</p>
        <h2>门店工作台</h2>
      </div>
      <RouterLink v-for="item in visibleItems" :key="item.to" :to="item.to">{{ item.label }}</RouterLink>
      <button class="ghost-button" @click="handleLogout">退出登录</button>
    </aside>
    <section class="admin-content">
      <header class="admin-topbar">
        <div>
          <p class="eyebrow">当前账号</p>
          <h1>{{ authState.user?.displayName }}</h1>
        </div>
        <span class="pill">{{ authState.user?.role }}</span>
      </header>
      <slot />
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { authState, logout } from '../stores/auth'

const router = useRouter()
const items = [
  { label: '工作台', to: '/admin/dashboard', roles: ['STAFF', 'ADMIN'] },
  { label: '预约管理', to: '/admin/appointments', roles: ['STAFF', 'ADMIN'] },
  { label: '订单管理', to: '/admin/orders', roles: ['STAFF', 'ADMIN'] },
  { label: '服务项目', to: '/admin/services', roles: ['STAFF', 'ADMIN'] },
  { label: '库存管理', to: '/admin/inventory', roles: ['STAFF', 'ADMIN'] },
  { label: '营销活动', to: '/admin/promotions', roles: ['STAFF', 'ADMIN'] },
  { label: '用户员工', to: '/admin/users', roles: ['ADMIN'] }
]

const visibleItems = computed(() => items.filter((item) => item.roles.includes(authState.user?.role)))

async function handleLogout() {
  await logout()
  router.push('/login')
}
</script>
