<template>
  <div class="profile-page" style="padding: 20px;">
    <el-tabs v-model="activeTab" type="card">
      <el-tab-pane label="我的订单" name="order">
        <el-select v-model="orderStatus" placeholder="请选择订单状态" style="margin-bottom: 20px;">
          <el-option label="全部订单" value="" />
          <el-option label="已付款" value="paid" />
          <el-option label="已到货" value="received" />
        </el-select>

        <el-table :data="orderList" border v-loading="loading">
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
              <el-button size="small" @click="confirmReceive(scope.row.id)" v-if="scope.row.status === 'paid'">确认收货</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="客服" name="service">
        <div class="service-tip">
          <el-empty description="敬请期待" />
        </div>
      </el-tab-pane>

      <el-tab-pane label="设置" name="setting">
        <el-button type="danger" @click="logout">退出登录</el-button>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('order')
const orderStatus = ref('')
const orderList = ref([])
const loading = ref(false)

const getOrderList = async () => {
  loading.value = true
  try {
    const res = await request.get(`/order/${userStore.userId}`)
    if (orderStatus.value) {
      res.data = res.data.filter(item => item.status === orderStatus.value)
    }
    orderList.value = res.data
  } catch (error) {
    ElMessage.error('获取订单失败')
  } finally {
    loading.value = false
  }
}

const confirmReceive = async (id) => {
  try {
    await ElMessageBox.confirm('确认已收到货吗？', '确认收货', { type: 'warning' })
  } catch {
    return
  }
  try {
    await request.post(`/order/confirmReceive/${id}`)
    ElMessage.success('确认收货成功')
    getOrderList()
  } catch (error) {
    getOrderList()
  }
}

const logout = () => {
  userStore.clearUser()
  ElMessage.success('退出成功')
  router.push('/login')
}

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
