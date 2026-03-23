<template>
  <div class="functionOne">
    <h1>功能1</h1>
    <!-- 展示区域 -->
    <div>
      <el-table :data="chatList">
        <el-table-column prop="role" label="角色" />
        <el-table-column prop="content" label="内容" />
      </el-table>
    </div>
    <!-- 输入区域和发送区域和错误区域 -->
    <el-row>
      <el-col :span="4">
      <el-input v-model="input" placeholder="请输入" />
      </el-col>
      <el-col :span="4">
        <el-button type="primary" size="mini" @click="handleClick">发送</el-button>
      </el-col>
    </el-row>
        <div v-if="error" style="color: red; margin-top: 10px;">{{ error }}</div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useStream } from '../composables/useStream'

const input = ref('')
const chatList = ref([])
// 当前页面会话ID（页面打开时生成，刷新/关闭后失效）
const conversationId = ref('')

const { response, error, callStreamApi } = useStream()

// 页面加载时生成/获取conversationId（使用sessionStorage，关闭页面自动清除）
onMounted(() => {
  const STORAGE_KEY = 'funtion_one_cid'
  let cid = sessionStorage.getItem(STORAGE_KEY)
  if (!cid) {
    cid = Math.random().toString(36).substring(2, 15) + Math.random().toString(36).substring(2, 15)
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
</style>
