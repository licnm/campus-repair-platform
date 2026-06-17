<template>
  <Layout>
    <div class="task-list">
      <div class="page-header">
        <h2>🔧 我的任务</h2>
        <el-radio-group v-model="filterStatus" size="small">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="PENDING_ACCEPT">待接单</el-radio-button>
          <el-radio-button value="REPAIRING">维修中</el-radio-button>
          <el-radio-button value="PENDING_RATE">待评价</el-radio-button>
          <el-radio-button value="COMPLETED">已完成</el-radio-button>
        </el-radio-group>
      </div>

      <div v-if="loading" class="loading-box">
        <el-skeleton :rows="3" animated />
      </div>

      <el-empty v-else-if="filteredOrders.length === 0" description="暂无任务" />

      <div v-else class="task-grid">
        <el-card
          v-for="order in filteredOrders"
          :key="order.id"
          class="task-card"
          shadow="hover"
          @click="$router.push(`/repairer/task/${order.id}`)"
        >
          <div class="task-header">
            <h3>{{ order.title }}</h3>
            <el-tag :type="getStatusType(order.status)">{{ getStatusName(order.status) }}</el-tag>
          </div>
          <div class="task-info">
            <div><el-icon><Location /></el-icon> {{ order.location }}</div>
            <div><el-icon><User /></el-icon> {{ order.student?.name }}</div>
            <div><el-icon><Clock /></el-icon> {{ formatTime(order.createdAt) }}</div>
          </div>
          <div class="task-desc" v-if="order.description">
            {{ order.description.substring(0, 50) }}{{ order.description.length > 50 ? '...' : '' }}
          </div>
        </el-card>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getTasks } from '../../api'
import Layout from '../../components/Layout.vue'

const orders = ref([])
const loading = ref(true)
const filterStatus = ref('')

const filteredOrders = computed(() => {
  if (!filterStatus.value) return orders.value
  return orders.value.filter(o => o.status === filterStatus.value)
})

onMounted(async () => {
  try {
    const res = await getTasks()
    orders.value = res.data || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
})

function getStatusType(status) {
  const map = {
    PENDING_ACCEPT: 'info',
    REPAIRING: 'warning',
    PENDING_RATE: 'success',
    COMPLETED: ''
  }
  return map[status] || 'info'
}

function getStatusName(status) {
  const map = {
    PENDING_ASSIGN: '待分配',
    PENDING_ACCEPT: '待接单',
    REPAIRING: '维修中',
    PENDING_RATE: '待评价',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<style scoped>
.task-list {
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
}

.task-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.task-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.task-card:hover {
  transform: translateY(-2px);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.task-header h3 {
  font-size: 15px;
  color: #303133;
}

.task-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 10px;
  color: #909399;
  font-size: 13px;
}

.task-info div {
  display: flex;
  align-items: center;
  gap: 4px;
}

.task-desc {
  color: #c0c4cc;
  font-size: 12px;
  padding-top: 8px;
  border-top: 1px solid #ebeef5;
}

.loading-box {
  padding: 20px;
}
</style>
