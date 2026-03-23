import { ref } from 'vue'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

export const useStream = () => {
  const response = ref('')
  const loading = ref(false)
  const error = ref(null)

  const generateConversationId = () => {
    return Math.random().toString(36).substring(2, 15) + Math.random().toString(36).substring(2, 15)
  }

  const callStreamApi = async (endpoint, data) => {
    response.value = ''
    loading.value = true
    error.value = null

    try {
      const controller = new AbortController()
      const timeoutId = setTimeout(() => controller.abort(), 5 * 60 * 1000)

      // 如果外部没传conversationId，则自动生成
      const requestData = {
        ...data,
        conversationId: data?.conversationId || generateConversationId()
      }

      const res = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        signal: controller.signal,
        body: JSON.stringify(requestData)
      })

      clearTimeout(timeoutId)

      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`)
      }

      const reader = res.body.getReader()
      const decoder = new TextDecoder()
        // eslint-disable-next-line no-constant-condition
      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        const chunk = decoder.decode(value, { stream: true })
        const lines = chunk.split('\n')

        for (const line of lines) {
          const data = line.trim()
          if (data) {
            try {
              let jsonStr = data
              if (data.startsWith('data:')) {
                jsonStr = data.substring(5).trim()
              }
              if (!jsonStr) continue
              const jsonData = JSON.parse(jsonStr)
              if (jsonData.content) {
                response.value += jsonData.content
              }
            } catch (parseError) {
              console.error('JSON解析失败:', parseError, 'Data:', data)
            }
          }
        }
      }
      
      // 流式完成后返回完整响应
      return response.value
    } catch (err) {
      error.value = err.message
      if (err.name === 'AbortError') {
        error.value = 'API调用超时，请稍后重试'
      }
      throw err
    } finally {
      loading.value = false
    }
  }

  return {
    response,
    loading,
    error,
    callStreamApi
  }
}
