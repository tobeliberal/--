<template>
  <div class="inventory-management-container">
    <h1 class="page-title">库存管理</h1>
    
    <div class="card">
      <h3>库存查询与筛选</h3>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入商品名称或RFID标签"
            clearable
            style="margin-bottom: 10px"
          >
            <template #append>
              <el-button icon="el-icon-search" @click="searchInventory" />
            </template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-select
            v-model="searchForm.category"
            placeholder="选择商品类别"
            clearable
            style="width: 100%; margin-bottom: 10px"
          >
            <el-option label="全部类别" value="" />
            <el-option v-for="cat in categories" :key="cat.value" :label="cat.label" :value="cat.value" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select
            v-model="searchForm.status"
            placeholder="库存状态"
            clearable
            style="width: 100%; margin-bottom: 10px"
          >
            <el-option label="全部" value="" />
            <el-option label="正常" value="normal" />
            <el-option label="低库存" value="low" />
            <el-option label="无库存" value="out" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-input-number
            v-model="searchForm.minQuantity"
            :min="0"
            placeholder="最小数量"
            style="width: 100%; margin-bottom: 10px"
          />
        </el-col>
        <el-col :span="4">
          <el-input-number
            v-model="searchForm.maxQuantity"
            :min="0"
            placeholder="最大数量"
            style="width: 100%; margin-bottom: 10px"
          />
        </el-col>
        <el-col :span="2">
          <el-button 
            type="primary" 
            @click="searchInventory"
            icon="el-icon-search"
            style="margin-bottom: 10px"
          >
            查询
          </el-button>
        </el-col>
        <el-col :span="2">
          <el-button 
            @click="resetFilter"
            icon="el-icon-refresh"
            style="margin-bottom: 10px"
          >
            重置
          </el-button>
        </el-col>
      </el-row>
      
      <div class="filter-stats">
        <el-tag type="info">
          商品总数：{{ filteredInventory.length }}
        </el-tag>
        <el-tag type="warning" style="margin-left: 10px">
          低库存商品：{{ lowStockItems }}
        </el-tag>
        <el-tag type="danger" style="margin-left: 10px">
          无库存商品：{{ outOfStockItems }}
        </el-tag>
      </div>
    </div>
    
    <div class="card">
      <div class="card-header">
        <h3>库存列表</h3>
        <div>
          <el-button 
            type="primary" 
            @click="addProduct"
            icon="el-icon-plus"
          >
            添加商品
          </el-button>
          <el-button 
            type="success" 
            @click="exportInventory"
            icon="el-icon-download"
            style="margin-left: 10px"
          >
            导出数据
          </el-button>
        </div>
      </div>
      
      <el-table 
        :data="paginatedInventory" 
        style="width: 100%"
        border
        stripe
      >
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="productName" label="商品名称" width="180">
          <template #default="scope">
            <div class="product-name-cell">
              <div class="name">{{ scope.row.productName }}</div>
              <div class="spec">{{ scope.row.specification }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="rfidTag" label="RFID标签" width="150" />
        <el-table-column prop="categoryName" label="商品类别" width="120" />
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="price" label="售价" width="100">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="costPrice" label="成本价" width="100">
          <template #default="scope">
            ¥{{ scope.row.costPrice.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="stockQuantity" label="库存数量" width="120">
          <template #default="scope">
            <el-tag 
              :type="getStockStatusType(scope.row.stockQuantity, scope.row.alertThreshold)"
            >
              {{ scope.row.stockQuantity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="alertThreshold" label="预警阈值" width="100" />
        <el-table-column prop="lastInboundDate" label="最近入库日期" width="150" />
        <el-table-column prop="supplierName" label="供应商" width="120" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="editInventory(scope.row)"
              icon="el-icon-edit"
            >
              编辑
            </el-button>
            <el-button 
              type="warning" 
              size="small" 
              @click="adjustInventory(scope.row)"
              icon="el-icon-s-operation"
              style="margin-left: 5px"
            >
              调整
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="deleteProduct(scope.row.productId)"
              icon="el-icon-delete"
              style="margin-left: 5px"
            >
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
          :total="filteredInventory.length"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <!-- 编辑库存对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑商品信息"
      width="50%"
    >
      <el-form :model="editForm" label-width="120px">
        <el-form-item label="商品名称">
          <el-input v-model="editForm.productName" />
        </el-form-item>
        <el-form-item label="RFID标签">
          <el-input v-model="editForm.rfidTag" />
        </el-form-item>
        <el-form-item label="商品类别">
          <el-select v-model="editForm.categoryId">
            <el-option v-for="cat in categories" :key="cat.value" :label="cat.label" :value="cat.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="editForm.brand" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="editForm.specification" />
        </el-form-item>
        <el-form-item label="售价">
          <el-input-number v-model="editForm.price" :min="0" :step="0.01" />
        </el-form-item>
        <el-form-item label="成本价">
          <el-input-number v-model="editForm.costPrice" :min="0" :step="0.01" />
        </el-form-item>
        <el-form-item label="预警阈值">
          <el-input-number v-model="editForm.alertThreshold" :min="0" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="editForm.supplierName" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEdit">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 调整库存对话框 -->
    <el-dialog
      v-model="adjustDialogVisible"
      title="调整库存"
      width="40%"
    >
      <el-form :model="adjustForm" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="adjustForm.productName" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input v-model="adjustForm.currentQuantity" disabled />
        </el-form-item>
        <el-form-item label="调整数量">
          <el-input-number 
            v-model="adjustForm.adjustQuantity" 
            :min="-adjustForm.currentQuantity" 
            :step="1"
            placeholder="正增加负减少"
          />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-select v-model="adjustForm.reason">
            <el-option label="采购入库" value="purchase" />
            <el-option label="退货入库" value="return" />
            <el-option label="损坏出库" value="damage" />
            <el-option label="报损出库" value="loss" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="adjustForm.remark" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="adjustDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmAdjust">确认调整</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 添加商品对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加新商品"
      width="50%"
    >
      <el-form :model="addForm" label-width="120px">
        <el-form-item label="商品名称">
          <el-input v-model="addForm.productName" required />
        </el-form-item>
        <el-form-item label="RFID标签">
          <el-input v-model="addForm.rfidTag" required />
        </el-form-item>
        <el-form-item label="商品类别">
          <el-select v-model="addForm.categoryId" required>
            <el-option v-for="cat in categories" :key="cat.value" :label="cat.label" :value="cat.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="addForm.brand" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="addForm.specification" />
        </el-form-item>
        <el-form-item label="售价">
          <el-input-number v-model="addForm.price" :min="0" :step="0.01" required />
        </el-form-item>
        <el-form-item label="成本价">
          <el-input-number v-model="addForm.costPrice" :min="0" :step="0.01" required />
        </el-form-item>
        <el-form-item label="初始库存">
          <el-input-number v-model="addForm.stockQuantity" :min="0" :step="1" required />
        </el-form-item>
        <el-form-item label="预警阈值">
          <el-input-number v-model="addForm.alertThreshold" :min="0" required />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="addForm.supplierName" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmAdd">确认添加</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 模拟库存数据
const inventoryData = ref([])

// 查询条件
const searchForm = reactive({
  keyword: '',
  category: '',
  status: '',
  minQuantity: null,
  maxQuantity: null
})

// 分页数据
const currentPage = ref(1)
const pageSize = ref(20)

// 对话框状态
const editDialogVisible = ref(false)
const adjustDialogVisible = ref(false)
const addDialogVisible = ref(false)

// 编辑表单
const editForm = reactive({})

// 调整库存表单
const adjustForm = reactive({
  productId: '',
  productName: '',
  currentQuantity: 0,
  adjustQuantity: 0,
  reason: '',
  remark: ''
})

// 添加商品表单
const addForm = reactive({
  productName: '',
  rfidTag: '',
  categoryId: '',
  brand: '',
  specification: '',
  price: 0,
  costPrice: 0,
  stockQuantity: 0,
  alertThreshold: 0,
  supplierName: ''
})

// 商品类别选项
const categories = ref([
  { label: '饮料', value: '1' },
  { label: '零食', value: '2' },
  { label: '方便食品', value: '3' },
  { label: '日用品', value: '4' },
  { label: '清洁用品', value: '5' },
  { label: '生鲜水果', value: '6' },
  { label: '蔬菜', value: '7' },
  { label: '酒水', value: '8' },
  { label: '其他', value: '9' }
])

// 初始化模拟数据
const initMockData = () => {
  const mockProducts = [
    { productId: '1', productName: '可口可乐', rfidTag: 'RFID001', categoryId: '1', categoryName: '饮料', brand: '可口可乐', specification: '330ml/罐', price: 3.5, costPrice: 2.5, stockQuantity: 150, alertThreshold: 50, lastInboundDate: '2023-05-10', supplierName: '可口可乐供应商' },
    { productId: '2', productName: '康师傅红烧牛肉面', rfidTag: 'RFID002', categoryId: '3', categoryName: '方便食品', brand: '康师傅', specification: '120g/桶', price: 4.5, costPrice: 3.2, stockQuantity: 80, alertThreshold: 30, lastInboundDate: '2023-05-12', supplierName: '康师傅供应商' },
    { productId: '3', productName: '农夫山泉矿泉水', rfidTag: 'RFID003', categoryId: '1', categoryName: '饮料', brand: '农夫山泉', specification: '550ml/瓶', price: 2.0, costPrice: 1.2, stockQuantity: 200, alertThreshold: 100, lastInboundDate: '2023-05-08', supplierName: '农夫山泉供应商' },
    { productId: '4', productName: '奥妙洗衣粉', rfidTag: 'RFID004', categoryId: '4', categoryName: '日用品', brand: '奥妙', specification: '1.5kg/袋', price: 19.9, costPrice: 14.5, stockQuantity: 40, alertThreshold: 20, lastInboundDate: '2023-05-05', supplierName: '联合利华供应商' },
    { productId: '5', productName: '好丽友派', rfidTag: 'RFID005', categoryId: '2', categoryName: '零食', brand: '好丽友', specification: '30g*12枚/盒', price: 12.5, costPrice: 8.8, stockQuantity: 60, alertThreshold: 30, lastInboundDate: '2023-05-15', supplierName: '好丽友供应商' },
    { productId: '6', productName: '士力架巧克力', rfidTag: 'RFID006', categoryId: '2', categoryName: '零食', brand: '士力架', specification: '51g/条', price: 4.0, costPrice: 2.8, stockQuantity: 120, alertThreshold: 50, lastInboundDate: '2023-05-14', supplierName: '玛氏供应商' },
    { productId: '7', productName: '威猛先生厨房清洁剂', rfidTag: 'RFID007', categoryId: '5', categoryName: '清洁用品', brand: '威猛先生', specification: '500ml/瓶', price: 15.8, costPrice: 11.2, stockQuantity: 30, alertThreshold: 20, lastInboundDate: '2023-05-01', supplierName: '庄臣供应商' },
    { productId: '8', productName: '新鲜苹果', rfidTag: 'RFID008', categoryId: '6', categoryName: '生鲜水果', brand: '国产', specification: '约500g/份', price: 8.8, costPrice: 6.5, stockQuantity: 15, alertThreshold: 20, lastInboundDate: '2023-05-16', supplierName: '水果供应商' },
    { productId: '9', productName: '大白菜', rfidTag: 'RFID009', categoryId: '7', categoryName: '蔬菜', brand: '本地', specification: '约1kg/颗', price: 3.5, costPrice: 2.2, stockQuantity: 25, alertThreshold: 15, lastInboundDate: '2023-05-16', supplierName: '蔬菜供应商' },
    { productId: '10', productName: '青岛啤酒', rfidTag: 'RFID010', categoryId: '8', categoryName: '酒水', brand: '青岛', specification: '500ml/瓶', price: 6.5, costPrice: 4.8, stockQuantity: 0, alertThreshold: 30, lastInboundDate: '2023-05-03', supplierName: '青岛啤酒供应商' }
  ]
  
  // 随机生成更多数据
  for (let i = 11; i <= 50; i++) {
    const randomCat = categories.value[Math.floor(Math.random() * categories.value.length)]
    const randomStock = Math.floor(Math.random() * 200)
    const randomAlert = Math.floor(Math.random() * 50)
    
    mockProducts.push({
      productId: i.toString(),
      productName: `商品${i}`,
      rfidTag: `RFID${String(i).padStart(3, '0')}`,
      categoryId: randomCat.value,
      categoryName: randomCat.label,
      brand: `品牌${i}`,
      specification: `规格${i}`,
      price: (Math.random() * 50 + 1).toFixed(2),
      costPrice: (Math.random() * 30 + 1).toFixed(2),
      stockQuantity: randomStock,
      alertThreshold: randomAlert,
      lastInboundDate: `2023-05-${String(Math.floor(Math.random() * 16) + 1).padStart(2, '0')}`,
      supplierName: `供应商${i}`
    })
  }
  
  inventoryData.value = mockProducts
}

// 获取过滤后的库存数据
const filteredInventory = computed(() => {
  return inventoryData.value.filter(item => {
    // 关键词搜索
    if (searchForm.keyword) {
      const keyword = searchForm.keyword.toLowerCase()
      if (!item.productName.toLowerCase().includes(keyword) && !item.rfidTag.toLowerCase().includes(keyword)) {
        return false
      }
    }
    
    // 类别筛选
    if (searchForm.category && item.categoryId !== searchForm.category) {
      return false
    }
    
    // 库存状态筛选
    if (searchForm.status) {
      if (searchForm.status === 'normal' && (item.stockQuantity <= item.alertThreshold || item.stockQuantity === 0)) {
        return false
      }
      if (searchForm.status === 'low' && !(item.stockQuantity > 0 && item.stockQuantity <= item.alertThreshold)) {
        return false
      }
      if (searchForm.status === 'out' && item.stockQuantity !== 0) {
        return false
      }
    }
    
    // 最小数量筛选
    if (searchForm.minQuantity !== null && item.stockQuantity < searchForm.minQuantity) {
      return false
    }
    
    // 最大数量筛选
    if (searchForm.maxQuantity !== null && item.stockQuantity > searchForm.maxQuantity) {
      return false
    }
    
    return true
  })
})

// 获取分页后的数据
const paginatedInventory = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredInventory.value.slice(start, end)
})

// 获取库存状态类型
const getStockStatusType = (quantity, threshold) => {
  if (quantity === 0) return 'danger'
  if (quantity <= threshold) return 'warning'
  return 'success'
}

// 低库存商品数量
const lowStockItems = computed(() => {
  return inventoryData.value.filter(item => item.stockQuantity > 0 && item.stockQuantity <= item.alertThreshold).length
})

// 无库存商品数量
const outOfStockItems = computed(() => {
  return inventoryData.value.filter(item => item.stockQuantity === 0).length
})

// 搜索库存
const searchInventory = () => {
  currentPage.value = 1 // 重置到第一页
  ElMessage.success(`已筛选出 ${filteredInventory.value.length} 条记录`)
}

// 重置筛选条件
const resetFilter = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  searchForm.minQuantity = null
  searchForm.maxQuantity = null
  currentPage.value = 1
}

// 编辑库存
const editInventory = (row) => {
  Object.assign(editForm, row)
  editDialogVisible.value = true
}

// 保存编辑
const saveEdit = () => {
  const index = inventoryData.value.findIndex(item => item.productId === editForm.productId)
  if (index !== -1) {
    inventoryData.value[index] = { ...editForm }
    editDialogVisible.value = false
    ElMessage.success('商品信息已更新')
  }
}

// 调整库存
const adjustInventory = (row) => {
  adjustForm.productId = row.productId
  adjustForm.productName = row.productName
  adjustForm.currentQuantity = row.stockQuantity
  adjustForm.adjustQuantity = 0
  adjustForm.reason = ''
  adjustForm.remark = ''
  adjustDialogVisible.value = true
}

// 确认调整
const confirmAdjust = () => {
  const index = inventoryData.value.findIndex(item => item.productId === adjustForm.productId)
  if (index !== -1) {
    inventoryData.value[index].stockQuantity += adjustForm.adjustQuantity
    inventoryData.value[index].lastInboundDate = new Date().toISOString().split('T')[0]
    adjustDialogVisible.value = false
    ElMessage.success(`库存已调整，变化量: ${adjustForm.adjustQuantity > 0 ? '+' : ''}${adjustForm.adjustQuantity}`)
  }
}

// 删除商品
const deleteProduct = (productId) => {
  ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = inventoryData.value.findIndex(item => item.productId === productId)
    if (index !== -1) {
      inventoryData.value.splice(index, 1)
      ElMessage.success('商品已删除')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 添加商品
const addProduct = () => {
  Object.keys(addForm).forEach(key => {
    addForm[key] = ''
  })
  addForm.price = 0
  addForm.costPrice = 0
  addForm.stockQuantity = 0
  addForm.alertThreshold = 0
  addDialogVisible.value = true
}

// 确认添加
const confirmAdd = () => {
  const newProduct = {
    ...addForm,
    productId: (inventoryData.value.length + 1).toString(),
    categoryName: categories.value.find(c => c.value === addForm.categoryId)?.label || '',
    lastInboundDate: new Date().toISOString().split('T')[0]
  }
  
  inventoryData.value.unshift(newProduct)
  addDialogVisible.value = false
  ElMessage.success('商品已成功添加')
}

// 导出库存数据
const exportInventory = () => {
  ElMessage.info('导出功能将在实际项目中实现')
  // 实际项目中可以导出为Excel或CSV文件
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

// 组件挂载时初始化数据
onMounted(() => {
  initMockData()
})
</script>

<style scoped>
.inventory-management-container {
  width: 100%;
}

.filter-stats {
  margin-top: 15px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.product-name-cell {
  display: flex;
  flex-direction: column;
}

.product-name-cell .name {
  font-weight: bold;
}

.product-name-cell .spec {
  color: #909399;
  font-size: 12px;
  margin-top: 2px;
}
</style>