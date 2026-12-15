import { createStore } from 'vuex'
import { login as loginApi, getMe, logout as logoutApi } from '@/api/auth'

const TOKEN_KEY = 'agri_token'
const USER_KEY = 'agri_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

/**
 * Vuex 4：State / Getters / Mutations / Actions
 * 登录态集中管理，Token 同步持久化到 localStorage
 */
export default createStore({
  state: {
    token: localStorage.getItem(TOKEN_KEY) || '',
    userInfo: readUser(),
    sidebarCollapsed: false
  },

  getters: {
    isLogin: state => !!state.token,
    role: state => (state.userInfo ? state.userInfo.role : ''),
    roleName: state => (state.userInfo ? state.userInfo.roleName : ''),
    displayName: state => {
      if (!state.userInfo) return ''
      return state.userInfo.realName || state.userInfo.username
    },
    isAdmin: (state, getters) => getters.role === 'ADMIN',
    isEnterprise: (state, getters) => getters.role === 'ENTERPRISE',
    isFarmer: (state, getters) => getters.role === 'FARMER',
    isRegulator: (state, getters) => getters.role === 'REGULATOR'
  },

  mutations: {
    SET_TOKEN(state, token) {
      state.token = token || ''
      if (token) {
        localStorage.setItem(TOKEN_KEY, token)
      } else {
        localStorage.removeItem(TOKEN_KEY)
      }
    },
    SET_USER(state, user) {
      state.userInfo = user || null
      if (user) {
        localStorage.setItem(USER_KEY, JSON.stringify(user))
      } else {
        localStorage.removeItem(USER_KEY)
      }
    },
    CLEAR_AUTH(state) {
      state.token = ''
      state.userInfo = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    },
    TOGGLE_SIDEBAR(state) {
      state.sidebarCollapsed = !state.sidebarCollapsed
    }
  },

  actions: {
    // 登录：调接口 → 存 Token 与用户信息
    async login({ commit }, payload) {
      const data = await loginApi(payload)
      commit('SET_TOKEN', data.token)
      commit('SET_USER', data.user)
      return data
    },

    async fetchUserInfo({ commit }) {
      const user = await getMe()
      commit('SET_USER', user)
      return user
    },

    async logout({ commit }) {
      try {
        await logoutApi()
      } catch (e) {
        // 即使后端不可用也要清理本地登录态
      }
      commit('CLEAR_AUTH')
    }
  }
})
