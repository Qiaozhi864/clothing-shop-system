<template>
  <div class="product-list">
    <div style="padding: 20px; display: flex; gap: 15px; align-items: center;">
      <el-select v-model="categoryId" placeholder="全部分类" style="width: 150px" @change="getProducts">
        <el-option label="全部分类" value="" />
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>

      <el-input v-model="keyword" placeholder="搜索商品" style="width: 300px" @keyup.enter="getProducts" clearable>
        <el-button @click="getProducts" slot="append">搜索</el-button>
      </el-input>
    </div>

    <el-row :gutter="20" style="padding: 0 20px;" v-loading="loading">
      <el-col :span="6" v-for="p in productList" :key="p.id">
        <el-card shadow="hover">
          <img :src="p.imageUrl" style="width:100%;height:200px;object-fit:cover">
          <div style="margin:10px 0;font-size:16px">{{ p.name }}</div>
          <div style="color:#f56c6c;font-weight:bold;margin-bottom:10px">¥{{ p.price }}</div>
          <el-button @click="toDetail(p.id)">查看详情</el-button>
        </el-card>
      </el-col>
    </el-row>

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

const productList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const loading = ref(false)

const categories = ref([])
const categoryId = ref('')
const keyword = ref('')

const getCategories = async () => {
  try {
    const res = await request.get('/category/list')
    categories.value = res
  } catch (e) {}
}

const getProducts = async () => {
  loading.value = true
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
  } finally {
    loading.value = false
  }
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  getProducts()
}

const toDetail = (id) => {
  router.push(`/user/product-detail/${id}`)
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
