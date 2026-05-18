<template>
  <div class="product-detail" v-if="product" v-loading="loading">
    <el-row :gutter="20" style="padding: 20px;">
      <el-col :span="8">
        <img :src="product.imageUrl || 'https://picsum.photos/400/400'" class="detail-img" />
      </el-col>
      <el-col :span="16">
        <h2>{{ product.name }}</h2>
        <div class="price">¥{{ product.price }}</div>
        <div class="desc">{{ product.description || '暂无商品描述' }}</div>

        <div class="select-item">
          <label>尺码：</label>
          <el-radio-group v-model="selectedSize" required>
            <el-radio v-for="size in sizeList" :label="size" :key="size">{{ size }}</el-radio>
          </el-radio-group>
        </div>

        <div class="select-item">
          <label>颜色：</label>
          <el-radio-group v-model="selectedColor" required>
            <el-radio v-for="color in colorList" :label="color" :key="color">{{ color }}</el-radio>
          </el-radio-group>
        </div>

        <el-button type="primary" size="large" @click="addToCart" style="margin-top: 20px;">加入购物车</el-button>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const product = ref(null)
const loading = ref(false)
const selectedSize = ref('')
const selectedColor = ref('')
const sizeList = ref([])
const colorList = ref([])

const getProductDetail = async () => {
  loading.value = true
  try {
    const res = await request.get(`/product/${route.params.id}`)
    product.value = res.data
    sizeList.value = product.value.size ? product.value.size.split(',') : ['S', 'M', 'L', 'XL']
    colorList.value = product.value.color ? product.value.color.split(',') : ['黑色', '白色', '蓝色']
    selectedSize.value = sizeList.value[0]
    selectedColor.value = colorList.value[0]
  } catch (error) {
    ElMessage.error('获取商品详情失败')
    router.push('/user/product-list')
  } finally {
    loading.value = false
  }
}

const addToCart = async () => {
  if (!selectedSize.value || !selectedColor.value) {
    ElMessage.warning('请选择尺码和颜色')
    return
  }
  try {
    await request.post('/cart', {
      userId: userStore.userId,
      productId: product.value.id,
      size: selectedSize.value,
      color: selectedColor.value
    })
    ElMessage.success('加入购物车成功')
    router.push('/user/cart')
  } catch (error) {
    // 拦截器已处理
  }
}

onMounted(() => {
  getProductDetail()
})
</script>

<style scoped>
.product-detail {
  background: #fff;
  min-height: 80vh;
}
.detail-img {
  width: 100%;
  height: 400px;
  object-fit: cover;
  border: 1px solid #eee;
}
.price {
  font-size: 24px;
  color: #f56c6c;
  margin: 10px 0;
}
.desc {
  margin: 20px 0;
  color: #666;
  line-height: 1.6;
}
.select-item {
  margin: 15px 0;
}
.select-item label {
  display: inline-block;
  width: 60px;
  font-weight: bold;
}
</style>
