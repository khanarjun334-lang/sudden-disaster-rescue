<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { listUsers } from '@/api/userService'

const loading = ref(false)
const userTotal = ref<number | null>(null)

onMounted(async () => {
  loading.value = true
  try {
    // 通过列表接口获取总数
    const data = await listUsers({ page: 1, pageSize: 1, sortBy: 'created_at', sortOrder: 'desc' })
    userTotal.value = data.total
  } catch {} finally { loading.value = false }
})
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="metric">
            <div class="label">用户总数</div>
            <div class="value">{{ userTotal ?? '—' }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="metric">
            <div class="label">系统状态</div>
            <div class="value">正常</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="metric">
            <div class="label">快速入口</div>
            <div class="value">请使用左侧导航</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
  
</template>

<style scoped>
.dashboard { padding: 0.5%; }
.metric { display: flex; flex-direction: column; gap: 8px; }
.label { color: #666; }
.value { font-size: 20px; font-weight: 600; }
</style>