import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token && !!state.user,
    isStudent: (state) => state.user?.role === 'STUDENT',
    isRepairer: (state) => state.user?.role === 'REPAIRER',
    isAdmin: (state) => state.user?.role === 'ADMIN',
    role: (state) => state.user?.role
  },

  actions: {
    async login(username, password) {
      const res = await loginApi({ username, password })
      const data = res.data
      this.token = data.token
      this.user = {
        id: data.id,
        username: data.username,
        name: data.name,
        role: data.role
      }
      localStorage.setItem('token', this.token)
      localStorage.setItem('user', JSON.stringify(this.user))
    },

    async register(data) {
      await registerApi(data)
    },

    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },

    restoreSession() {
      const token = localStorage.getItem('token')
      const user = localStorage.getItem('user')
      if (token && user) {
        this.token = token
        this.user = JSON.parse(user)
      }
    }
  }
})
