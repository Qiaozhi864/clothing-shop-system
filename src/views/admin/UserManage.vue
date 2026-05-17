<template>
  <div class="user-manage" style="padding: 20px;">
    <!-- 按钮组：添加用户 + 退出登录 -->
    <div style="margin-bottom: 20px;">
      <el-button type="primary" @click="addDialogVisible = true">添加用户</el-button>
      <!-- 🔥 新增：退出登录按钮 -->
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
          <el-button size="small" type="danger" @click="deleteUser(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑用户弹窗 -->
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
import { ElMessage } from 'element-plus'
// 🔥 新增：导入路由
import { useRouter } from 'vue-router'
import request from '@/utils/request'

// 🔥 新增：路由实例
const router = useRouter()

// 用户列表
const userList = ref([])
// 添加/编辑弹窗显隐
const addDialogVisible = ref(false)
// 用户表单
const userForm = ref({
  id: null,
  username: '',
  password: '',
  role: 'user'
})

// 获取用户列表
const getUserList = async () => {
  try {
    const res = await request.get('/user/all')
    userList.value = res.data
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  }
}

// 编辑用户
const editUser = (row) => {
  userForm.value = { ...row }
  addDialogVisible.value = true
}

// 保存用户
const saveUser = async () => {
  try {
    if (userForm.value.id) {
      // 编辑
      await request.put('/user', userForm.value)
      ElMessage.success('修改成功')
    } else {
      // 添加
      await request.post('/user/register', userForm.value)
      ElMessage.success('添加成功')
    }
    addDialogVisible.value = false
    // 重置表单
    userForm.value = { id: null, username: '', password: '', role: 'user' }
    getUserList()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 删除用户
const deleteUser = async (id) => {
  try {
    await request.delete(`/user/${id}`)
    ElMessage.success('删除成功')
    getUserList()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

// 🔥 新增：退出登录方法
const logout = () => {
  // 清除本地登录信息
  localStorage.removeItem('user')
  // 提示成功
  ElMessage.success('退出登录成功')
  // 跳转到登录页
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