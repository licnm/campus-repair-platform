<template>
  <Layout>
    <div class="user-management">
      <div class="page-header">
        <h2>👥 用户管理</h2>
      </div>

      <el-card shadow="never" v-loading="loading">
        <el-table :data="users" stripe style="width: 100%">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="name" label="姓名" width="120" />
          <el-table-column label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="getRoleType(row.role)" size="small">{{ getRoleName(row.role) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="140" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'danger'" size="small">
                {{ row.enabled ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" link @click="showEditDialog(row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 编辑用户对话框 -->
      <el-dialog v-model="editDialogVisible" title="编辑用户" width="450px">
        <el-form :model="editForm" label-width="80px">
          <el-form-item label="姓名">
            <el-input v-model="editForm.name" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="editForm.phone" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="editForm.role" style="width: 100%">
              <el-option label="学生" value="STUDENT" />
              <el-option label="维修员" value="REPAIRER" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-switch v-model="editForm.enabled" active-text="启用" inactive-text="禁用" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        </template>
      </el-dialog>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAllUsers, updateUser } from '../../api'
import { ElMessage } from 'element-plus'
import Layout from '../../components/Layout.vue'

const loading = ref(true)
const users = ref([])

const editDialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const editForm = reactive({
  name: '',
  phone: '',
  role: 'STUDENT',
  enabled: true
})

onMounted(async () => {
  try {
    const res = await getAllUsers()
    users.value = res.data || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
})

function showEditDialog(user) {
  editingId.value = user.id
  editForm.name = user.name
  editForm.phone = user.phone || ''
  editForm.role = user.role
  editForm.enabled = user.enabled
  editDialogVisible.value = true
}

async function handleSave() {
  saving.value = true
  try {
    await updateUser(editingId.value, { ...editForm })
    ElMessage.success('保存成功')
    editDialogVisible.value = false
    // 刷新列表
    const res = await getAllUsers()
    users.value = res.data || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    saving.value = false
  }
}

function getRoleType(role) {
  const map = { STUDENT: 'success', REPAIRER: 'warning', ADMIN: 'danger' }
  return map[role] || 'info'
}

function getRoleName(role) {
  const map = { STUDENT: '学生', REPAIRER: '维修员', ADMIN: '管理员' }
  return map[role] || role
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<style scoped>
.user-management {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 20px;
  color: #303133;
}
</style>
