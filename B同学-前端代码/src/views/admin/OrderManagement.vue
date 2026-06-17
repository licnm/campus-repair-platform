<template>
  <Layout>
    <div class="order-management">
      <div class="page-header">
        <h2>📋 报修单管理</h2>
        <el-select v-model="filterStatus" placeholder="筛选状态" clearable style="width: 150px">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </div>

      <el-card shadow="never" v-loading="loading">
        <el-table :data="filteredOrders" stripe style="width: 100%">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="title" label="标题" min-width="150" />
          <el-table-column prop="location" label="位置" width="180" />
          <el-table-column label="报修人" width="100">
            <template #default="{ row }">{{ row.student?.name }}</template>
          </el-table-column>
          <el-table-column label="维修员" width="100">
            <template #default="{ row }">{{ row.repairer?.name || '-' }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusName(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'PENDING_ASSIGN'"
                type="primary"
                size="small"
                link
                @click="showAssignDialog(row)"
              >
                分配
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 分配维修员对话框 -->
      <el-dialog v-model="assignDialogVisible" title="分配维修员" width="400px">
        <el-form :model="assignForm" label-width="80px">
          <el-form-item label="报修单">
            <span>{{ currentOrder?.title }}</span>
          </el-form-item>
          <el-form-item label="维修员">
            <el-select v-model="assignForm.repairerId" placeholder="请选择维修员" style="width: 100%">
              <el-option
                v-for="r in repairers"
                :key="r.id"
                :label="r.name + ' (' + r.phone + ')'"
                :value="r.id"
              />
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="assignDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="assigning" @click="handleAssign">确定分配</el-button>
        </template>
      </el-dialog>
    </div>
  </Layout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAllOrders, getRepairers, assignOrder } from '../../api'
import { ElMessage } from 'element-plus'
import Layout from '../../components/Layout.vue'

const loading = ref(true)
const orders = ref([])
const repairers = ref([])
const filterStatus = ref('')

const assignDialogVisible = ref(false)
const assigning = ref(false)
const currentOrder = ref(null)
const assignForm = ref({ repairerId: null })

const statusOptions = [
  { label: '待分配', value: 'PENDING_ASSIGN' },
  { label: '待接单', value: 'PENDING_ACCEPT' },
  { label: '维修中', value: 'REPAIRING' },
  { label: '待评价', value: 'PENDING_RATE' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
]

const filteredOrders = computed(() => {
  if (!filterStatus.value) return orders.value
  return orders.value.filter(o => o.status === filterStatus.value)
})

onMounted(async () => {
  try {
    const [orderRes, repairerRes] = await Promise.all([getAllOrders(), getRepairers()])
    orders.value = orderRes.data || []
    repairers.value = repairerRes.data || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
})

function showAssignDialog(order) {
  currentOrder.value = order
  assignForm.value.repairerId = null
  assignDialogVisible.value = true
}

async function handleAssign() {
  if (!assignForm.value.repairerId) {
    ElMessage.warning('请选择维修员')
    return
  }
  assigning.value = true
  try {
    await assignOrder(currentOrder.value.id, { repairerId: assignForm.value.repairerId })
    ElMessage.success('分配成功')
    assignDialogVisible.value = false
    // 刷新列表
    const res = await getAllOrders()
    orders.value = res.data || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    assigning.value = false
  }
}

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
.order-management {
  max-width: 1400px;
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
</style>
