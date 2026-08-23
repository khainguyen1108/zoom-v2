import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard',
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/LoginView.vue'),
    meta: { requiresGuest: true },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/RegisterView.vue'),
    meta: { requiresGuest: true },
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/DashboardView.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/meetings',
    name: 'Meetings',
    component: () => import('@/views/dashboard/MeetingsListView.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/join/:meetingCode',
    name: 'JoinMeeting',
    component: () => import('@/views/meeting/JoinView.vue'),
  },
  {
    path: '/j/:meetingCode',
    redirect: (to) => `/join/${to.params.meetingCode}`,
  },
  {
    path: '/waiting-room/:meetingCode',
    name: 'WaitingRoom',
    component: () => import('@/views/meeting/WaitingRoomView.vue'),
  },
  {
    path: '/room/:meetingCode',
    name: 'MeetingRoom',
    component: () => import('@/views/meeting/RoomView.vue'),
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, _from, next) => {
  const authStore = useAuthStore()

  // If initial auth check not done yet, check session
  if (authStore.isInitializing) {
    await authStore.fetchCurrentUser()
  }

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  if (to.meta.requiresGuest && authStore.isAuthenticated) {
    return next({ path: '/dashboard' })
  }

  next()
})

export default router
