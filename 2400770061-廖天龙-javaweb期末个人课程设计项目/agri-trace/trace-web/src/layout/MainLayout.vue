<template>
  <el-container class="layout">
    <!-- 桌面侧边栏：浅色建筑感导轨 -->
    <el-aside v-if="!isMobile" :width="collapsed ? '68px' : '236px'" class="aside">
      <div class="brand" :class="{ mini: collapsed }" @click="$router.push('/dashboard')">
        <div class="logo-mark" aria-hidden="true">
          <svg viewBox="0 0 36 36" width="32" height="32" fill="none">
            <rect width="36" height="36" rx="9" fill="#14452f" />
            <path d="M8 25L15.5 13L21 21L24.5 16L29 25H8Z" fill="#a7d7be" fill-opacity="0.35" />
            <path d="M18 9C22.2 12.2 24.5 15.6 24.5 20.1C24.5 23.7 21.6 26.5 18 26.5C14.4 26.5 11.5 23.7 11.5 20.1C11.5 15.6 13.8 12.2 18 9Z" fill="#e8f5ee" />
            <path d="M18 14.5V25.5M18 19.5L21.5 16.8M18 22.2L14.8 19.6" stroke="#14452f" stroke-width="1.8" stroke-linecap="round" />
          </svg>
        </div>
        <div v-show="!collapsed" class="brand-text">
          <div class="brand-name">黔源溯</div>
          <div class="brand-sub">贵州农产品溯源台账</div>
        </div>
      </div>

      <nav class="nav-scroll" aria-label="主导航">
        <div v-for="group in groupedMenus" :key="group.label" class="nav-group">
          <div v-show="!collapsed" class="nav-group-label">{{ group.label }}</div>
          <router-link
            v-for="item in group.items"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: activeMenu === item.path, compact: collapsed }"
            :title="collapsed ? item.title : ''"
          >
            <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
            <span v-show="!collapsed" class="nav-label">{{ item.title }}</span>
          </router-link>
        </div>
      </nav>

      <div v-show="!collapsed" class="aside-footer">
        <div class="region-badge">
          <span class="pulse-dot"></span>
          <span>贵州山地特色农业 · 全链存证</span>
        </div>
        <a :href="orderWebUrl" target="_blank" rel="noopener" class="cross-link">
          <span>联动：黔鲜校园配送平台</span>
          <el-icon><TopRight /></el-icon>
        </a>
      </div>
    </el-aside>

    <!-- 移动端抽屉导航 -->
    <el-drawer
      v-model="mobileDrawer"
      direction="ltr"
      size="252px"
      :with-header="false"
      class="mobile-nav-drawer"
    >
      <div class="drawer-inner">
        <div class="brand" @click="mobileGo('/dashboard')">
          <div class="logo-mark" aria-hidden="true">
            <svg viewBox="0 0 36 36" width="32" height="32" fill="none">
              <rect width="36" height="36" rx="9" fill="#14452f" />
              <path d="M18 9C22.2 12.2 24.5 15.6 24.5 20.1C24.5 23.7 21.6 26.5 18 26.5C14.4 26.5 11.5 23.7 11.5 20.1C11.5 15.6 13.8 12.2 18 9Z" fill="#e8f5ee" />
              <path d="M18 14.5V25.5M18 19.5L21.5 16.8M18 22.2L14.8 19.6" stroke="#14452f" stroke-width="1.8" stroke-linecap="round" />
            </svg>
          </div>
          <div class="brand-text">
            <div class="brand-name">黔源溯</div>
            <div class="brand-sub">贵州农产品溯源台账</div>
          </div>
        </div>
        <nav class="nav-scroll">
          <div v-for="group in groupedMenus" :key="group.label" class="nav-group">
            <div class="nav-group-label">{{ group.label }}</div>
            <button
              v-for="item in group.items"
              :key="item.path"
              type="button"
              class="nav-item nav-btn"
              :class="{ active: activeMenu === item.path }"
              @click="mobileGo(item.path)"
            >
              <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
              <span class="nav-label">{{ item.title }}</span>
            </button>
          </div>
        </nav>
      </div>
    </el-drawer>

    <el-container class="body-shell">
      <el-header class="header">
        <div class="header-left">
          <button
            type="button"
            class="icon-trigger"
            :aria-label="isMobile ? '打开导航菜单' : (collapsed ? '展开侧边栏' : '收起侧边栏')"
            @click="isMobile ? (mobileDrawer = true) : toggleSidebar()"
          >
            <el-icon><Menu v-if="isMobile" /><Expand v-else-if="collapsed" /><Fold v-else /></el-icon>
          </button>

          <el-breadcrumb separator="/" class="crumb">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">工作台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-button class="trace-entry-btn" plain :icon="Search" @click="goTrace">
            公开溯源查验
          </el-button>
          <el-divider direction="vertical" />
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-box" role="button" tabindex="0">
              <div class="avatar">{{ avatarText }}</div>
              <div v-if="!isMobile" class="user-meta">
                <span class="name">{{ displayName }}</span>
                <span class="role">{{ roleName }}</span>
              </div>
              <el-icon class="caret"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile" :icon="Setting">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" :icon="SwitchButton" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <keep-alive :include="cachedViews">
              <component :is="Component" :key="route.fullPath" />
            </keep-alive>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { markRaw } from 'vue'
import { mapGetters, mapState } from 'vuex'
import { Expand, Fold, ArrowDown, Search, Setting, SwitchButton, Menu, TopRight } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { ORDER_WEB_URL } from '@/utils/constants'

/**
 * 整体布局：浅色建筑感侧边导航 + 顶栏 + 移动端抽屉 + keep-alive 内容区
 */
export default {
  name: 'MainLayout',
  components: { Expand, Fold, ArrowDown, Menu, TopRight },
  data() {
    return {
      Search: markRaw(Search),
      Setting: markRaw(Setting),
      SwitchButton: markRaw(SwitchButton),
      orderWebUrl: ORDER_WEB_URL,
      isMobile: false,
      mobileDrawer: false,
      cachedViews: ['Batches', 'Products', 'Bases', 'Users'],
      allMenus: [
        { path: '/dashboard', title: '数据看板', icon: 'DataLine', group: '总览' },
        { path: '/batches', title: '批次档案', icon: 'Box', group: '溯源台账' },
        { path: '/products', title: '产品目录', icon: 'Goods', group: '溯源台账', roles: ['ENTERPRISE', 'ADMIN', 'REGULATOR'] },
        { path: '/bases', title: '种植基地', icon: 'MapLocation', group: '溯源台账', roles: ['FARMER', 'ADMIN'] },
        { path: '/inspections', title: '质量检测', icon: 'Stamp', group: '监管与流通', roles: ['REGULATOR', 'ADMIN'] },
        { path: '/logistics', title: '冷链物流', icon: 'Van', group: '监管与流通', roles: ['ENTERPRISE', 'ADMIN'] },
        { path: '/categories', title: '品类管理', icon: 'Files', group: '系统管理', roles: ['ADMIN'] },
        { path: '/users', title: '用户与角色', icon: 'User', group: '系统管理', roles: ['ADMIN'] },
        { path: '/profile', title: '个人中心', icon: 'Setting', group: '系统管理' }
      ]
    }
  },
  computed: {
    ...mapState(['sidebarCollapsed']),
    ...mapGetters(['displayName', 'roleName', 'role']),
    route() {
      return this.$route
    },
    collapsed() {
      return this.sidebarCollapsed
    },
    groupedMenus() {
      const visible = this.allMenus.filter(m => !m.roles || m.roles.includes(this.role))
      const map = new Map()
      visible.forEach(item => {
        if (!map.has(item.group)) map.set(item.group, [])
        map.get(item.group).push(item)
      })
      return Array.from(map.entries()).map(([label, items]) => ({ label, items }))
    },
    activeMenu() {
      if (this.route.path.startsWith('/batches')) return '/batches'
      if (this.route.path.startsWith('/products')) return '/products'
      return this.route.path
    },
    avatarText() {
      return this.displayName ? this.displayName.slice(0, 1) : 'U'
    }
  },
  mounted() {
    this.updateViewport()
    window.addEventListener('resize', this.updateViewport)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.updateViewport)
  },
  methods: {
    updateViewport() {
      this.isMobile = window.innerWidth < 960
      if (!this.isMobile) this.mobileDrawer = false
    },
    toggleSidebar() {
      this.$store.commit('TOGGLE_SIDEBAR')
    },
    mobileGo(path) {
      this.mobileDrawer = false
      this.$router.push(path)
    },
    goTrace() {
      window.open('/trace', '_blank')
    },
    async handleCommand(command) {
      if (command === 'profile') {
        this.$router.push('/profile')
        return
      }
      if (command === 'logout') {
        try {
          await ElMessageBox.confirm('确定要退出当前账号吗？', '退出确认', {
            confirmButtonText: '退出登录',
            cancelButtonText: '取消',
            type: 'warning'
          })
        } catch (e) {
          return
        }
        await this.$store.dispatch('logout')
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
  background: var(--tr-bg);
}

.aside {
  background: var(--tr-surface);
  border-right: 1px solid var(--tr-border);
  display: flex;
  flex-direction: column;
  transition: width 0.2s ease;
  overflow: hidden;
  flex-shrink: 0;
}

.brand {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 0 18px;
  border-bottom: 1px solid var(--tr-border);
  cursor: pointer;
  flex-shrink: 0;
}

.brand.mini {
  justify-content: center;
  padding: 0;
}

.logo-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.brand-name {
  font-size: 16px;
  font-weight: 700;
  color: var(--tr-text);
  letter-spacing: 0.04em;
  line-height: 1.2;
}

.brand-sub {
  font-size: 11px;
  color: var(--tr-text-muted);
  margin-top: 2px;
}

.nav-scroll {
  flex: 1;
  overflow-y: auto;
  padding: 14px 10px;
}

.nav-group + .nav-group {
  margin-top: 16px;
}

.nav-group-label {
  font-size: 11px;
  font-weight: 600;
  color: var(--tr-text-muted);
  padding: 0 12px 6px;
  letter-spacing: 0.04em;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 40px;
  padding: 0 12px;
  border-radius: 9px;
  color: var(--tr-text-secondary);
  font-size: 13.5px;
  font-weight: 500;
  margin-bottom: 3px;
  position: relative;
  transition: background-color 0.15s ease, color 0.15s ease;
}

.nav-btn {
  width: 100%;
  border: none;
  background: transparent;
  cursor: pointer;
  text-align: left;
  font-family: inherit;
}

.nav-item.compact {
  justify-content: center;
  padding: 0;
}

.nav-item:hover {
  background: var(--tr-surface-subtle);
  color: var(--tr-text);
}

.nav-item.active {
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
  font-weight: 600;
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  bottom: 8px;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: var(--tr-pine);
}

.nav-icon {
  font-size: 17px;
  flex-shrink: 0;
}

.aside-footer {
  padding: 14px 14px 16px;
  border-top: 1px solid var(--tr-border);
  background: var(--tr-surface-subtle);
}

.region-badge {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 11.5px;
  color: var(--tr-text-secondary);
}

.pulse-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #16a34a;
  flex-shrink: 0;
}

.cross-link {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 10px;
  border-radius: 8px;
  background: #ffffff;
  border: 1px solid var(--tr-border);
  font-size: 12px;
  font-weight: 500;
  color: var(--tr-pine);
}

.cross-link:hover {
  border-color: var(--tr-pine);
  background: var(--tr-pine-soft);
}

.drawer-inner {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.body-shell {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.header {
  height: 64px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--tr-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 22px;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}

.icon-trigger {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  border: 1px solid transparent;
  background: transparent;
  color: var(--tr-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 18px;
  transition: background-color 0.15s ease, color 0.15s ease;
}

.icon-trigger:hover {
  background: var(--tr-surface-subtle);
  color: var(--tr-pine);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.trace-entry-btn {
  border-color: var(--tr-border-strong);
  color: var(--tr-pine);
  background: var(--tr-surface-subtle);
}

.trace-entry-btn:hover {
  border-color: var(--tr-pine);
  background: var(--tr-pine-soft);
  color: var(--tr-pine);
}

.user-box {
  display: flex;
  align-items: center;
  gap: 9px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 9px;
  transition: background-color 0.15s ease;
}

.user-box:hover {
  background: var(--tr-surface-subtle);
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 9px;
  background: var(--tr-pine);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13.5px;
  font-weight: 600;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.user-meta .name {
  font-size: 13px;
  font-weight: 600;
  color: var(--tr-text);
}

.user-meta .role {
  font-size: 11px;
  color: var(--tr-text-muted);
}

.caret {
  font-size: 12px;
  color: var(--tr-text-muted);
}

.main {
  background: var(--tr-bg);
  padding: 0;
  overflow-y: auto;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.16s ease, transform 0.16s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(5px);
}

.fade-slide-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .header {
    padding: 0 14px;
  }

  .trace-entry-btn {
    padding: 6px 10px;
    font-size: 12.5px;
  }
}
</style>
