<template>
  <div class="user-manage" style="padding: 20px;">
    <div style="margin-bottom: 20px;">
      <el-button type="primary" @click="addDialogVisible = true">添加用户</el-button>
      <el-button type="danger" @click="logout" style="margin-left: 10px;">退出登录</el-button>
    </div>

    <el-table :data="userList" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="role" label="角色">
        <template #default="scope">
          <el-tag v-if="scope.row.role === 'admin'">管理员</el-tag>
          <el-tag v-else>普通用户</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editUser(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="用户管理" v-model="addDialogVisible" width="400px">
      <el-form :model="userForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="userForm.password" type="password" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userForm.role">
            <el-option label="普通用户" value="user" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
      </el-form>
      <template v-slot:footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const userList = ref([])
const addDialogVisible = ref(false)
const userForm = ref({
  id: null,
  username: '',
  password: '',
  role: 'user'
})

const getUserList = async () => {
  try {
    const res = await request.get('/user/all')
    userList.value = res.data
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  }
}

const editUser = (row) => {
  userForm.value = { ...row }
  addDialogVisible.value = true
}

const saveUser = async () => {
  try {
    if (userForm.value.id) {
      await request.put('/user', userForm.value)
      ElMessage.success('修改成功')
    } else {
      await request.post('/user/register', userForm.value)
      ElMessage.success('添加成功')
    }
    addDialogVisible.value = false
    userForm.value = { id: null, username: '', password: '', role: 'user' }
    getUserList()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '删除确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await request.delete(`/user/${id}`)
    ElMessage.success('删除成功')
    getUserList()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const logout = () => {
  userStore.clearUser()
  ElMessage.success('退出登录成功')
  router.push('/login')
}

onMounted(() => {
  getUserList()
})
</script>

<style scoped>
.user-manage {
  background: #fff;
  min-height: 80vh;
}
</style>
