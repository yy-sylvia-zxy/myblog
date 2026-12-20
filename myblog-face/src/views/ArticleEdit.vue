<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getData, putData } from '../http.js'

const route = useRoute()
const router = useRouter()
const id = route.params.id

const title = ref('')
const content = ref('')
const loading = ref(true)
const saving = ref(false)
const error = ref('')

onMounted(async () => {
  try {
    const article = await getData(`/articles/${id}`)
    title.value = article.title
    content.value = article.content
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

async function onSave() {
  error.value = ''

  if (!title.value.trim() || !content.value.trim()) {
    error.value = '标题和内容都不能为空'
    return
  }

  saving.value = true
  try {
    await putData(`/articles/${id}`, {
      title: title.value.trim(),
      content: content.value
    })
    router.push(`/articles/${id}`)
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="form-page">
    <h1>编辑文章 #{{ id }}</h1>

    <p v-if="loading" class="form-muted">正在加载原文…</p>
    <p v-else-if="error && !title" class="form-error">{{ error }}</p>

    <form v-else @submit.prevent="onSave">
      <label class="form-group">
        <span>标题</span>
        <input v-model="title" type="text" :disabled="saving" />
      </label>

      <label class="form-group">
        <span>正文</span>
        <textarea v-model="content" rows="12" :disabled="saving"></textarea>
      </label>

      <p v-if="error" class="form-error">{{ error }}</p>

      <div class="form-actions">
        <button class="btn-primary" type="submit" :disabled="saving">
          {{ saving ? '保存中…' : '保存修改' }}
        </button>
        <RouterLink class="btn-ghost" :to="`/articles/${id}`">取消</RouterLink>
      </div>
    </form>
  </div>
</template>
