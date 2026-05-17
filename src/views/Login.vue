<template>
  <div class="login-container">
    <el-card title="服装网店登录" shadow="hover">
      <el-form :model="loginForm" label-width="80px" class="login-form">
        <el-form-item label="用户类型">
          <el-radio-group v-model="loginForm.role">
            <el-radio label="user">普通用户</el-radio>
            <el-radio label="admin">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item v-if="loginForm.role === 'user'">
          <el-button type="text" @click="registerDialogVisible = true">注册账号</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="login" class="login-btn">登录</el-button>
        </el-form-item>
      </el-form>

      <!-- 注册弹窗 -->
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

const router = useRouter()
// 登录表单
const loginForm = ref({
  username: '',
  password: '',
  role: 'user'
})
// 注册弹窗显隐
const registerDialogVisible = ref(false)
// 注册表单
const registerForm = ref({
  username: '',
  password: ''
})

// 登录方法
const login = async () => {
  try {
    const res = await request.post('/user/login', loginForm.value)
    if (res.code === 200) {
      localStorage.setItem('user', JSON.stringify(res.data))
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
    ElMessage.error('用户名或密码错误，请重新尝试')
  }
}

// 注册方法
const register = async () => {
  try {
    const res = await request.post('/user/register', registerForm.value)
    if (res.code === 200) {
      ElMessage.success(res.msg)
      registerDialogVisible.value = false
      // 清空注册表单
      registerForm.value = { username: '', password: '' }
    } else {
      ElMessage.error(res.msg)
    }
  } catch (error) {
    ElMessage.error('注册失败，请重试')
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