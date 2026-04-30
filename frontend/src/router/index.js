import { createRouter, createWebHistory } from 'vue-router'
import { authState, hydrateAuth } from '../stores/auth'
import LoginView from '../views/LoginView.vue'
import ClientHomeView from '../views/ClientHomeView.vue'
import ClientPetsView from '../views/ClientPetsView.vue'
import ClientAppointmentsView from '../views/ClientAppointmentsView.vue'
import ClientOrdersView from '../views/ClientOrdersView.vue'
import AdminDashboardView from '../views/AdminDashboardView.vue'
import AdminAppointmentsView from '../views/AdminAppointmentsView.vue'
import AdminOrdersView from '../views/AdminOrdersView.vue'
import AdminServicesView from '../views/AdminServicesView.vue'
import AdminInventoryView from '../views/AdminInventoryView.vue'
import AdminPromotionsView from '../views/AdminPromotionsView.vue'
import AdminUsersView from '../views/AdminUsersView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    { path: '/', redirect: '/client/home' },
    { path: '/client/home', component: ClientHomeView, meta: { role: 'CUSTOMER' } },
    { path: '/client/pets', component: ClientPetsView, meta: { role: 'CUSTOMER' } },
    { path: '/client/appointments', component: ClientAppointmentsView, meta: { role: 'CUSTOMER' } },
    { path: '/client/orders', component: ClientOrdersView, meta: { role: 'CUSTOMER' } },
    { path: '/admin/dashboard', component: AdminDashboardView, meta: { roles: ['STAFF', 'ADMIN'] } },
    { path: '/admin/appointments', component: AdminAppointmentsView, meta: { roles: ['STAFF', 'ADMIN'] } },
    { path: '/admin/orders', component: AdminOrdersView, meta: { roles: ['STAFF', 'ADMIN'] } },
    { path: '/admin/services', component: AdminServicesView, meta: { roles: ['STAFF', 'ADMIN'] } },
    { path: '/admin/inventory', component: AdminInventoryView, meta: { roles: ['STAFF', 'ADMIN'] } },
    { path: '/admin/promotions', component: AdminPromotionsView, meta: { roles: ['STAFF', 'ADMIN'] } },
    { path: '/admin/users', component: AdminUsersView, meta: { roles: ['ADMIN'] } }
  ]
})

router.beforeEach(async (to) => {
  if (!authState.ready) {
    await hydrateAuth()
  }
  if (to.path === '/login') {
    if (authState.user?.role === 'CUSTOMER') {
      return '/client/home'
    }
    if (authState.user?.role === 'STAFF' || authState.user?.role === 'ADMIN') {
      return '/admin/dashboard'
    }
    return true
  }
  if (!to.meta.role && !to.meta.roles) {
    return true
  }
  if (!authState.user) {
    return '/login'
  }
  if (to.meta.role && authState.user.role !== to.meta.role) {
    return authState.user.role === 'CUSTOMER' ? '/client/home' : '/admin/dashboard'
  }
  if (to.meta.roles && !to.meta.roles.includes(authState.user.role)) {
    return authState.user.role === 'CUSTOMER' ? '/client/home' : '/admin/dashboard'
  }
  return true
})

export default router
