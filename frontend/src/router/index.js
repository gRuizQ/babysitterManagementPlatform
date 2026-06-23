import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import SearchView from '../views/SearchView.vue'
import BabysitterDetailsView from '../views/BabysitterDetailsView.vue'
import FamilyDashboardView from '../views/FamilyDashboardView.vue'
import BabysitterDashboardView from '../views/BabysitterDashboardView.vue'
import AdminDashboardView from '../views/AdminDashboardView.vue'
import ProfileView from '../views/ProfileView.vue'
import BookingsView from '../views/BookingsView.vue'
import MessagesView from '../views/MessagesView.vue'
import FavoritesView from '../views/FavoritesView.vue'
import AdminApprovalsView from '../views/AdminApprovalsView.vue'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/', name: 'home', component: HomeView },
  { path: '/login', name: 'login', component: LoginView, meta: { guestOnly: true } },
  { path: '/register', name: 'register', component: RegisterView, meta: { guestOnly: true } },
  { path: '/search', name: 'search', component: SearchView },
  { path: '/babysitters/:id', name: 'babysitter-details', component: BabysitterDetailsView },
  { path: '/family/dashboard', name: 'family-dashboard', component: FamilyDashboardView, meta: { requiresAuth: true, roles: ['FAMILY'] } },
  { path: '/babysitter/dashboard', name: 'babysitter-dashboard', component: BabysitterDashboardView, meta: { requiresAuth: true, roles: ['BABYSITTER'] } },
  { path: '/admin/dashboard', name: 'admin-dashboard', component: AdminDashboardView, meta: { requiresAuth: true, roles: ['ADMIN'] } },
  { path: '/admin/approvals', name: 'admin-approvals', component: AdminApprovalsView, meta: { requiresAuth: true, roles: ['ADMIN'] } },
  { path: '/profile', name: 'profile', component: ProfileView, meta: { requiresAuth: true } },
  { path: '/bookings', name: 'bookings', component: BookingsView, meta: { requiresAuth: true } },
  { path: '/messages', name: 'messages', component: MessagesView, meta: { requiresAuth: true } },
  { path: '/favorites', name: 'favorites', component: FavoritesView, meta: { requiresAuth: true, roles: ['FAMILY'] } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  auth.loadSession()

  if (to.meta.guestOnly && auth.isAuthenticated) {
    return { name: 'home' }
  }

  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return { name: 'login' }
  }

  if (to.meta.roles?.length && !to.meta.roles.includes(auth.role)) {
    return { name: 'home' }
  }

  return true
})

export default router
