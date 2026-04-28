import { createPinia } from 'pinia'
import { useUserStore } from './user'
import { useAppStore } from './app'

const pinia = createPinia()

export { pinia, useUserStore, useAppStore }