import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/member/login',
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLogin.vue'),
    meta: { guest: true },
  },
  {
    path: '/member/login',
    name: 'MemberLogin',
    component: () => import('@/views/member/MemberLogin.vue'),
    meta: { guest: true },
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard',
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '管理员主页' },
      },
      {
        path: 'member-card',
        name: 'MemberCard',
        component: () => import('@/views/admin/MemberCard.vue'),
        meta: { title: '会员卡查询' },
      },
      {
        path: 'members',
        name: 'MemberManage',
        component: () => import('@/views/admin/MemberManage.vue'),
        meta: { title: '会员管理' },
      },
      {
        path: 'employees',
        name: 'EmployeeManage',
        component: () => import('@/views/admin/EmployeeManage.vue'),
        meta: { title: '员工管理' },
      },
      {
        path: 'equipment',
        name: 'EquipmentManage',
        component: () => import('@/views/admin/EquipmentManage.vue'),
        meta: { title: '器材管理' },
      },
      {
        path: 'courses',
        name: 'CourseManage',
        component: () => import('@/views/admin/CourseManage.vue'),
        meta: { title: '课程管理' },
      },
      {
        path: 'enrollments',
        name: 'EnrollmentManage',
        component: () => import('@/views/admin/EnrollmentManage.vue'),
        meta: { title: '报名管理' },
      },
      {
        path: 'operation-logs',
        name: 'OperationLog',
        component: () => import('@/views/admin/OperationLog.vue'),
        meta: { title: '操作日志' },
      },
      {
        path: 'checkins',
        name: 'AdminCheckInManage',
        component: () => import('@/views/admin/CheckInManage.vue'),
        meta: { title: '签到管理' },
      },
      {
        path: 'training-records',
        name: 'AdminTrainingRecordManage',
        component: () => import('@/views/admin/TrainingRecordManage.vue'),
        meta: { title: '训练记录管理' },
      },
      {
        path: 'renewals',
        name: 'AdminRenewalManage',
        component: () => import('@/views/admin/RenewalManage.vue'),
        meta: { title: '续费管理' },
      },
      {
        path: 'pt-bookings',
        name: 'AdminPTBookingManage',
        component: () => import('@/views/admin/PTBookingManage.vue'),
        meta: { title: '私教预约管理' },
      },
      {
        path: 'notifications',
        name: 'AdminNotificationManage',
        component: () => import('@/views/admin/NotificationManage.vue'),
        meta: { title: '通知管理' },
      },
    ],
  },
  {
    path: '/member',
    component: () => import('@/views/member/MemberLayout.vue'),
    meta: { requiresAuth: true, role: 'MEMBER' },
    children: [
      {
        path: '',
        redirect: '/member/profile',
      },
      {
        path: 'profile',
        name: 'MemberProfile',
        component: () => import('@/views/member/Profile.vue'),
        meta: { title: '个人中心' },
      },
      {
        path: 'courses',
        name: 'MemberCourses',
        component: () => import('@/views/member/Courses.vue'),
        meta: { title: '课程报名' },
      },
      {
        path: 'my-enrollments',
        name: 'MyEnrollments',
        component: () => import('@/views/member/MyEnrollments.vue'),
        meta: { title: '我的报名' },
      },
      {
        path: 'chat',
        name: 'ChatAI',
        component: () => import('@/views/member/ChatAI.vue'),
        meta: { title: 'AI 助手' },
      },
      {
        path: 'checkin',
        name: 'MemberCheckIn',
        component: () => import('@/views/member/CheckIn.vue'),
        meta: { title: '签到打卡' },
      },
      {
        path: 'training',
        name: 'MemberTrainingRecords',
        component: () => import('@/views/member/TrainingRecords.vue'),
        meta: { title: '训练记录' },
      },
      {
        path: 'renewal',
        name: 'MemberRenewal',
        component: () => import('@/views/member/Renewal.vue'),
        meta: { title: '会员续费' },
      },
      {
        path: 'pt-booking',
        name: 'MemberPTBooking',
        component: () => import('@/views/member/PTBooking.vue'),
        meta: { title: '私教预约' },
      },
      {
        path: 'notifications',
        name: 'MemberNotifications',
        component: () => import('@/views/member/Notifications.vue'),
        meta: { title: '消息通知' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth) {
    if (!authStore.token) {
      if (to.meta.role === 'ADMIN') {
        return next('/admin/login')
      } else {
        return next('/member/login')
      }
    }
    if (to.meta.role && authStore.role !== to.meta.role) {
      if (authStore.role === 'ADMIN') {
        return next('/admin/dashboard')
      } else {
        return next('/member/profile')
      }
    }
  }

  if (to.meta.guest && authStore.token) {
    if (authStore.role === 'ADMIN') {
      return next('/admin/dashboard')
    } else {
      return next('/member/profile')
    }
  }

  next()
})

export default router
