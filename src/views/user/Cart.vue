<template>
  <div class="cart-page" style="padding: 20px;" v-loading="loading">
    <el-table :data="cartList" border @selection-change="handleSelectionChange" style="margin-bottom: 20px;">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="productName" label="商品名称">
        <template #default="scope">
          {{ scope.row.productName || '未知商品' }}
        </template>
      </el-table-column>
      <el-table-column prop="size" label="尺码" />
      <el-table-column prop="color" label="颜色" />
      <el-table-column prop="price" label="单价">
        <template #default="scope">
          ¥{{ scope.row.price || 0 }}
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="text-align: right; margin-bottom: 20px;">
      <span>总计：¥{{ totalPrice }}</span>
    </div>

    <div style="text-align: right;">
      <el-button type="primary" @click="checkout" :disabled="selectedIds.length === 0">结账</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const cartList = ref([])
const selectedIds = ref([])
const loading = ref(false)

const getCartList = async () => {
  loading.value = true
  try {
    const res = await request.get(`/cart/${userStore.userId}`)
    const cartData = await Promise.all(
      res.data.map(async (item) => {
        const productRes = await request.get(`/product/${item.productId}`)
        return {
          ...item,
          productName: productRes.data.name,
          price: productRes.data.price
        }
      })
    )
    cartList.value = cartData
  } catch (error) {
    ElMessage.error('获取购物车失败')
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (val) => {
  selectedIds.value = val.map(item => item.id)
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '删除确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await request.delete(`/cart/${id}`)
    ElMessage.success('删除成功')
    getCartList()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const totalPrice = computed(() => {
  return cartList.value
    .filter(item => selectedIds.value.includes(item.id))
    .reduce((sum, item) => sum + Number(item.price), 0)
    .toFixed(2)
})

const checkout = async () => {
  try {
    await request.post('/order', {
      userId: userStore.userId,
      totalPrice: totalPrice.value,
      status: 'paid'
    })
    await Promise.all(
      selectedIds.value.map(id => request.delete(`/cart/${id}`))
    )
    ElMessage.success('订单创建成功')
    router.push('/user/profile')
  } catch (error) {
    ElMessage.error('结账失败')
  }
}

onMounted(() => {
  getCartList()
})
</script>

<style scoped>
.cart-page {
  background: #fff;
  min-height: 80vh;
}
</style>
