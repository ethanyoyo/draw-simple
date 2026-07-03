import Vue from 'vue'
import VueRouter from 'vue-router'
import Home from '../views/Home.vue'
import DiagramEditor from '../views/DiagramEditor.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: { title: '首页' }
  },
  {
    path: '/editor',
    name: 'DiagramEditor',
    component: DiagramEditor,
    meta: { title: '图表编辑器' }
  },
  {
    path: '/editor/:id',
    name: 'DiagramEditorEdit',
    component: DiagramEditor,
    meta: { title: '编辑图表' }
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = `${to.meta.title} - Draw Simple`
  }
  next()
})

export default router
