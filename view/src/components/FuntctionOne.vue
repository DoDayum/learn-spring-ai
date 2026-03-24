<template>
  <div class="functionOne">
    <h1>功能1</h1>
    <!-- 展示区域 -->
    <div class="chat-container">
      <div 
        v-for="(msg, index) in chatList" 
        :key="index" 
        :class="['chat-message', msg.role === 'user' ? 'user-message' : 'assistant-message']"
      >
        <div class="message-content" v-html="renderMarkdown(msg.content)"></div>
      </div>
    </div>
    <!-- 输入区域和发送区域和错误区域 -->
    <div class="input-container">
      <el-input v-model="input" placeholder="请输入" style="width: 300px;" @keydown.enter="handleClick" />
      <el-button type="primary" size="mini" @click="handleClick" style="margin-left: 10px;">发送</el-button>
      <el-text class="mx-1" type="primary">当前会话id: {{ conversationId }}</el-text>
      <div v-if="error" style="color: red; margin-top: 10px;">{{ error }}</div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useStream } from '../composables/useStream'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { v4 as uuidv4 } from 'uuid'

const input = ref('')
const chatList = ref([])
// 当前页面会话ID（页面打开时生成，刷新/关闭后失效）
const conversationId = ref('')

const { response, error, callStreamApi } = useStream()

const renderMarkdown = (content) => {
  if (!content) return ''
  const html = marked(content)
  return DOMPurify.sanitize(html)
}

// 页面加载时生成/获取conversationId（使用sessionStorage，关闭页面自动清除）
onMounted(() => {
  const STORAGE_KEY = 'funtion_one_cid'
  let cid = sessionStorage.getItem(STORAGE_KEY)
  if (!cid) {
    cid = uuidv4()
    sessionStorage.setItem(STORAGE_KEY, cid)
  }
  conversationId.value = cid
  console.log('当前会话ID:', cid)
})

// 监听response变化，实时更新chatList中最后一条消息
watch(response, (newVal) => {
  if (newVal && chatList.value.length > 0) {
    const lastMsg = chatList.value[chatList.value.length - 1]
    if (lastMsg.role === 'assistant') {
      lastMsg.content = newVal
    }
  }
})

const handleClick = async () => {
  // 添加用户消息
  chatList.value.push({
    role: 'user',
    content: input.value
  })
  
  // 先添加一条空的助手消息
  const assistantIndex = chatList.value.push({
    role: 'assistant',
    content: ''
  }) - 1
  
  try {
    await callStreamApi('/chat/agent/default', {
      text: input.value,
      conversationId: conversationId.value  // 使用固定的conversationId
    })
    // 流式过程中通过watch实时更新内容，这里不再需要重复push
  } catch (err) {
    console.error('调用失败:', err)
    chatList.value[assistantIndex].content = '调用失败: ' + err.message
  }
}
</script>

<style scoped>
/* .functionOne {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
} */

.chat-container {
  max-height: 600px;
  overflow-y: auto;
  padding: 20px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  margin-bottom: 20px;
  background-color: #f9f9f9;
}

.chat-message {
  margin-bottom: 15px;
  display: flex;
  max-width: 70%;
}

.user-message {
  justify-content: flex-end;
  margin-left: auto;
}

.assistant-message {
  justify-content: flex-start;
  margin-right: auto;
}

.message-content {
  padding: 10px 15px;
  border-radius: 18px;
  word-wrap: break-word;
}

.user-message .message-content {
  background-color: #e6e6e6;
  border-bottom-right-radius: 4px;
}

.assistant-message .message-content {
  background-color: #d4edda;
  border-bottom-left-radius: 4px;
}

.input-container {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

/* Markdown content styles */
.message-content {
  line-height: 1.5;
}

.message-content p {
  margin: 0 0 8px 0;
  padding: 0;
}

.message-content pre {
  background-color: rgba(255, 255, 255, 0.8);
  padding: 8px;
  border-radius: 4px;
  overflow-x: auto;
  font-size: 14px;
  margin: 0 0 8px 0;
}

.message-content code {
  background-color: rgba(255, 255, 255, 0.8);
  padding: 2px 6px;
  border-radius: 3px;
  font-family: monospace;
  font-size: 14px;
}

.message-content table {
  border-collapse: collapse;
  width: 100%;
  font-size: 14px;
  margin: 0 0 8px 0;
}

.message-content th,
.message-content td {
  border: 1px solid #ddd;
  padding: 6px;
  text-align: left;
}

.message-content th {
  background-color: #f2f2f2;
}

.message-content img {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 0 0 8px 0;
}
</style>
