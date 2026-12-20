<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getData, postData, deleteData, API_BASE } from '../http.js'

const route = useRoute()
const router = useRouter()

const article = ref(null)
const error = ref('')
const removing = ref(false)

// W12：一次性摘要状态
const summary = ref('')
const summarizing = ref(false)
const summaryError = ref('')

// W13：流式摘要状态。idle / streaming / done / error
let eventSource = null
const streamText = ref('')
const streamState = ref('idle')

onMounted(async () => {
    try {
        article.value = await getData(`/articles/${route.params.id}`)
    } catch (e) {
        error.value = e.message
    }
})

onUnmounted(() => {
    if (eventSource) eventSource.close()
})

async function askSummary() {
    if (!article.value?.id) return

    if (eventSource) eventSource.close()
    streamText.value = ''
    streamState.value = 'idle'

    summary.value = ''
    summaryError.value = ''
    summarizing.value = true

    try {
        const data = await postData('/ai/articles/summarize', {
            articleId: Number(article.value.id)
        })
        summary.value = data.summary
    } catch (e) {
        summaryError.value = e.message
    } finally {
        summarizing.value = false
    }
}

function askSummaryStream() {
    if (!article.value?.id) return

    if (eventSource) eventSource.close()

    summary.value = ''
    summaryError.value = ''
    streamText.value = ''
    streamState.value = 'streaming'

    eventSource = new EventSource(
        `${API_BASE}/ai/articles/summarize/stream?articleId=${article.value.id}`
    )

    eventSource.onmessage = event => {
        let message
        try {
            message = JSON.parse(event.data)
        } catch {
            eventSource.close()
            streamState.value = 'error'
            return
        }

        if (message.done) {
            eventSource.close()
            streamState.value = 'done'
            return
        }

        streamText.value += message.text || ''
    }

    eventSource.onerror = () => {
        if (eventSource) eventSource.close()
        // 已经收到的文字继续保留；清空会把“中途断流”伪装成从未发生。
        streamState.value = 'error'
    }
}

async function removeArticle() {
    if (!article.value?.id) return
    if (!confirm('确定删除这篇文章？此操作不可撤销。')) return

    removing.value = true
    try {
        await deleteData(`/articles/${article.value.id}`)
        router.push('/')
    } catch (e) {
        error.value = e.message
        removing.value = false
    }
}
</script>

<template>
    <div class="page">
        <h1>文章详情</h1>

        <p v-if="error" class="error">加载失败：{{ error }}</p>

        <article v-else-if="article">
            <h2>{{ article.title }}</h2>
            <p class="meta">#{{ article.id }} · {{ article.createdAt }}</p>
            <p class="content">{{ article.content }}</p>

            <section class="ai-panel">
                <div class="ai-head">
                    <h3>AI 摘要</h3>
                    <div class="ai-buttons">
                        <button
                            class="btn btn-primary"
                            :disabled="streamState === 'streaming'"
                            @click="askSummaryStream"
                        >
                            {{ streamState === 'streaming' ? 'AI 正在输出…' : '流式生成摘要' }}
                        </button>
                        <button
                            class="btn btn-ghost"
                            :disabled="summarizing"
                            @click="askSummary"
                        >
                            {{ summarizing ? '生成中…' : '一次性生成' }}
                        </button>
                    </div>
                </div>

                <!-- W12：一次性返回 -->
                <p v-if="summaryError" class="ai-error">{{ summaryError }}</p>
                <p v-else-if="summarizing" class="ai-pending">大脑正在读这篇文章...</p>
                <div v-else-if="summary" class="ai-result">
                    <span class="ai-label">建议 —— 请对照原文核验后再采用</span>
                    <p>{{ summary }}</p>
                </div>

                <!-- W13：流式追加 -->
                <div v-if="streamState === 'streaming'" class="ai-stream">
                    <span class="ai-label">建议 —— 生成中</span>
                    <p class="ai-text">{{ streamText }}<span class="cursor">▌</span></p>
                </div>

                <div v-else-if="streamState === 'done'" class="ai-stream">
                    <span class="ai-label label-done">✓ 已完成 —— 请对照原文核验后再采用</span>
                    <p class="ai-text">{{ streamText }}</p>
                </div>

                <div v-else-if="streamState === 'error'" class="ai-stream">
                    <span class="ai-label label-error">⚠ 连接中断，以下是已到达的部分</span>
                    <p class="ai-text">{{ streamText }}</p>
                    <p class="ai-error">摘要没有完整生成，可以重试。</p>
                    <button class="btn btn-primary btn-small" @click="askSummaryStream">重试</button>
                </div>
            </section>

            <div class="actions">
                <router-link to="/">← 返回列表</router-link>
                <router-link class="edit-link" :to="`/articles/${article.id}/edit`">编辑文章</router-link>
                <button
                    class="delete-button"
                    :disabled="removing"
                    @click="removeArticle"
                >
                    {{ removing ? '删除中...' : '删除文章' }}
                </button>
            </div>
        </article>

        <p v-else class="loading">加载中...</p>
    </div>
</template>

<style scoped>
.page { max-width: 760px; margin: 40px auto; padding: 0 16px; font-family: system-ui, sans-serif; }
.meta { color: #7f8c8d; font-size: 13px; }
.content { white-space: pre-wrap; line-height: 1.7; }
.error, .ai-error { color: #c0392b; }
.loading, .ai-pending { color: #7f8c8d; }
a { color: #42b883; text-decoration: none; }
.actions { display: flex; gap: 16px; align-items: center; margin-top: 20px; flex-wrap: wrap; }
.edit-link { color: #2563eb !important; }

.delete-button {
    border: 0;
    border-radius: 8px;
    padding: 8px 14px;
    background: #dc2626;
    color: #fff;
    cursor: pointer;
}
.delete-button:disabled { opacity: .6; cursor: not-allowed; }

.ai-panel {
    margin: 24px 0;
    padding: 16px;
    border: 1px solid #dbeafe;
    border-radius: 12px;
    background: #f8fbff;
}
.ai-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
}
.ai-panel h3 { margin: 0; }
.ai-buttons { display: flex; gap: 8px; flex-wrap: wrap; }

.btn {
    border-radius: 8px;
    padding: 8px 13px;
    cursor: pointer;
    font: inherit;
}
.btn:disabled { opacity: .6; cursor: not-allowed; }
.btn-primary { border: 0; background: #2563eb; color: #fff; }
.btn-ghost { border: 1px solid #cbd5e1; background: #fff; color: #334155; }
.btn-small { padding: 5px 12px; font-size: 13px; }

.ai-result, .ai-stream { margin-top: 14px; line-height: 1.7; }
.ai-text { margin: 8px 0 0; white-space: pre-wrap; }
.ai-label {
    display: inline-block;
    margin-bottom: 6px;
    padding: 3px 10px;
    border-radius: 999px;
    background: #fef3c7;
    color: #92400e;
    font-size: 13px;
    font-weight: 700;
}
.label-done { background: #dcfce7; color: #166534; }
.label-error { background: #fee2e2; color: #991b1b; }
.cursor { color: #2563eb; animation: blink 1s steps(1) infinite; }

@keyframes blink {
    50% { opacity: 0; }
}
</style>
