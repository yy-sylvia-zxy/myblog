import { createRouter, createWebHistory } from 'vue-router'
import ArticleList from './views/ArticleList.vue'
import ArticleDetail from './views/ArticleDetail.vue'
import ArticleCreate from './views/ArticleCreate.vue'
import ArticleEdit from './views/ArticleEdit.vue'
import ExperienceList from './views/ExperienceList.vue'
import ExperienceCreate from './views/ExperienceCreate.vue'
import ExperienceEdit from './views/ExperienceEdit.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: ArticleList },
    { path: '/articles/:id', component: ArticleDetail },
    { path: '/new', component: ArticleCreate },
    { path: '/articles/:id/edit', component: ArticleEdit },
    { path: '/journey', component: ExperienceList },
    { path: '/journey/new', component: ExperienceCreate },
    { path: '/journey/:id/edit', component: ExperienceEdit }
  ],
})
