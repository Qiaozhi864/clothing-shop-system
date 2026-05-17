<template>
  <div class="cart-page" style="padding: 20px;">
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
          <el-button type="danger" size="small" @click="deleteCart(scope.row.id)">删除</el-button>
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
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
// 购物车列表
const cartList = ref([])
// 选中的商品ID
const selectedIds = ref([])
// 当前用户
const user = JSON.parse(localStorage.getItem('user'))

// 获取购物车列表
const getCartList = async () => {
  try {
    const res = await request.get(`/cart/${user.id}`)
    // 补充商品名称和价格（实际项目可通过联表查询优化）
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
  }
}

// 选择商品事件
const handleSelectionChange = (val) => {
  selectedIds.value = val.map(item => item.id)
}

// 删除购物车项
const deleteCart = async (id) => {
  try {
    await request.delete(`/cart/${id}`)
    ElMessage.success('删除成功')
    getCartList()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

// 计算总价
const totalPrice = computed(() => {
  return cartList.value
    .filter(item => selectedIds.value.includes(item.id))
    .reduce((sum, item) => sum + Number(item.price), 0)
    .toFixed(2)
})

// 结账生成订单
const checkout = async () => {
  try {
    await request.post('/order', {
      userId: user.id,
      totalPrice: totalPrice.value,
      status: 'paid' // 直接设为已付款，简化流程
    })
    // 清空选中的购物车项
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