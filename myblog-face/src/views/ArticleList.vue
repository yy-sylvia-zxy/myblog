<script setup>
import { ref, onMounted } from 'vue'
import { fetchArticles } from '../api.js'

const articles = ref([])
const error = ref('')
const loading = ref(true)

onMounted(async () => {
    try{
        const data = await fetchArticles()
        articles.value = data.items
    }catch (e) {
        error.value = e.message
    } finally {
        loading.value = false
    }
})
</script>
<template>
    <div class="page">
        <h1>MyBlog</h1>
        <p v-if="error" class="error">加载失败:{{error}}</p>
        <p v-else-if="loading" class="loading">加载中...</p>
        <p v-else-if="articles.length === 0" class="empty">还没有文章</p>

        <ul v-else class="articles">
            <li v-for="a in articles" :key="a.id">
                <router-link :to="`/articles/${a.id}`">{{a.title}}</router-link>
            </li>
        </ul>
    </div>
</template>

<style scoped>
.page { max-width: 640px; margin: 40px auto; padding: 0 16px; font-family: system-ui, sans-serif; }
h1 { color: #2c3e50; border-bottom: 2px solid #42b883; padding-bottom: 8px; }
.articles { list-style: none; padding: 0; }
.articles li { margin: 10px 0; padding: 8px 0; border-bottom: 1px dashed #e0e0e0; }
.articles a { text-decoration: none; color: #2c3e50; font-size: 16px; }
.articles a:hover { color: #42b883; }
.error { color: #c0392b; }
.loading { color: #7f8c8d; }
.empty { color: #7f8c8d; }
</style>