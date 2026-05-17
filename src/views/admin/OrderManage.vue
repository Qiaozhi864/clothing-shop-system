<template>
  <div class="order-manage" style="padding: 20px;">
    <el-table :data="orderList" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="orderNo" label="订单编号" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="totalPrice" label="总价" width="100">
        <template #default="scope">
          ¥{{ scope.row.totalPrice }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'paid'">已付款</el-tag>
          <el-tag v-if="scope.row.status === 'received'" type="success">已到货</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editOrder(scope.row)">编辑状态</el-button>
          <el-button size="small" type="danger" @click="deleteOrder(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 编辑订单状态弹窗 -->
    <el-dialog title="修改订单状态" v-model="editDialogVisible" width="300px">
      <el-form :model="orderForm" label-width="80px">
        <el-form-item label="订单状态">
          <el-select v-model="orderForm.status">
            <el-option label="已付款" value="paid" />
            <el-option label="已到货" value="received" />
          </el-select>
        </el-form-item>
      </el-form>
      <template v-slot:footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveOrder">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

// 订单列表
const orderList = ref([])
// 编辑弹窗显隐
const editDialogVisible = ref(false)
// 订单表单
const orderForm = ref({
  id: null,
  status: 'paid'
})

// 获取订单列表
const getOrderList = async () => {
  try {
    const res = await request.get('/order/all')
    orderList.value = res.data
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  }
}

// 编辑订单
const editOrder = (row) => {
  orderForm.value = { id: row.id, status: row.status }
  editDialogVisible.value = true
}

// 保存订单状态
const saveOrder = async () => {
  try {
    await request.put('/order', orderForm.value)
    ElMessage.success('修改成功')
    editDialogVisible.value = false
    getOrderList()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 删除订单
const deleteOrder = async (id) => {
  try {
    await request.delete(`/order/${id}`)
    ElMessage.success('删除成功')
    getOrderList()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  getOrderList()
})
</script>

<style scoped>
.order-manage {
  background: #fff;
  min-height: 80vh;
}
</style>