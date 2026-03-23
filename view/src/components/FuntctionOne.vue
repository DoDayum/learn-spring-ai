<template>
  <div class="functionOne">
    <h1>功能1</h1>
    <el-row>
      <el-col :span="4">
      <el-input v-model="input" placeholder="请输入" />
      </el-col>
      <el-col :span="4">
        <el-button type="primary" size="mini" @click="handleClick">发送</el-button>
      </el-col>
    </el-row>
    <div v-if="error" style="color: red; margin-top: 10px;">{{ error }}</div>
    <div style="background-color: aquamarine; padding: 10px;" v-html="response"></div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useStream } from '../composables/useStream'

const input = ref('')
const { response, error, callStreamApi } = useStream()


const handleClick = async () => {
  await callStreamApi('http://localhost:8080/chat/agent/default', {
    text: input.value
  })
}
</script>

<style scoped>
</style>
