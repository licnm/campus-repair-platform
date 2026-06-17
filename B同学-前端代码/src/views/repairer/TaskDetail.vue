<template>
  <Layout>
    <div class="task-detail" v-loading="loading">
      <div class="page-header">
        <el-button @click="$router.back()" :icon="'ArrowLeft'">返回</el-button>
        <h2>任务详情</h2>
      </div>

      <template v-if="order">
        <!-- 报修信息 -->
        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>报修信息</span>
              <el-tag :type="getStatusType(order.status)">{{ getStatusName(order.status) }}</el-tag>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="标题">{{ order.title }}</el-descriptions-item>
            <el-descriptions-item label="位置">{{ order.location }}</el-descriptions-item>
            <el-descriptions-item label="报修人">{{ order.student?.name }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ order.student?.phone }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatTime(order.createdAt) }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatTime(order.updatedAt) }}</el-descriptions-item>
            <el-descriptions-item label="详细描述" :span="2">{{ order.description }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 操作区域 -->
        <el-card class="action-card" shadow="never">
          <!-- 待接单：接单按钮 -->
          <div v-if="order.status === 'PENDING_ACCEPT'" class="action-section">
            <el-button type="primary" size="large" :loading="acting" @click="handleAccept">
              接 单
            </el-button>
            <p class="hint">接单后请及时处理维修任务</p>
          </div>

          <!-- 维修中：完成按钮 + 日志输入 -->
          <div v-if="order.status === 'REPAIRING'" class="action-section">
            <el-form :model="completeForm" label-width="80px">
              <el-form-item label="维修记录">
                <el-input
                  v-model="completeForm.content"
                  type="textarea"
                  :rows="3"
                  placeholder="请填写维修处理情况（可选）"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="success" size="large" :loading="acting" @click="handleComplete">
                  完成维修
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- 待评价 -->
          <div v-if="order.status === 'PENDING_RATE'" class="action-section">
            <el-result icon="success" title="维修已完成" sub-title="等待学生评价" />
          </div>

          <!-- 已完成 -->
          <div v-if="order.status === 'COMPLETED'" class="action-section">
            <el-result icon="success" title="已完成" :sub-title="'学生评分：' + (orderRating?.score || '暂无') + '分'" />
          </div>
        </el-card>

        <!-- 维修日志 -->
        <el-card class="log-card" shadow="never" v-if="logs.length">
          <template #header><span>操作记录</span></template>
          <el-timeline>
            <el-timeline-item
              v-for="log in logs"
              :key="log.id"
              :timestamp="formatTime(log.createdAt)"
              placement="top"
            >
              {{ log.content }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </template>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, acceptOrder, completeOrder } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import Layout from '../../components/Layout.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const acting = ref(false)

const order = ref(null)
const logs = ref([])
const orderRating = ref(null)

const completeForm = reactive({
  content: ''
})

onMounted(async () => {
  try {
    const res = await getOrderDetail(route.params.id)
    order.value = res.data.order
    logs.value = res.data.logs || []
    orderRating.value = res.data.rating
  } catch (e) {
    router.back()
  } finally {
    loading.value = false
  }
})

async function handleAccept() {
  try {
    await ElMessageBox.confirm('确认接单吗？', '确认接单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
  } catch {
    return
  }

  acting.value = true
  try {
    await acceptOrder(route.params.id)
    ElMessage.success('已接单，请尽快完成维修')
    const res = await getOrderDetail(route.params.id)
    order.value = res.data.order
    logs.value = res.data.logs || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    acting.value = false
  }
}

async function handleComplete() {
  try {
    await ElMessageBox.confirm('确认维修已完成？', '确认完成', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
  } catch {
    return
  }

  acting.value = true
  try {
    await completeOrder(route.params.id, { content: completeForm.content })
    ElMessage.success('维修已完成')
    const res = await getOrderDetail(route.params.id)
    order.value = res.data.order
    logs.value = res.data.logs || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    acting.value = false
  }
}

function getStatusType(status) {
  const map = {
    PENDING_ASSIGN: 'warning',
    PENDING_ACCEPT: 'info',
    REPAIRING: 'warning',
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
.task-detail {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
}

.info-card, .action-card, .log-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-section {
  padding: 20px 0;
  text-align: center;
}

.hint {
  margin-top: 12px;
  color: #909399;
  font-size: 13px;
}
</style>
