<template>
  <Layout>
    <div class="my-orders">
      <div class="page-header">
        <h2>📋 我的报修单</h2>
        <el-button type="primary" @click="$router.push('/student/submit')">
          <el-icon><Plus /></el-icon> 提交报修
        </el-button>
      </div>

      <div v-if="loading" class="loading-box">
        <el-skeleton :rows="3" animated />
      </div>

      <el-empty v-else-if="orders.length === 0" description="暂无报修单，快去提交吧！" />

      <div v-else class="order-list">
        <el-card
          v-for="order in orders"
          :key="order.id"
          class="order-card"
          shadow="hover"
          @click="$router.push(`/student/order/${order.id}`)"
        >
          <div class="order-header">
            <h3>{{ order.title }}</h3>
            <el-tag :type="getStatusType(order.status)">{{ getStatusName(order.status) }}</el-tag>
          </div>
          <div class="order-info">
            <span><el-icon><Location /></el-icon> {{ order.location }}</span>
            <span><el-icon><Clock /></el-icon> {{ formatTime(order.createdAt) }}</span>
          </div>
        </el-card>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyOrders } from '../../api'
import Layout from '../../components/Layout.vue'

const orders = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getMyOrders()
    orders.value = res.data || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
})

function getStatusType(status) {
  const map = {
    PENDING_ASSIGN: 'warning',
    PENDING_ACCEPT: 'info',
    REPAIRING: 'primary',
    PENDING_RATE: 'success',
    COMPLETED: '',
    CANCELLED: 'danger'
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
.my-orders {
  max-width: 900px;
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

.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.order-card:hover {
  transform: translateY(-2px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-header h3 {
  font-size: 16px;
  color: #303133;
}

.order-info {
  display: flex;
  gap: 24px;
  color: #909399;
  font-size: 13px;
}

.order-info span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.loading-box {
  padding: 20px;
}
</style>
