<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { postData } from '../http.js'

const router = useRouter()
const title = ref('')
const content = ref('')
const loading = ref(false)
const error = ref('')
const success = ref('')

async function onSubmit() {
  error.value = ''
  success.value = ''

  if (!title.value.trim() || !content.value.trim()) {
    error.value = '标题和内容都不能为空'
    return
  }

  loading.value = true
  try {
    await postData('/articles', {
      title: title.value.trim(),
      content: content.value
    })
    success.value = '发布成功，正在返回列表…'
    setTimeout(() => router.push('/'), 600)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="form-page">
    <h1>发表文章</h1>

    <form @submit.prevent="onSubmit">
      <label class="form-group">
        <span>标题</span>
        <input v-model="title" type="text" placeholder="输入文章标题" :disabled="loading" />
      </label>

      <label class="form-group">
        <span>正文</span>
        <textarea v-model="content" rows="12" placeholder="输入文章内容" :disabled="loading"></textarea>
      </label>

      <p v-if="error" class="form-error">{{ error }}</p>
      <p v-if="success" class="form-success">{{ success }}</p>

      <div class="form-actions">
        <button class="btn-primary" type="submit" :disabled="loading">
          {{ loading ? '发布中…' : '发布' }}
        </button>
        <RouterLink class="btn-ghost" to="/">取消</RouterLink>
      </div>
    </form>
  </div>
</template>
