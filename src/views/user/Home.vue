<template>
  <div class="user-home">
    <el-header style="text-align: center; font-size: 20px; background-color: #fff; border-bottom: 1px solid #e6e6e6;">
      <el-menu :default-active="activeMenu" mode="horizontal" background-color="#fff" text-color="#333" active-text-color="#409EFF">
        <el-menu-item index="product-list" @click="goTo('product-list')">首页</el-menu-item>
        <el-menu-item index="cart" @click="goTo('cart')">购物车</el-menu-item>
        <el-menu-item index="profile" @click="goTo('profile')">我</el-menu-item>
      </el-menu>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const activeMenu = ref(route.path.split('/')[2])

// 跳转方法
const goTo = (path) => {
  activeMenu.value = path
  router.push(`/user/${path}`)
}

// 监听路由变化
watch(
  () => route.path,
  (newPath) => {
    activeMenu.value = newPath.split('/')[2]
  }
)
</script>

<style scoped>
.user-home {
  height: 100vh;
}
</style>