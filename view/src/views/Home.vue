<template>
  <MainPage/>
  <div>
    <el-table :data="tableData" style="width: 100%">
      <el-table-column prop="name" label="功能名称"></el-table-column>
      <el-table-column align="center" label="操作">
        <template #default="scope">
          <el-button type="primary" size="mini" @click="handleClick(scope.row)">{{scope.row.name}}</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
export default {
  name: 'HomePage'
}
</script>

<script setup>
import MainPage from '../components/MainPage.vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const tableData = [
  { name: '功能1' },
  { name: '功能2' },
  { name: '功能3' },
  { name: '功能4' }
]

const handleClick = (row) => {
  if (row.name === '功能1') {
    router.push('/funtctionOne')
  } else if (row.name === '功能2') {
    router.push('/funtctionTwo')
  } else if (row.name === '功能3') {
    router.push('/funtctionThree')
  } else if (row.name === '功能4') {
    router.push('/funtctionFour')
  }
}


</script>

<style></style>
