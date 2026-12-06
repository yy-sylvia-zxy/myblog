<script setup>
import {ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {fetchArticle } from '../api.js'

const route = useRoute()
const article = ref(null)
const error = ref('')

onMounted(async () => {
    try{
        article.value = await fetchArticle(route.params.id)
    } catch (e) {
        error.value = e.message
    }
})
</script>

<template>
    <div class = "page">
        <h1>文章详情</h1>
        <p v-if = "error" class = "error">加载失败:{{ error }}</p>
        <article v-else-if = "article">
            <h2>{{ article.title }}</h2>
            <p class = "meta">#{{ article.id}} · {{ article.createdAt }}</p>
            <p class = "content">{{ article.content }}</p>
            <router-link to="/">← 返回列表</router-link>
        </article>
        <p v-else class = "loading">加载中...</p>
    </div>
</template>

<style scoped>
.page { max-width: 720px; margin: 40px auto; padding: 0 16px; font-family: system-ui, sans-serif; }
.meta { color: #7f8c8d; font-size: 13px; }
.content { white-space: pre-wrap; line-height: 1.7; }
.error { color: #c0392b; }
.loading { color: #7f8c8d; }
a { color: #42b883; text-decoration: none; }
</style>
