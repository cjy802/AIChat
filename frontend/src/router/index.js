import { createRouter, createWebHistory } from 'vue-router'
import AIChatView from '../views/AIChatView.vue'
import SimulatorView from '../views/SimulatorView.vue'
import CustomerServiceView from '../views/CustomerServiceView.vue'
import ChatPDFView from '../views/ChatPDFView.vue'

const routes = [
  { path: '/', redirect: '/ai-chat' },
  { path: '/ai-chat', name: 'AIChat', component: AIChatView },
  { path: '/simulator', name: 'Simulator', component: SimulatorView },
  { path: '/customer-service', name: 'CustomerService', component: CustomerServiceView },
  { path: '/chatpdf', name: 'ChatPDF', component: ChatPDFView }
]

const router = createRouter({
  history: createWebHistory('/'),
  routes
})

export default router
