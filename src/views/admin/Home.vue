<template>
  <div class="admin-home">
    <el-container style="height: 100vh;">
      <el-aside width="200px" style="background-color: #e6e6e6;">
        <el-menu :default-active="activeMenu" class="el-menu-vertical-demo" @select="handleMenuSelect">
          <el-menu-item index="user-manage">
            <el-icon><User /></el-icon>
            <span slot="title">用户管理</span>
          </el-menu-item>
          <el-menu-item index="product-manage">
            <el-icon><Goods /></el-icon>
            <span slot="title">商品管理</span>
          </el-menu-item>
          <el-menu-item index="order-manage">
            <el-icon><ShoppingTrolley /></el-icon>
            <span slot="title">订单管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { User, Goods, ShoppingTrolley } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const activeMenu = ref(route.path.split('/')[2] || 'user-manage')

// 菜单选择事件
const handleMenuSelect = (key) => {
  activeMenu.value = key
  router.push(`/admin/${key}`)
}

// 监听路由变化
watch(
  () => route.path,
  (newPath) => {
    activeMenu.value = newPath.split('/')[2] || 'user-manage'
  }
)
</script>

<style scoped>
.admin-home {
  height: 100vh;
}
.el-aside {
  color: #333;
}
</style>