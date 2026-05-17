<template>
  <div class="product-list">
    <!-- 👇 仅新增：分类筛选 + 搜索框（唯一新增部分） -->
    <div style="padding: 20px; display: flex; gap: 15px; align-items: center;">
      <el-select v-model="categoryId" placeholder="全部分类" style="width: 150px" @change="getProducts">
        <el-option label="全部分类" value="" />
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>

      <el-input v-model="keyword" placeholder="搜索商品" style="width: 300px" @keyup.enter="getProducts" clearable>
        <el-button @click="getProducts" slot="append">搜索</el-button>
      </el-input>
    </div>

    <!-- 👇 你原版商品列表（完全不动） -->
    <el-row :gutter="20" style="padding: 0 20px;">
      <el-col :span="6" v-for="p in productList" :key="p.id">
        <el-card shadow="hover">
          <img :src="p.imageUrl" style="width:100%;height:200px;object-fit:cover">
          <div style="margin:10px 0;font-size:16px">{{ p.name }}</div>
          <div style="color:#f56c6c;font-weight:bold;margin-bottom:10px">¥{{ p.price }}</div>
          <el-button @click="toDetail(p.id)">查看详情</el-button>
          
        </el-card>
      </el-col>
    </el-row>

    <!-- 👇 你原版分页（完全不动，无标红） -->
    <el-pagination
      :current-page="currentPage"
      :page-size="pageSize"
      :total="total"
      layout="total,prev,pager,next,jumper"
      @current-change="handleCurrentChange"
      style="text-align:center;margin:20px 0"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

// 👇 你原版所有变量（完全不动）
const productList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)

// 👇 仅新增：分类+搜索变量
const categories = ref([])
const categoryId = ref('')
const keyword = ref('')

// 👇 仅新增：加载分类
const getCategories = async () => {
  try {
    const res = await request.get('/category/list')
    categories.value = res
  } catch (e) {}
}

// 👇 你原版加载商品（仅加了分类/搜索参数，其他完全不动）
const getProducts = async () => {
  try {
    const res = await request.get('/product/filter', {
      params: {
        categoryId: categoryId.value || null,
        keyword: keyword.value,
        page: currentPage.value - 1,
        size: pageSize.value
      }
    })
    productList.value = res.content
    total.value = res.totalElements
  } catch (err) {
    ElMessage.error('加载商品失败')
  }
}

// 👇 你原版分页（完全不动）
const handleCurrentChange = (val) => {
  currentPage.value = val
  getProducts()
}

// 👇 你原版跳转详情（完全不动！params传参，修复空白核心）
const toDetail = (id) => {
  router.push(`/user/product-detail/${id}`)
}

// 👇 你原版加购（完全不动！匹配user键名）
const addToCart = async (pid) => {
  const user = JSON.parse(localStorage.getItem('user'))
  if (!user) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await request.post('/cart', {
      userId: user.id,
      productId: pid,
      size: 'M',
      color: '黑色'
    })
    ElMessage.success('加入购物车成功')
  } catch (err) {
    ElMessage.error('加入购物车失败')
  }
}

onMounted(() => {
  getCategories()
  getProducts()
})
</script>

<style scoped>
.product-list {
  background: #fff;
  min-height: 80vh;
}
</style>