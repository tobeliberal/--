<template>
  <div class="rfid-inbound-container">
    <h1 class="page-title">RFID入库管理</h1>
    
    <!-- 操作区域 -->
    <div class="operation-area">
      <div class="reader-controls">
        <el-input v-model="readerIp" placeholder="读写器IP地址" class="ip-input" />
        <el-button 
          type="primary" 
          :disabled="isReaderInit || isScanning" 
          @click="initReader"
        >
          初始化读写器
        </el-button>
        <el-button 
          :type="isScanning ? 'danger' : 'success'" 
          :disabled="!isReaderInit" 
          @click="toggleScan"
        >
          {{ isScanning ? '停止扫描' : '开始扫描' }}
        </el-button>
        <el-button 
          type="warning" 
          :disabled="!isReaderInit" 
          @click="closeReader"
        >
          关闭读写器
        </el-button>
        <el-button 
          type="info" 
          @click="checkStatus"
        >
          检查状态
        </el-button>
      </div>
      
      <div class="scan-stats" v-if="isReaderInit">
        <el-tag type="info" effect="dark">已绑定标签: {{ boundCount }}</el-tag>
        <el-tag type="warning" effect="dark">未绑定标签: {{ unboundCount }}</el-tag>
        <el-tag :type="isScanning ? 'success' : 'danger'" effect="dark">
          扫描状态: {{ isScanning ? '扫描中' : '已停止' }}
        </el-tag>
      </div>
    </div>
    
    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab" type="card">
      <!-- 扫描管理标签页 -->
      <el-tab-pane label="扫描管理" name="scan">
        <div class="scan-actions">
          <el-button 
            type="primary" 
            :disabled="scanResults.length === 0 || isScanning || loading" 
            @click="confirmInbound"
          >
            确认入库
          </el-button>
          <el-button 
            type="danger" 
            :disabled="scanResults.length === 0 || isScanning || loading" 
            @click="clearScanResults"
          >
            清空结果
          </el-button>
        </div>
        
        <!-- 扫描结果表格 -->
        <el-table 
          v-loading="loading" 
          :data="scanResults" 
          style="width: 100%"
          border
        >
          <el-table-column prop="rfidTag" label="RFID标签" min-width="180" />
          <el-table-column prop="productName" label="商品名称" min-width="120" />
          <el-table-column prop="categoryName" label="商品类别" min-width="100" />
          <el-table-column prop="price" label="单价" min-width="80" />
          <el-table-column prop="quantity" label="数量" min-width="80" />
          <el-table-column prop="specification" label="规格" min-width="120" />
          <el-table-column prop="scanTime" label="扫描时间" min-width="120" />
          <el-table-column prop="status" label="状态" min-width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'bound' ? 'success' : 'warning'">
                {{ scope.row.status === 'bound' ? '已绑定' : '未绑定' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="180" fixed="right">
            <template #default="scope">
              <el-button 
                type="primary" 
                size="small" 
                @click="bindProduct(scope.row)"
                :disabled="scope.row.status === 'bound' || isScanning"
              >
                {{ scope.row.status === 'bound' ? '已绑定' : '绑定商品' }}
              </el-button>
              <el-button 
                type="danger" 
                size="small" 
                @click="deleteScanItem(scope.$index)"
                :disabled="isScanning"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 空状态 -->
        <div v-if="!loading && scanResults.length === 0" class="empty-state">
          <el-empty description="暂无扫描结果" />
        </div>
        </el-tab-pane>
        
        <!-- 未绑定标签标签页 -->
      <el-tab-pane label="未绑定标签" name="unbound">
        <div class="search-area">
          <el-input 
            v-model="searchKeyword" 
            placeholder="搜索标签ID" 
            clearable 
            prefix-icon="el-icon-search"
          />
        </div>
        
        <el-table 
          :data="filteredUnboundTags" 
          style="width: 100%"
          border
        >
          <el-table-column prop="rfidTag" label="RFID标签" min-width="180" />
          <el-table-column prop="scanTime" label="首次扫描时间" min-width="180">
            <template #default="scope">
              {{ formatDate(scope.row.scanTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="scanCount" label="扫描次数" min-width="100" />
          <el-table-column label="操作" min-width="220" fixed="right">
            <template #default="scope">
              <el-button 
                type="primary" 
                size="small" 
                @click="bindProduct(scope.row)"
              >
                绑定商品
              </el-button>
              <el-button 
                type="danger" 
                size="small" 
                @click="deleteTag(scope.row)"
              >
                删除标签
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <!-- 入库记录标签页 -->
      <el-tab-pane label="入库记录" name="records">
        <div class="search-area">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </div>
        
        <el-table 
          v-loading="loading" 
          :data="inboundRecords" 
          style="width: 100%"
          border
        >
          <el-table-column prop="recordId" label="记录ID" min-width="120" />
          <el-table-column prop="operator" label="操作人" min-width="100" />
          <el-table-column prop="totalTags" label="总标签数" min-width="100" />
          <el-table-column prop="boundTags" label="已绑定标签" min-width="120" />
          <el-table-column prop="unboundTags" label="未绑定标签" min-width="120" />
          <el-table-column prop="inboundTime" label="入库时间" min-width="180">
            <template #default="scope">
              {{ formatDate(scope.row.inboundTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="100" fixed="right">
            <template #default="scope">
              <el-button 
                type="primary" 
                size="small" 
                @click="viewRecordDetails(scope.row)"
              >
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
    
    <!-- 绑定商品对话框 -->
    <el-dialog
      title="绑定商品"
      v-model="bindDialogVisible"
      width="500px"
      :before-close="() => bindDialogVisible = false"
    >
      <el-form ref="bindFormRef" :model="bindForm" :rules="bindRules" label-width="120px">
        <el-form-item label="RFID标签">
          <el-input v-model="bindForm.rfidTag" disabled />
        </el-form-item>
        <el-form-item label="选择商品" prop="productId">
          <el-select
            v-model="bindForm.productId"
            placeholder="请选择商品"
            filterable
            allow-create
            default-first-option
            :remote="true"
            :remote-method="searchProducts"
            clearable
            @select="onProductSelect"
          >
            <el-option
              v-for="item in mockProducts"
              :key="item.id"
              :label="`${item.id} - ${item.name}`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品信息">
          <div v-if="selectedProduct" class="product-info">
            <p>名称: {{ selectedProduct.name }}</p>
            <p>规格: {{ selectedProduct.spec }}</p>
            <p>库存: {{ selectedProduct.stock }}</p>
            <p>采购价: ¥{{ selectedProduct.purchasePrice }}</p>
          </div>
          <p v-else class="no-product">请选择商品</p>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="bindDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmBind">确定绑定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// RFID读写器相关状态
const readerIp = ref('127.0.0.1')
const isReaderInit = ref(false)
const isScanning = ref(false)
const loading = ref(false)
const activeTab = ref('scan')

// 扫描结果列表
const scanResults = ref([])
const unboundTags = ref([])
const inboundRecords = ref([])
const searchKeyword = ref('')
const dateRange = ref([])

// 绑定对话框相关
const bindDialogVisible = ref(false)
const bindFormRef = ref(null)
const bindForm = reactive({
  rfidTag: '',
  productId: ''
})
const selectedProduct = ref(null)

const bindRules = {
  productId: [{ required: true, message: '请选择商品', trigger: 'blur' }]
}

// 计算属性
const boundCount = computed(() => {
  return scanResults.value.filter(tag => tag.status === 'bound').length
})

const unboundCount = computed(() => {
  return scanResults.value.filter(tag => tag.status === 'unbound').length
})

const filteredUnboundTags = computed(() => {
  if (!searchKeyword.value) return unboundTags.value
  return unboundTags.value.filter(tag => 
    tag.rfidTag.includes(searchKeyword.value)
  )
})

// 模拟商品数据
const mockProducts = [
  { id: 'P001', name: '可口可乐 500ml', spec: '500ml/瓶', stock: 100, purchasePrice: 2.5 },
  { id: 'P002', name: '农夫山泉 550ml', spec: '550ml/瓶', stock: 150, purchasePrice: 2.0 },
  { id: 'P003', name: '康师傅红烧牛肉面', spec: '120g/袋', stock: 80, purchasePrice: 3.5 },
  { id: 'P004', name: '德芙巧克力', spec: '86g/盒', stock: 50, purchasePrice: 12.0 },
  { id: 'P005', name: '旺旺仙贝', spec: '52g/袋', stock: 120, purchasePrice: 4.5 }
]

// 初始化RFID读写器
const initReader = async () => {
  try {
    // 模拟API调用成功
    await new Promise(resolve => setTimeout(resolve, 500))
    isReaderInit.value = true
    ElMessage.success('RFID读写器初始化成功')
  } catch (error) {
    console.error('初始化RFID读写器失败:', error)
    ElMessage.error('初始化RFID读写器失败')
  }
}

// 开始扫描
const startScan = async () => {
  try {
    isScanning.value = true
    ElMessage.info('开始扫描RFID标签...')
    
    // 模拟扫描过程
    const simulateScan = () => {
      if (isScanning.value) {
        // 生成随机标签ID
        const tagId = generateTagId()
        const existingItem = scanResults.value.find(item => item.rfidTag === tagId)
        
        if (!existingItem) {
          // 模拟70%概率为已绑定标签
          const isBound = Math.random() < 0.7
          const product = isBound ? mockProducts[Math.floor(Math.random() * mockProducts.length)] : null
          const now = new Date()
          const timeStr = now.toLocaleTimeString('zh-CN')
          
          // 添加扫描结果
          scanResults.value.push({
            rfidTag: tagId,
            productName: product ? product.name : '未绑定',
            categoryName: product ? '饮料' : '-',
            price: product ? (product.purchasePrice * 1.3).toFixed(2) : '0',
            quantity: 1,
            specification: product ? product.spec : '-',
            scanTime: timeStr,
            status: isBound ? 'bound' : 'unbound'
          })
          
          // 如果是未绑定标签，添加到未绑定列表
          if (!isBound) {
            const existingUnbound = unboundTags.value.find(t => t.rfidTag === tagId)
            if (!existingUnbound) {
              unboundTags.value.push({
                rfidTag: tagId,
                scanTime: new Date(),
                scanCount: 1
              })
            } else {
              existingUnbound.scanCount++
            }
          }
        } else {
          // 已存在的标签，增加数量
          existingItem.quantity += 1
          const now = new Date()
          existingItem.scanTime = now.toLocaleTimeString('zh-CN')
        }
        
        setTimeout(simulateScan, 2000)
      }
    }
    
    simulateScan()
  } catch (error) {
    console.error('开始扫描失败:', error)
    ElMessage.error('开始扫描失败')
    isScanning.value = false
  }
}

// 停止扫描
const stopScan = async () => {
  try {
    isScanning.value = false
    ElMessage.success('已停止扫描')
  } catch (error) {
    console.error('停止扫描失败:', error)
    ElMessage.error('停止扫描失败')
  }
}

// 关闭读写器
const closeReader = async () => {
  try {
    isScanning.value = false
    isReaderInit.value = false
    ElMessage.success('RFID读写器已关闭')
  } catch (error) {
    console.error('关闭读写器失败:', error)
    ElMessage.error('关闭读写器失败')
  }
}

// 检查状态
const checkStatus = () => {
  ElMessage.info(`读写器状态: ${isReaderInit.value ? '已初始化' : '未初始化'}\n扫描状态: ${isScanning.value ? '扫描中' : '已停止'}`)
}

// 删除扫描项
const deleteScanItem = (index) => {
  const item = scanResults.value[index]
  ElMessageBox.confirm('确定要删除该项吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    scanResults.value.splice(index, 1)
    
    // 如果是未绑定标签，从unbound列表中移除
    if (item.status === 'unbound') {
      const unboundIndex = unboundTags.value.findIndex(t => t.rfidTag === item.rfidTag)
      if (unboundIndex !== -1) {
        unboundTags.value.splice(unboundIndex, 1)
      }
    }
    
    ElMessage.success('删除成功')
  }).catch(() => {
    // 用户取消操作
  })
}

// 确认入库函数
const confirmInbound = () => {
  const totalQuantity = scanResults.value.reduce((sum, item) => sum + item.quantity, 0)
  
  ElMessageBox.confirm(`确定要将 ${totalQuantity} 件商品入库吗？`, '确认入库', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      loading.value = true
      
      // 模拟入库操作
      await new Promise(resolve => setTimeout(resolve, 1000))
      
      // 记录入库信息
      const newRecord = {
        recordId: 'IR' + Math.random().toString(36).substring(2, 8).toUpperCase(),
        operator: '当前用户',
        totalTags: scanResults.value.length,
        boundTags: boundCount.value,
        unboundTags: unboundCount.value,
        inboundTime: new Date()
      }
      
      inboundRecords.value.unshift(newRecord)
      
      ElMessage.success('商品入库成功')
      scanResults.value = [] // 清空扫描结果
    } catch (error) {
      ElMessage.error('商品入库失败')
    } finally {
      loading.value = false
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 清空扫描结果
const clearScanResults = () => {
  ElMessageBox.confirm('确定要清空所有扫描结果吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    scanResults.value = []
    ElMessage.success('已清空扫描结果')
  }).catch(() => {
    // 用户取消操作
  })
}

// 辅助方法
const toggleScan = () => {
  if (isScanning.value) {
    stopScan()
  } else {
    startScan()
  }
}

const generateTagId = () => {
  return 'RFID' + Math.random().toString(36).substring(2, 11).toUpperCase()
}

const searchProducts = (queryString, cb) => {
  const results = mockProducts.filter(product => 
    product.id.includes(queryString) || 
    product.name.toLowerCase().includes(queryString.toLowerCase())
  )
  cb(results.map(item => ({
    value: item.id,
    label: `${item.id} - ${item.name}`
  })))
}

const onProductSelect = (item) => {
  selectedProduct.value = mockProducts.find(p => p.id === item.value)
}

const bindProduct = (tag) => {
  bindForm.rfidTag = tag.rfidTag || tag.tagId
  bindForm.productId = ''
  selectedProduct.value = null
  bindDialogVisible.value = true
}

const confirmBind = async () => {
  try {
    await bindFormRef.value.validate()
    
    // 更新标签状态
    const tagIndex = scanResults.value.findIndex(t => t.rfidTag === bindForm.rfidTag)
    if (tagIndex !== -1) {
      scanResults.value[tagIndex].productName = selectedProduct.value.name
      scanResults.value[tagIndex].categoryName = '饮料'
      scanResults.value[tagIndex].price = (selectedProduct.value.purchasePrice * 1.3).toFixed(2)
      scanResults.value[tagIndex].specification = selectedProduct.value.spec
      scanResults.value[tagIndex].status = 'bound'
    }
    
    // 从unbound列表中移除
    const unboundIndex = unboundTags.value.findIndex(t => t.rfidTag === bindForm.rfidTag)
    if (unboundIndex !== -1) {
      unboundTags.value.splice(unboundIndex, 1)
    }
    
    bindDialogVisible.value = false
    ElMessage.success('标签绑定成功')
  } catch (error) {
    ElMessage.error('请选择商品')
  }
}

const deleteTag = (tag) => {
  ElMessage.confirm(`确定要删除标签 ${tag.rfidTag} 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 从未绑定列表移除
    const index = unboundTags.value.findIndex(t => t.rfidTag === tag.rfidTag)
    if (index !== -1) {
      unboundTags.value.splice(index, 1)
    }
    
    // 从扫描记录中移除
    const scanIndex = scanResults.value.findIndex(t => t.rfidTag === tag.rfidTag)
    if (scanIndex !== -1) {
      scanResults.value.splice(scanIndex, 1)
    }
    
    ElMessage.success('标签已删除')
  }).catch(() => {})
}

const viewRecordDetails = (record) => {
  ElMessage.info(`查看记录 ${record.recordId} 的详情`)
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

// 生命周期
onMounted(() => {
  loading.value = true
  
  // 模拟加载入库记录
  setTimeout(() => {
    inboundRecords.value = [
      {
        recordId: 'IR001',
        operator: '张三',
        totalTags: 120,
        boundTags: 110,
        unboundTags: 10,
        inboundTime: new Date('2024-01-15T10:30:00')
      },
      {
        recordId: 'IR002',
        operator: '李四',
        totalTags: 85,
        boundTags: 80,
        unboundTags: 5,
        inboundTime: new Date('2024-01-14T15:45:00')
      },
      {
        recordId: 'IR003',
        operator: '王五',
        totalTags: 200,
        boundTags: 190,
        unboundTags: 10,
        inboundTime: new Date('2024-01-13T09:20:00')
      }
    ]
    
    loading.value = false
  }, 1000)
})

onUnmounted(() => {
  // 组件卸载时停止扫描
  stopScan()
})
</script>

<style scoped>
.rfid-inbound-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20px;
}

.operation-area {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.reader-controls {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
  flex-wrap: wrap;
}

.ip-input {
  width: 200px;
}

.scan-stats {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.scan-actions {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-area {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
}

.product-info {
  background-color: #f9f9f9;
  padding: 10px;
  border-radius: 4px;
  font-size: 14px;
}

.product-info p {
  margin: 5px 0;
}

.no-product {
  color: #909399;
  font-size: 14px;
}

:deep(.el-table__row) {
  cursor: pointer;
}

:deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}
</style>