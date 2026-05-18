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
          <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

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
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const orderList = ref([])
const editDialogVisible = ref(false)
const orderForm = ref({
  id: null,
  status: 'paid'
})

const getOrderList = async () => {
  try {
    const res = await request.get('/order/all')
    orderList.value = res.data
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  }
}

const editOrder = (row) => {
  orderForm.value = { id: row.id, status: row.status }
  editDialogVisible.value = true
}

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

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该订单吗？', '删除确认', { type: 'warning' })
  } catch {
    return
  }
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
