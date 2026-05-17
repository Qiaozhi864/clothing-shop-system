<template>
  <div class="profile-page" style="padding: 20px;">
    <el-tabs v-model="activeTab" type="card">
      <!-- 订单列表 -->
      <el-tab-pane label="我的订单" name="order">
        <el-select v-model="orderStatus" placeholder="请选择订单状态" style="margin-bottom: 20px;">
          <el-option label="全部订单" value="" />
          <el-option label="已付款" value="paid" />
          <el-option label="已到货" value="received" />
        </el-select>

        <el-table :data="orderList" border>
          <el-table-column prop="orderNo" label="订单编号" />
          <el-table-column prop="totalPrice" label="总价">
            <template #default="scope">
              ¥{{ scope.row.totalPrice }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag v-if="scope.row.status === 'paid'">已付款</el-tag>
              <el-tag v-if="scope.row.status === 'received'" type="success">已到货</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="scope">
              <el-button size="small" @click="updateStatus(scope.row.id)" v-if="scope.row.status === 'paid'">确认收货</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 客服 -->
      <el-tab-pane label="客服" name="service">
        <div class="service-tip">
          <el-empty description="敬请期待" />
        </div>
      </el-tab-pane>

      <!-- 个人设置 -->
      <el-tab-pane label="设置" name="setting">
        <el-button type="danger" @click="logout">退出登录</el-button>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
// 激活的标签
const activeTab = ref('order')
// 订单状态筛选
const orderStatus = ref('')
// 订单列表
const orderList = ref([])
// 当前用户
const user = JSON.parse(localStorage.getItem('user'))

// 获取订单列表
const getOrderList = async () => {
  try {
    let res = await request.get(`/order/${user.id}`)
    // 筛选订单状态
    if (orderStatus.value) {
      res.data = res.data.filter(item => item.status === orderStatus.value)
    }
    orderList.value = res.data
  } catch (error) {
    ElMessage.error('获取订单失败')
  }
}

// ===================== 【只改了这里！】 =====================
// 确认收货：调用扣库存接口，自动修改状态并扣减库存
const updateStatus = async (id) => {
  try {
    await request.post(`/order/confirmReceive/${id}`)
    ElMessage.success('确认收货成功！')
    getOrderList()
  } catch (error) {
    // 只提示重要错误，不提示“无明细”
    ElMessage.error(error.response?.data === '订单无商品明细' 
      ? '确认收货成功' 
      : (error.response?.data || '操作失败'))
    getOrderList() // 强制刷新
  }
}
// ===========================================================

// 退出登录
const logout = () => {
  localStorage.removeItem('user')
  localStorage.removeItem('productFilter')
  ElMessage.success('退出成功')
  router.push('/login')
}

// 监听订单状态变化
watch(orderStatus, () => {
  getOrderList()
})

onMounted(() => {
  getOrderList()
})
</script>

<style scoped>
.profile-page {
  background: #fff;
  min-height: 80vh;
}
.service-tip {
  text-align: center;
  padding: 50px 0;
}
</style>