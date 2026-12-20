<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { postData } from '../http.js'

const router = useRouter()

const year = ref(new Date().getFullYear())
const title = ref('')
const category = ref('学习')
const description = ref('')

const loading = ref(false)
const error = ref('')
const success = ref('')

async function onSubmit() {
  error.value = ''
  success.value = ''

  if (!year.value || !title.value.trim() || !category.value || !description.value.trim()) {
    error.value = '年份、标题、类别和描述都不能为空'
    return
  }

  loading.value = true
  try {
    await postData('/experiences', {
      year: Number(year.value),
      title: title.value.trim(),
      category: category.value,
      description: description.value.trim()
    })

    success.value = '添加成功，正在返回时间轴…'
    setTimeout(() => router.push('/journey'), 600)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="form-page">
    <h1>新增经历</h1>

    <form @submit.prevent="onSubmit">
      <label class="form-group">
        <span>年份 Year</span>
        <input v-model.number="year" type="number" min="1900" max="2100" />
      </label>

      <label class="form-group">
        <span>标题 Title</span>
        <input v-model="title" type="text" placeholder="例如：完成 MyBlog 全栈项目" />
      </label>

      <label class="form-group">
        <span>类别 Category</span>
        <select v-model="category">
          <option value="学习">学习</option>
          <option value="项目">项目</option>
          <option value="竞赛">竞赛</option>
          <option value="活动">活动</option>
          <option value="成就">成就</option>
          <option value="其他">其他</option>
        </select>
      </label>

      <label class="form-group">
        <span>描述 Description</span>
        <textarea
          v-model="description"
          rows="8"
          placeholder="记录你做了什么、学到了什么"
        ></textarea>
      </label>

      <p v-if="error" class="form-error">{{ error }}</p>
      <p v-if="success" class="form-success">{{ success }}</p>

      <div class="form-actions">
        <button class="btn-primary" type="submit" :disabled="loading">
          {{ loading ? '提交中…' : '保存经历' }}
        </button>
        <RouterLink class="btn-ghost" to="/journey">取消</RouterLink>
      </div>
    </form>
  </div>
</template>
