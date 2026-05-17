<template>
  <div class="product-manage" style="padding: 20px;">
    <el-button type="primary" @click="addDialogVisible = true" style="margin-bottom: 20px;">添加商品</el-button>

    <el-table :data="productList" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="商品名称" />
      <el-table-column prop="price" label="价格" width="100" />
      <!-- 【新增】库存列：显示当前库存数量 -->
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column prop="categoryId" label="分类">
        <template #default="scope">
          {{ scope.row.categoryId === 1 ? '男装' : '女装' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editProduct(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteProduct(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑商品弹窗 -->
    <el-dialog title="商品管理" v-model="addDialogVisible" width="500px">
      <!-- 【修改】给表单加ref，用于校验 -->
      <el-form :model="productForm" :rules="rules" ref="productFormRef" label-width="80px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="productForm.name" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input v-model="productForm.price" type="number" step="0.01" />
        </el-form-item>
        <!-- 【新增】库存表单字段：只能输入≥0的整数 -->
        <el-form-item label="库存" prop="stock">
          <el-input-number 
            v-model="productForm.stock" 
            :min="0" 
            :step="1" 
            controls-position="right" 
            style="width: 100%" 
            placeholder="请输入库存数量"
          />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="productForm.categoryId">
            <el-option label="男装" value="1" />
            <el-option label="女装" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="颜色" prop="color">
          <el-input v-model="productForm.color" placeholder="多个颜色用逗号分隔" />
        </el-form-item>
        <el-form-item label="尺码" prop="size">
          <el-input v-model="productForm.size" placeholder="多个尺码用逗号分隔" />
        </el-form-item>
        <el-form-item label="图片地址" prop="imageUrl" placeholder="格式为/imgs/文件名 或网络地址">
          <el-input v-model="productForm.imageUrl" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="productForm.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template v-slot:footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

// 商品列表
const productList = ref([])
// 添加/编辑弹窗显隐
const addDialogVisible = ref(false)
// 【新增】表单ref，用于触发校验
const productFormRef = ref(null)
// 【修改】商品表单：新增stock字段，默认值为0
const productForm = ref({
  id: null,
  name: '',
  price: '',
  stock: 0, // 库存字段，默认0，避免空值
  categoryId: '1',
  color: '',
  size: '',
  imageUrl: '',
  description: ''
})



// 获取商品列表（你原有的方法，不动）
const getProductList = async () => {
  try {
    const res = await request.get('/product/page', { params: { pageNum: 1, pageSize: 100, categoryId: 0 } })
    productList.value = res.data.content
  } catch (error) {
    ElMessage.error('获取商品列表失败')
  }
}

// 编辑商品（你原有的方法，不动）
const editProduct = (row) => {
  productForm.value = { ...row }
  addDialogVisible.value = true
}

// 【修改】保存商品：新增表单校验，防止非法库存
const saveProduct = async () => {
  try {
    // 先触发表单校验，库存不合法会直接拦截
    await productFormRef.value.validate()

    if (productForm.value.id) {
      // 编辑
      await request.put('/product', productForm.value)
      ElMessage.success('修改成功')
    } else {
      // 添加
      await request.post('/product', productForm.value)
      ElMessage.success('添加成功')
    }
    addDialogVisible.value = false
    // 【修改】重置表单：把stock也重置为0
    productForm.value = { id: null, name: '', price: '', stock: 0, categoryId: '1', color: '', size: '', imageUrl: '', description: '' }
    getProductList()
  } catch (error) {
    ElMessage.error('操作失败：' + (error.response?.data || '请检查表单'))
  }
}

// 删除商品（你原有的方法，不动）
const deleteProduct = async (id) => {
  try {
    await request.delete(`/product/${id}`)
    ElMessage.success('删除成功')
    getProductList()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  getProductList()
})
</script>

<style scoped>
.product-manage {
  background: #fff;
  min-height: 80vh;
}
</style>