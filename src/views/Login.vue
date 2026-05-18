<template>
  <div class="login-container">
    <el-card title="服装网店登录" shadow="hover">
      <el-form :model="loginForm" label-width="80px" class="login-form" :rules="rules" ref="loginFormRef">
        <el-form-item label="用户类型">
          <el-radio-group v-model="loginForm.role">
            <el-radio label="user">普通用户</el-radio>
            <el-radio label="admin">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item v-if="loginForm.role === 'user'">
          <el-button type="text" @click="registerDialogVisible = true">注册账号</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="login" class="login-btn" :loading="loading">登录</el-button>
        </el-form-item>
      </el-form>

      <el-dialog title="用户注册" v-model="registerDialogVisible" width="400px">
        <el-form :model="registerForm" label-width="80px">
          <el-form-item label="用户名">
            <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码"></el-input>
          </el-form-item>
        </el-form>
        <template v-slot:footer>
          <el-button @click="registerDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="register">注册</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const loginFormRef = ref(null)

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const loginForm = ref({
  username: '',
  password: '',
  role: 'user'
})

const registerDialogVisible = ref(false)
const registerForm = ref({
  username: '',
  password: ''
})

const login = async () => {
  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await request.post('/user/login', loginForm.value)
    if (res.code === 200) {
      userStore.setUser(res.data)
      ElMessage.success('登录成功')
      if (loginForm.value.role === 'user') {
        router.push('/user/product-list')
      } else {
        router.push('/admin/user-manage')
      }
    } else {
      ElMessage.error(res.msg)
    }
  } catch (error) {
    // 拦截器已处理通用错误
  } finally {
    loading.value = false
  }
}

const register = async () => {
  try {
    const res = await request.post('/user/register', registerForm.value)
    if (res.code === 200) {
      ElMessage.success(res.msg)
      registerDialogVisible.value = false
      registerForm.value = { username: '', password: '' }
    } else {
      ElMessage.error(res.msg)
    }
  } catch (error) {
    // 拦截器已处理
  }
}
</script>

<style scoped>
.login-container {
  width: 450px;
  margin: 100px auto;
}
.login-form {
  margin-top: 20px;
}
.login-btn {
  width: 100%;
}
</style>
