<script setup>
import { ref, computed, onMounted } from 'vue'
import { getData, deleteData } from '../http.js'


const experiences = ref([])
const loading = ref(true)
const error = ref('')

const yearGroups = computed(() => {
  const map = {}

  for (const item of experiences.value) {
    if (!map[item.year]) {
      map[item.year] = []
    }
    map[item.year].push(item)
  }

  return Object.entries(map)
    .map(([year, items]) => ({
      year: Number(year),
      items
    }))
    .sort((a, b) => b.year - a.year)
})

onMounted(async () => {
  try {
    experiences.value = await getData('/experiences')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

async function removeExperience(id) {
  if (!window.confirm('确定删除这条经历吗？')) return

  try {
    await deleteData(`/experiences/${id}`)
    experiences.value = experiences.value.filter(item => item.id !== id)
  } catch (e) {
    window.alert(e.message)
  }
}
</script>

<template>
  <div class="journey-page">
    <header class="journey-header">
      <p class="eyebrow">MY JOURNEY THROUGH THE YEARS</p>
      <h1>岁月足迹</h1>
      <p>记录项目、学习、活动、竞赛和成长经历。</p>
      <div class="header-actions">
        <RouterLink class="add-btn" to="/journey/new">+ 新增经历</RouterLink>
      </div>
    </header>

    <p v-if="loading" class="state-text">加载中...</p>
    <p v-else-if="error" class="state-text error">加载失败：{{ error }}</p>
    <p v-else-if="experiences.length === 0" class="state-text">
      还没有经历，添加第一条吧。
    </p>

    <div v-else class="year-list">
      <section
        v-for="group in yearGroups"
        :key="group.year"
        class="year-group"
      >
        <div class="year-label">{{ group.year }}</div>

        <div class="timeline">
          <article
            v-for="exp in group.items"
            :key="exp.id"
            class="exp-card"
          >
            <span class="category">{{ exp.category }}</span>
            <h2>{{ exp.title }}</h2>
            <p>{{ exp.description }}</p>
            <div class="card-actions">
              <RouterLink :to="`/journey/${exp.id}/edit`">编辑</RouterLink>
              <button type="button" @click="removeExperience(exp.id)">删除</button>
            </div>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.journey-page {
  max-width: 860px;
  margin: 0 auto;
  padding: 48px 20px 80px;
}

.journey-header {
  text-align: center;
  margin-bottom: 42px;
}

.eyebrow {
  margin: 0 0 10px;
  color: #16a34a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.18em;
}

.journey-header h1 {
  margin: 0;
  font-size: 44px;
  color: #111827;
}

.journey-header p:last-child {
  color: #6b7280;
}

.state-text {
  text-align: center;
  color: #6b7280;
}

.state-text.error {
  color: #b91c1c;
}

.year-group {
  display: grid;
  grid-template-columns: 90px 1fr;
  gap: 22px;
  margin-bottom: 30px;
}

.year-label {
  padding-top: 18px;
  font-size: 28px;
  font-weight: 800;
  color: #16a34a;
  text-align: right;
}

.timeline {
  position: relative;
  padding-left: 26px;
  border-left: 2px solid #bbf7d0;
}

.exp-card {
  position: relative;
  margin-bottom: 18px;
  padding: 20px 22px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.05);
}

.exp-card::before {
  content: "";
  position: absolute;
  left: -34px;
  top: 26px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #16a34a;
  border: 3px solid #dcfce7;
}

.category {
  display: inline-block;
  margin-bottom: 8px;
  padding: 4px 10px;
  border-radius: 999px;
  background: #dcfce7;
  color: #166534;
  font-size: 12px;
  font-weight: 700;
}

.exp-card h2 {
  margin: 0 0 8px;
  font-size: 20px;
  color: #111827;
}

.exp-card p {
  margin: 0;
  line-height: 1.7;
  color: #4b5563;
  white-space: pre-wrap;
}

.header-actions {
  margin-top: 18px;
}

.add-btn {
  display: inline-block;
  padding: 10px 18px;
  border-radius: 10px;
  background: #16a34a;
  color: #ffffff;
  text-decoration: none;
  font-size: 14px;
}

.card-actions {
  display: flex;
  gap: 14px;
  margin-top: 14px;
}

.card-actions a,
.card-actions button {
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}

.card-actions a {
  color: #2563eb;
  text-decoration: none;
}

.card-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #dc2626;
}

@media (max-width: 640px) {
  .year-group {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .year-label {
    text-align: left;
    font-size: 24px;
  }
}
</style>
