<template>
  <div class="inventory-container">
    <div class="header-section">
      <h1>库存管理</h1>
      <div class="header-actions">
        <el-input v-model="searchKeyword" placeholder="搜索商品名称、条码或RFID" prefix-icon="el-icon-search" style="width: 300px; margin-right: 10px;">
        </el-input>
        <el-button type="primary" @click="handleAddProduct">
          <el-icon><Plus /></el-icon>
          添加商品
        </el-button>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="inventory-tabs">
      <el-tab-pane label="商品列表" name="product-list">
        <div class="list-section">
          <div class="list-filters">
            <el-select v-model="categoryFilter" placeholder="选择分类" clearable style="width: 150px; margin-right: 10px;">
              <el-option label="全部" value=""></el-option>
              <el-option label="电子产品" value="electronics"></el-option>
              <el-option label="食品饮料" value="food"></el-option>
              <el-option label="日用百货" value="daily"></el-option>
              <el-option label="服装配饰" value="clothing"></el-option>
            </el-select>
            <el-select v-model="stockFilter" placeholder="库存状态" clearable style="width: 150px;">
              <el-option label="全部" value=""></el-option>
              <el-option label="库存充足" value="sufficient"></el-option>
              <el-option label="库存预警" value="warning"></el-option>
              <el-option label="库存不足" value="insufficient"></el-option>
            </el-select>
          </div>
          
          <el-table :data="filteredProducts" style="width: 100%" border>
            <el-table-column prop="productId" label="商品ID" width="120"></el-table-column>
            <el-table-column prop="productName" label="商品名称" min-width="180">
              <template #default="scope">
                <div class="product-info">
                  <div>{{ scope.row.productName }}</div>
                  <div class="product-code">条码: {{ scope.row.barcode }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="category" label="分类" width="100"></el-table-column>
            <el-table-column prop="price" label="单价" width="100">
              <template #default="scope">
                ¥{{ scope.row.price.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="100">
              <template #default="scope">
                <div :class="getStockClass(scope.row)">
                  {{ scope.row.stock }}
                  <span v-if="scope.row.minStock > 0 && scope.row.stock <= scope.row.minStock" class="low-stock-warning">
                    (低库存)
                  </span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="minStock" label="最低库存" width="100"></el-table-column>
            <el-table-column prop="rfidTag" label="RFID标签" width="150"></el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="scope">
                <el-button type="primary" size="small" @click="handleEditProduct(scope.row)">
                  编辑
                </el-button>
                <el-button type="danger" size="small" @click="handleDeleteProduct(scope.row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="filteredProducts.length"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="库存预警" name="stock-warning">
        <div class="warning-section">
          <div class="warning-stats">
            <el-card shadow="hover" class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ warningProducts.length }}</div>
                <div class="stat-label">预警商品</div>
              </div>
            </el-card>
            <el-card shadow="hover" class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ outOfStockProducts.length }}</div>
                <div class="stat-label">缺货商品</div>
              </div>
            </el-card>
          </div>
          
          <el-table :data="warningProducts" style="width: 100%" border>
            <el-table-column prop="productId" label="商品ID" width="120"></el-table-column>
            <el-table-column prop="productName" label="商品名称" min-width="180"></el-table-column>
            <el-table-column prop="stock" label="当前库存" width="100"></el-table-column>
            <el-table-column prop="minStock" label="最低库存" width="100"></el-table-column>
            <el-table-column prop="difference" label="差额" width="100">
              <template #default="scope">
                {{ scope.row.minStock - scope.row.stock }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="scope">
                <el-button type="primary" size="small" @click="handleRestock(scope.row)">
                  补货提醒
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="库存变动" name="stock-history">
        <div class="history-section">
          <div class="history-filters">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 300px; margin-right: 10px;"
            />
            <el-select v-model="changeTypeFilter" placeholder="变动类型" clearable style="width: 150px; margin-right: 10px;">
              <el-option label="全部" value=""></el-option>
              <el-option label="入库" value="in"></el-option>
              <el-option label="出库" value="out"></el-option>
              <el-option label="调整" value="adjust"></el-option>
            </el-select>
            <el-button type="primary" @click="loadHistoryData">搜索</el-button>
          </div>
          
          <el-table :data="stockHistory" style="width: 100%" border>
            <el-table-column prop="recordId" label="记录ID" width="150"></el-table-column>
            <el-table-column prop="productName" label="商品名称" min-width="180"></el-table-column>
            <el-table-column prop="changeType" label="变动类型" width="100">
              <template #default="scope">
                <el-tag :type="getChangeTypeTag(scope.row.changeType)">
                  {{ getChangeTypeName(scope.row.changeType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="changeAmount" label="变动数量" width="120">
              <template #default="scope">
                <span :class="getAmountClass(scope.row)">
                  {{ scope.row.changeAmount > 0 ? '+' : '' }}{{ scope.row.changeAmount }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="currentStock" label="变动后库存" width="120"></el-table-column>
            <el-table-column prop="operator" label="操作人" width="120"></el-table-column>
            <el-table-column prop="changeTime" label="变动时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.changeTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="150"></el-table-column>
          </el-table>
          
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="historyCurrentPage"
              v-model:page-size="historyPageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="stockHistory.length"
              @size-change="handleHistorySizeChange"
              @current-change="handleHistoryCurrentChange"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加/编辑商品对话框 -->
    <el-dialog v-model="showProductDialog" :title="isEditMode ? '编辑商品' : '添加商品'" width="600px">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="formData.productName" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item label="商品条码" prop="barcode">
          <el-input v-model="formData.barcode" placeholder="请输入商品条码"></el-input>
        </el-form-item>
        <el-form-item label="RFID标签" prop="rfidTag">
          <el-input v-model="formData.rfidTag" placeholder="请输入RFID标签"></el-input>
        </el-form-item>
        <el-form-item label="商品分类" prop="category">
          <el-select v-model="formData.category" placeholder="请选择商品分类">
            <el-option label="电子产品" value="electronics"></el-option>
            <el-option label="食品饮料" value="food"></el-option>
            <el-option label="日用百货" value="daily"></el-option>
            <el-option label="服装配饰" value="clothing"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品单价" prop="price">
          <el-input-number v-model="formData.price" :min="0.01" :step="0.01" :precision="2" placeholder="请输入商品单价"></el-input-number>
        </el-form-item>
        <el-form-item label="当前库存" prop="stock">
          <el-input-number v-model="formData.stock" :min="0" placeholder="请输入当前库存"></el-input-number>
        </el-form-item>
        <el-form-item label="最低库存" prop="minStock">
          <el-input-number v-model="formData.minStock" :min="0" placeholder="请输入最低库存"></el-input-number>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注信息"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showProductDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 补货提醒对话框 -->
    <el-dialog v-model="showRestockDialog" title="补货提醒" width="500px">
      <div v-if="selectedProductForRestock">
        <p>商品: {{ selectedProductForRestock.productName }}</p>
        <p>当前库存: {{ selectedProductForRestock.stock }}</p>
        <p>最低库存: {{ selectedProductForRestock.minStock }}</p>
        <p>建议补货: {{ selectedProductForRestock.minStock - selectedProductForRestock.stock }}</p>
        <el-form-item label="补货数量" style="margin-top: 20px;">
          <el-input-number v-model="restockAmount" :min="1" placeholder="请输入补货数量"></el-input-number>
        </el-form-item>
      </div>
      <template #footer>
        <el-button @click="showRestockDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmRestock">确认补货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

// 响应式数据
const activeTab = ref('product-list')
const searchKeyword = ref('')
const categoryFilter = ref('')
const stockFilter = ref('')
const dateRange = ref([])
const changeTypeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const historyCurrentPage = ref(1)
const historyPageSize = ref(20)

// 表单相关
const showProductDialog = ref(false)
const isEditMode = ref(false)
const formRef = ref(null)
const formData = ref({
  productId: '',
  productName: '',
  barcode: '',
  rfidTag: '',
  category: '',
  price: 0,
  stock: 0,
  minStock: 10,
  remark: ''
})

const formRules = {
  productName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  barcode: [
    { required: true, message: '请输入商品条码', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入商品单价', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '单价必须大于0', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入当前库存', trigger: 'blur' },
    { type: 'number', min: 0, message: '库存不能小于0', trigger: 'blur' }
  ]
}

// 补货相关
const showRestockDialog = ref(false)
const selectedProductForRestock = ref(null)
const restockAmount = ref(0)

// 模拟商品数据
const products = ref([
  {
    productId: 'PROD001',
    productName: '智能手机A',
    barcode: '1234567890123',
    rfidTag: 'RFID001001',
    category: 'electronics',
    price: 2999.99,
    stock: 15,
    minStock: 10,
    remark: '热销产品'
  },
  {
    productId: 'PROD002',
    productName: '笔记本电脑B',
    barcode: '1234567890456',
    rfidTag: 'RFID001002',
    category: 'electronics',
    price: 5999.99,
    stock: 8,
    minStock: 5,
    remark: '高端机型'
  },
  {
    productId: 'PROD003',
    productName: '矿泉水C',
    barcode: '1234567890789',
    rfidTag: 'RFID001003',
    category: 'food',
    price: 2.50,
    stock: 200,
    minStock: 50,
    remark: '500ml瓶装'
  },
  {
    productId: 'PROD004',
    productName: '巧克力D',
    barcode: '1234567891012',
    rfidTag: 'RFID001004',
    category: 'food',
    price: 15.80,
    stock: 3,
    minStock: 20,
    remark: '进口巧克力'
  },
  {
    productId: 'PROD005',
    productName: '毛巾E',
    barcode: '1234567891345',
    rfidTag: 'RFID001005',
    category: 'daily',
    price: 19.90,
    stock: 45,
    minStock: 30,
    remark: '纯棉毛巾'
  },
  {
    productId: 'PROD006',
    productName: 'T恤F',
    barcode: '1234567891678',
    rfidTag: 'RFID001006',
    category: 'clothing',
    price: 99.00,
    stock: 0,
    minStock: 15,
    remark: '夏季新款'
  },
  {
    productId: 'PROD007',
    productName: '耳机G',
    barcode: '1234567892012',
    rfidTag: 'RFID001007',
    category: 'electronics',
    price: 199.00,
    stock: 7,
    minStock: 10,
    remark: '无线蓝牙耳机'
  }
])

// 模拟库存变动历史数据
const stockHistory = ref([
  {
    recordId: 'HIST001',
    productId: 'PROD001',
    productName: '智能手机A',
    changeType: 'in',
    changeAmount: 20,
    currentStock: 35,
    operator: '管理员',
    changeTime: new Date('2024-01-20 10:30:00'),
    remark: '新品入库'
  },
  {
    recordId: 'HIST002',
    productId: 'PROD001',
    productName: '智能手机A',
    changeType: 'out',
    changeAmount: -5,
    currentStock: 30,
    operator: '收银员',
    changeTime: new Date('2024-01-20 14:20:00'),
    remark: '销售出库'
  },
  {
    recordId: 'HIST003',
    productId: 'PROD002',
    productName: '笔记本电脑B',
    changeType: 'in',
    changeAmount: 10,
    currentStock: 18,
    operator: '管理员',
    changeTime: new Date('2024-01-19 16:45:00'),
    remark: '补货入库'
  },
  {
    recordId: 'HIST004',
    productId: 'PROD004',
    productName: '巧克力D',
    changeType: 'adjust',
    changeAmount: -2,
    currentStock: 3,
    operator: '管理员',
    changeTime: new Date('2024-01-19 09:15:00'),
    remark: '过期商品报损'
  },
  {
    recordId: 'HIST005',
    productId: 'PROD006',
    productName: 'T恤F',
    changeType: 'out',
    changeAmount: -5,
    currentStock: 0,
    operator: '收银员',
    changeTime: new Date('2024-01-18 20:10:00'),
    remark: '促销活动销售'
  }
])

// 计算属性
const filteredProducts = computed(() => {
  let filtered = [...products.value]
  
  // 搜索过滤
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(item => 
      item.productName.toLowerCase().includes(keyword) ||
      item.barcode.includes(keyword) ||
      item.rfidTag?.includes(keyword)
    )
  }
  
  // 分类过滤
  if (categoryFilter.value) {
    filtered = filtered.filter(item => item.category === categoryFilter.value)
  }
  
  // 库存状态过滤
  if (stockFilter.value) {
    switch (stockFilter.value) {
      case 'warning':
        filtered = filtered.filter(item => item.stock <= item.minStock && item.stock > 0)
        break
      case 'insufficient':
        filtered = filtered.filter(item => item.stock === 0)
        break
      case 'sufficient':
        filtered = filtered.filter(item => item.stock > item.minStock)
        break
    }
  }
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filtered.slice(start, end)
})

const warningProducts = computed(() => {
  return products.value
    .filter(item => item.stock <= item.minStock && item.stock > 0)
    .map(item => ({ ...item, difference: item.minStock - item.stock }))
})

const outOfStockProducts = computed(() => {
  return products.value.filter(item => item.stock === 0)
})

// 方法
const getStockClass = (product) => {
  if (product.stock === 0) return 'stock-out'
  if (product.stock <= product.minStock) return 'stock-warning'
  return 'stock-normal'
}

const getChangeTypeTag = (type) => {
  switch (type) {
    case 'in': return 'success'
    case 'out': return 'danger'
    case 'adjust': return 'warning'
    default: return 'info'
  }
}

const getChangeTypeName = (type) => {
  switch (type) {
    case 'in': return '入库'
    case 'out': return '出库'
    case 'adjust': return '调整'
    default: return '未知'
  }
}

const getAmountClass = (record) => {
  return record.changeAmount > 0 ? 'amount-in' : 'amount-out'
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const handleAddProduct = () => {
  isEditMode.value = false
  formData.value = {
    productId: '',
    productName: '',
    barcode: '',
    rfidTag: '',
    category: '',
    price: 0,
    stock: 0,
    minStock: 10,
    remark: ''
  }
  showProductDialog.value = true
}

const handleEditProduct = (product) => {
  isEditMode.value = true
  formData.value = { ...product }
  showProductDialog.value = true
}

const handleDeleteProduct = async (product) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除商品「${product.productName}」吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const index = products.value.findIndex(item => item.productId === product.productId)
    if (index > -1) {
      products.value.splice(index, 1)
      ElMessage.success('商品删除成功')
    }
  } catch (error) {
    // 用户取消删除
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    if (isEditMode.value) {
      // 编辑现有商品
      const index = products.value.findIndex(item => item.productId === formData.value.productId)
      if (index > -1) {
        const oldStock = products.value[index].stock
        const newStock = formData.value.stock
        
        products.value[index] = { ...formData.value }
        
        // 添加库存变动记录
        if (oldStock !== newStock) {
          const changeAmount = newStock - oldStock
          stockHistory.value.unshift({
            recordId: `HIST${Date.now()}`,
            productId: formData.value.productId,
            productName: formData.value.productName,
            changeType: 'adjust',
            changeAmount,
            currentStock: newStock,
            operator: '管理员',
            changeTime: new Date(),
            remark: '手动调整库存'
          })
        }
        
        ElMessage.success('商品编辑成功')
      }
    } else {
      // 添加新商品
      const newProduct = {
        ...formData.value,
        productId: `PROD${Date.now().toString().slice(-6)}`
      }
      products.value.unshift(newProduct)
      
      // 添加库存变动记录
      if (newProduct.stock > 0) {
        stockHistory.value.unshift({
          recordId: `HIST${Date.now()}`,
          productId: newProduct.productId,
          productName: newProduct.productName,
          changeType: 'in',
          changeAmount: newProduct.stock,
          currentStock: newProduct.stock,
          operator: '管理员',
          changeTime: new Date(),
          remark: '新品入库'
        })
      }
      
      ElMessage.success('商品添加成功')
    }
    
    showProductDialog.value = false
  } catch (error) {
    // 表单验证失败
  }
}

const handleRestock = (product) => {
  selectedProductForRestock.value = product
  restockAmount.value = product.minStock - product.stock
  showRestockDialog.value = true
}

const confirmRestock = () => {
  if (!restockAmount.value || restockAmount.value <= 0) {
    ElMessage.warning('请输入有效的补货数量')
    return
  }
  
  const product = selectedProductForRestock.value
  const index = products.value.findIndex(item => item.productId === product.productId)
  if (index > -1) {
    const oldStock = products.value[index].stock
    const newStock = oldStock + restockAmount.value
    
    products.value[index].stock = newStock
    
    // 添加库存变动记录
    stockHistory.value.unshift({
      recordId: `HIST${Date.now()}`,
      productId: product.productId,
      productName: product.productName,
      changeType: 'in',
      changeAmount: restockAmount.value,
      currentStock: newStock,
      operator: '管理员',
      changeTime: new Date(),
      remark: '库存预警补货'
    })
    
    ElMessage.success(`已为「${product.productName}」添加补货记录，建议补货 ${restockAmount.value} 件`)
  }
  
  showRestockDialog.value = false
  selectedProductForRestock.value = null
  restockAmount.value = 0
}

const loadHistoryData = () => {
  // 在实际应用中，这里应该发送API请求获取数据
  ElMessage.info('已加载库存变动历史数据')
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

const handleHistorySizeChange = (size) => {
  historyPageSize.value = size
  historyCurrentPage.value = 1
}

const handleHistoryCurrentChange = (current) => {
  historyCurrentPage.value = current
}

// 组件挂载时初始化
onMounted(() => {
  // 在实际应用中，这里应该加载商品数据和库存历史数据
})
</script>

<style scoped>
.inventory-container {
  padding: 20px;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-section h1 {
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  align-items: center;
}

.inventory-tabs {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.list-section,
.warning-section,
.history-section {
  padding: 20px 0;
}

.list-filters,
.history-filters {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.product-info .product-code {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.stock-normal {
  color: #67c23a;
}

.stock-warning {
  color: #e6a23c;
  font-weight: bold;
}

.stock-out {
  color: #f56c6c;
  font-weight: bold;
}

.low-stock-warning {
  font-size: 12px;
  margin-left: 4px;
}

.warning-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  width: 200px;
}

.stat-content {
  text-align: center;
}

.stat-number {
  font-size: 36px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 16px;
  color: #606266;
}

.amount-in {
  color: #67c23a;
  font-weight: bold;
}

.amount-out {
  color: #f56c6c;
  font-weight: bold;
}

@media (max-width: 768px) {
  .header-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .header-actions {
    width: 100%;
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .header-actions .el-input {
    width: 100% !important;
    margin-right: 0 !important;
  }
  
  .list-filters,
  .history-filters {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .warning-stats {
    flex-direction: column;
  }
  
  .stat-card {
    width: 100%;
  }
}
</style>