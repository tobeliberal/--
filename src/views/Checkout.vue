<template>
  <div class="checkout-container">
    <div class="header-section">
      <h1>智能收银系统</h1>
      <div class="stats-info">
        <span>今日订单: {{ todayStats.orderCount }}</span>
        <span>今日销售额: ¥{{ todayStats.salesAmount }}</span>
      </div>
    </div>

    <div class="scanner-section">
      <h3>商品扫描</h3>
      <div class="scanner-controls">
        <el-button type="primary" size="large" @click="startScanning" :disabled="scanning">
              <i v-if="!scanning" class="el-icon-search"></i>
          <i v-else class="el-icon-loading"></i>
          {{ scanning ? '扫描中...' : '开始扫描' }}
        </el-button>
        <el-button type="danger" size="large" @click="stopScanning" :disabled="!scanning">
          <i class="el-icon-close"></i>
          停止扫描
        </el-button>
        <el-button type="warning" @click="clearCart" :disabled="cartItems.length === 0">
          <i class="el-icon-delete"></i>
          清空购物车
        </el-button>
        <el-button type="info" @click="showHistory = true">
          <el-icon><Time /></el-icon>
          交易记录
        </el-button>
      </div>
    </div>
    
    <!-- 手动输入商品 -->
    <div class="manual-input-section">
      <h3>手动输入</h3>
      <div class="input-controls">
        <el-input
          v-model="manualInput"
          placeholder="请输入商品条码或RFID标签"
          clearable
          @keyup.enter="addManualItem"
          style="width: 300px; margin-right: 10px"
        >
          <template #append>
            <el-button @click="addManualItem" icon="el-icon-plus" />
          </template>
        </el-input>
        
        <!-- 商品搜索 -->
        <el-select
          v-model="selectedProduct"
          filterable
          remote
          placeholder="搜索商品"
          :remote-method="searchProducts"
          :loading="searching"
          style="width: 300px; margin-right: 10px"
        >
          <el-option
            v-for="product in searchResults"
            :key="product.productId"
            :label="product.productName + ' - ¥' + product.price.toFixed(2)"
            :value="product"
          />
        </el-select>
        <el-button @click="addSelectedProduct" :disabled="!selectedProduct">
          <el-icon><Plus /></el-icon>
          添加商品
        </el-button>
      </div>
    </div>

    <div class="main-content">
      <div class="cart-section">
        <h3>购物车</h3>
        <el-table :data="cartItems" style="width: 100%" height="400px">
          <el-table-column prop="productName" label="商品名称" min-width="200" />
          <el-table-column prop="price" label="单价" width="100">
            <template #default="scope">
              ¥{{ scope.row.price.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="100">
            <template #default="scope">
              <el-input-number
                v-model="scope.row.quantity"
                :min="1"
                size="small"
                @change="updateItemQuantity(scope.row)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="subtotal" label="小计" width="120">
            <template #default="scope">
              ¥{{ scope.row.subtotal.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="scope">
              <el-button type="danger" size="small" @click="removeItem(scope.row)">
                <i class="el-icon-delete"></i>
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="total-amount">
            <h3>总计: ¥{{ cartTotalAmount.toFixed(2) }}</h3>
            <p>共 {{ itemCount }} 件商品</p>
          </div>
      </div>

      <div class="payment-section">
        <h3>支付方式</h3>
        <el-radio-group v-model="paymentMethod" size="large">
          <el-radio label="cash">
            <i class="el-icon-wallet"></i>
            现金
          </el-radio>
          <el-radio label="alipay">
            <i class="el-icon-money"></i>
            支付宝
          </el-radio>
          <el-radio label="wechat">
            <i class="el-icon-chat-line-round"></i>
            微信支付
          </el-radio>
          <el-radio label="card">
            <i class="el-icon-credit-card"></i>
            银行卡
          </el-radio>
        </el-radio-group>

        <!-- 银行卡支付额外信息 -->
        <div v-if="paymentMethod === 'card'" class="card-info">
          <el-input v-model="cardNumber" placeholder="请输入银行卡号" />
          <el-input v-model="cardHolder" placeholder="请输入持卡人姓名" />
        </div>
        
        <!-- 优惠券 -->
        <div class="coupon-section">
          <el-form-item label="优惠券">
            <el-select v-model="selectedCoupon" placeholder="选择优惠券" clearable>
              <el-option 
                v-for="coupon in availableCoupons" 
                :key="coupon.id" 
                :label="coupon.name" 
                :value="coupon"
                :disabled="coupon.minSpend > totalAmount"
              >
                <span>{{ coupon.name }}</span>
                <span v-if="coupon.minSpend > 0" class="coupon-condition">
                  (满{{ coupon.minSpend }}元可用)
                </span>
              </el-option>
            </el-select>
          </el-form-item>
          <div v-if="selectedCoupon" class="coupon-info">
            <el-tag type="success">{{ selectedCoupon.name }}</el-tag>
            <span class="discount-amount">
              {{ selectedCoupon.type === 'percentage' ? 
                `优惠${Math.round(selectedCoupon.discount * 10)}%` : 
                `优惠金额: -¥${selectedCoupon.discount.toFixed(2)}` 
              }}
            </span>
          </div>
        </div>
        
        <!-- 结算信息 -->
        <div class="checkout-summary">
          <div class="summary-row">
            <span>商品总价:</span>
            <span>¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="summary-row" v-if="selectedCoupon">
            <span>优惠券折扣:</span>
            <span class="discount">
              -¥{{ (selectedCoupon.type === 'percentage' ? 
                totalAmount * selectedCoupon.discount : 
                selectedCoupon.discount).toFixed(2) 
              }}
            </span>
          </div>
          <div class="summary-row total">
            <span>实付金额:</span>
            <span class="final-amount">¥{{ finalAmount.toFixed(2) }}</span>
          </div>
        </div>

        <div class="checkout-actions">
          <el-button type="success" class="checkout-button" size="large" @click="handleCheckout" :disabled="cartItems.length === 0">
            <i class="el-icon-check"></i>
            确认结账
          </el-button>
        </div>

        <!-- 快速结账按钮 -->
        <div class="quick-checkout">
          <el-button type="primary" plain @click="handleQuickCheckout">
            <i class="el-icon-search"></i>
            RFID快速结账
          </el-button>
        </div>
      </div>
      
      <!-- 交易历史对话框 -->
      <el-dialog
        v-model="showHistory"
        title="交易历史记录"
        width="70%"
        :before-close="handleCloseHistory"
      >
        <div class="history-filters">
          <el-date-picker
            v-model="historyDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="loadHistoryData"
          />
          <el-input
            v-model="historyKeyword"
            placeholder="搜索订单号或商品名称"
            clearable
            @keyup.enter="loadHistoryData"
            style="width: 300px; margin-left: 10px"
          >
            <template #append>
              <el-button @click="loadHistoryData" icon="el-icon-search" />
            </template>
          </el-input>
          <el-button type="primary" @click="loadHistoryData" style="margin-left: 10px">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
        </div>
        
        <el-dialog
        v-model="showHistory"
        title="历史订单"
        width="80%"
      >
        <el-table :data="historyOrders" style="width: 100%" height="500px">
          <el-table-column prop="orderNo" label="订单号" width="180" />
          <el-table-column prop="totalAmount" label="订单金额" width="100">
            <template #default="scope">
              ¥{{ scope.row.totalAmount.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="discountAmount" label="优惠金额" width="100">
            <template #default="scope">
              ¥{{ scope.row.discountAmount.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="actualAmount" label="实付金额" width="100">
            <template #default="scope">
              ¥{{ scope.row.actualAmount.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="paymentMethod" label="支付方式" width="100">
            <template #default="scope">
              {{ getPaymentMethodName(scope.row.paymentMethod) }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="交易时间" width="180" />
          <el-table-column prop="itemCount" label="商品数量" width="80" />
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button type="primary" size="small" @click="viewOrderDetails(scope.row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="history-pagination">
          <el-pagination
            v-model:current-page="historyCurrentPage"
            v-model:page-size="historyPageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="historyTotal"
            @size-change="handleHistorySizeChange"
            @current-change="handleHistoryCurrentChange"
          ></el-pagination>
        </div>
        
        <template #footer>
            <el-button @click="showHistory = false">关闭</el-button>
          </template>
      </el-dialog>
      
      <!-- 订单详情对话框 -->
      <el-dialog
        v-model="showOrderDetail"
        title="订单详情"
        width="50%"
      >
        <div class="order-detail">
          <h4>订单信息</h4>
          <el-descriptions border>
            <el-descriptions-item label="订单号">{{ selectedOrder?.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="交易时间">{{ selectedOrder?.createTime }}</el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ getPaymentMethodName(selectedOrder?.paymentMethod) }}</el-descriptions-item>
            <el-descriptions-item label="收银员">{{ selectedOrder?.cashierName || '系统管理员' }}</el-descriptions-item>
          </el-descriptions>
          
          <h4 style="margin-top: 20px">商品列表</h4>
          <el-table :data="selectedOrder?.items" style="width: 100%">
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="unitPrice" label="单价" width="100">
              <template #default="scope">
                ¥{{ scope.row.unitPrice.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="subtotal" label="小计" width="100">
              <template #default="scope">
                ¥{{ scope.row.subtotal.toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
          
          <div class="order-summary">
            <div class="summary-row">
              <span>商品总价:</span>
              <span>¥{{ selectedOrder?.totalAmount?.toFixed(2) }}</span>
            </div>
            <div class="summary-row" v-if="selectedOrder?.discountAmount > 0">
              <span>优惠金额:</span>
              <span class="discount">-¥{{ selectedOrder?.discountAmount?.toFixed(2) }}</span>
            </div>
            <div class="summary-row total">
              <span>实付金额:</span>
              <span class="final-amount">¥{{ selectedOrder?.actualAmount?.toFixed(2) }}</span>
            </div>
          </div>
        </div>
        
        <template #footer>
          <el-button @click="showOrderDetail = false">关闭</el-button>
        </template>
      </el-dialog>
      
      <el-table :data="historyOrders" style="width: 100%" height="500px">
          <el-table-column prop="orderNo" label="订单号" width="180" />
          <el-table-column prop="totalAmount" label="订单金额" width="100">
            <template #default="scope">
              ¥{{ scope.row.totalAmount.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="discountAmount" label="优惠金额" width="100">
            <template #default="scope">
              ¥{{ scope.row.discountAmount.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="actualAmount" label="实付金额" width="100">
            <template #default="scope">
              ¥{{ scope.row.actualAmount.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="paymentMethod" label="支付方式" width="100">
            <template #default="scope">
              {{ getPaymentMethodName(scope.row.paymentMethod) }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="交易时间" width="180" />
          <el-table-column prop="itemCount" label="商品数量" width="80" />
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button type="primary" size="small" @click="viewOrderDetails(scope.row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="history-pagination">
          <el-pagination
            v-model:current-page="historyCurrentPage"
            v-model:page-size="historyPageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="historyTotal"
            @size-change="handleHistorySizeChange"
            @current-change="handleHistoryCurrentChange"
          ></el-pagination>
        </div>
        
        <template #footer>
          <el-button @click="showHistory = false">关闭</el-button>
        </template>
      </el-dialog>
      
      <!-- 订单详情对话框 -->
      <el-dialog
        v-model="showOrderDetail"
        title="订单详情"
        width="50%"
      >
        <div class="order-detail">
          <h4>订单信息</h4>
          <el-descriptions border>
            <el-descriptions-item label="订单号">{{ selectedOrder?.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="交易时间">{{ selectedOrder?.createTime }}</el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ getPaymentMethodName(selectedOrder?.paymentMethod) }}</el-descriptions-item>
            <el-descriptions-item label="收银员">{{ selectedOrder?.cashierName || '系统管理员' }}</el-descriptions-item>
          </el-descriptions>
          
          <h4 style="margin-top: 20px">商品列表</h4>
          <el-table :data="selectedOrder?.items" style="width: 100%">
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="unitPrice" label="单价" width="100">
              <template #default="scope">
                ¥{{ scope.row.unitPrice.toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="subtotal" label="小计" width="100">
              <template #default="scope">
                ¥{{ scope.row.subtotal.toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
          
          <div class="order-summary">
            <div class="summary-row">
              <span>商品总价:</span>
              <span>¥{{ selectedOrder?.totalAmount?.toFixed(2) }}</span>
            </div>
            <div class="summary-row" v-if="selectedOrder?.discountAmount > 0">
              <span>优惠金额:</span>
              <span class="discount">-¥{{ selectedOrder?.discountAmount?.toFixed(2) }}</span>
            </div>
            <div class="summary-row total">
              <span>实付金额:</span>
              <span class="final-amount">¥{{ selectedOrder?.actualAmount?.toFixed(2) }}</span>
            </div>
          </div>
        </div>
        
        <template #footer>
          <el-button @click="showOrderDetail = false">关闭</el-button>
        </template>
      </el-dialog>
    </div>

    <!-- 结账成功弹窗 -->
      <el-dialog v-model="showSuccessDialog" title="结账成功" width="40%" center>
        <div class="success-content">
          <div class="success-icon">
            <i style="font-size: 60px; color: #67C23A;" class="el-icon-circle-check"></i>
          </div>
          <h2>¥{{ checkoutResult?.actualAmount?.toFixed(2) }}</h2>
          <p>订单号: {{ checkoutResult?.orderNo }}</p>
          <p>商品总价: ¥{{ checkoutResult?.totalAmount?.toFixed(2) }}</p>
          <p v-if="checkoutResult?.discountAmount > 0">优惠金额: -¥{{ checkoutResult?.discountAmount?.toFixed(2) }}</p>
          <p>支付方式: {{ getPaymentMethodName(checkoutResult?.paymentMethod) }}</p>
          <p>交易时间: {{ checkoutResult?.createTime }}</p>
        </div>
        <template #footer>
          <el-button type="primary" @click="closeSuccessDialog">
            完成
          </el-button>
        </template>
      </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
// 移除图标导入

// 模拟API调用
const api = {
  startRFIDScan: async () => {
    const response = await fetch('/api/checkout/rfid/scan', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    return response.json()
  },
  
  checkout: async (request) => {
    const response = await fetch('/api/checkout/submit', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(request)
    })
    return response.json()
  },
  
  quickCheckout: async (request) => {
    const response = await fetch('/api/checkout/quick', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(request)
    })
    return response.json()
  },
  
  getTodayStats: async () => {
    const response = await fetch('/api/checkout/stats/today')
    return response.json()
  }
}

// 响应式数据
const scanning = ref(false)
const cartItems = ref([])
const paymentMethod = ref('cash')
const cardNumber = ref('')
const cardHolder = ref('')
const showSuccessDialog = ref(false)
const checkoutResult = ref(null)
const todayStats = ref({ orderCount: 0, salesAmount: 0 })
const manualInput = ref('')
const selectedProduct = ref(null)
const searching = ref(false)
const searchResults = ref([])

// 计算属性
const totalAmount = computed(() => {
  return cartItems.value.reduce((total, item) => {
    return total + item.subtotal
  }, 0)
})

const itemCount = computed(() => {
  return cartItems.value.reduce((count, item) => {
    return count + item.quantity
  }, 0)
})

// 方法
const startScanning = async () => {
  try {
    scanning.value = true
    ElMessage.info('开始扫描商品，请将商品放在扫描区域...')
    
    // 调用后端RFID扫描接口
    const response = await api.startRFIDScan()
    
    if (response.items && response.items.length > 0) {
      // 合并扫描结果到购物车
      mergeScanResults(response.items)
      ElMessage.success(`成功扫描 ${response.items.length} 件商品`)
    } else {
      ElMessage.warning('未扫描到任何商品')
    }
  } catch (error) {
    ElMessage.error('扫描失败: ' + (error.message || '未知错误'))
    console.error('扫描错误:', error)
  } finally {
    scanning.value = false
  }
}

const stopScanning = () => {
  scanning.value = false
  ElMessage.info('已停止扫描')
}

const mergeScanResults = (newItems) => {
  newItems.forEach(newItem => {
    const existingItem = cartItems.value.find(item => item.productId === newItem.productId)
    if (existingItem) {
      // 如果商品已存在，增加数量
      existingItem.quantity += newItem.quantity
      existingItem.subtotal = existingItem.price * existingItem.quantity
    } else {
      // 如果是新商品，添加到购物车
      cartItems.value.push({
        ...newItem,
        price: parseFloat(newItem.unitPrice || newItem.price),
        subtotal: parseFloat(newItem.subtotal || (newItem.price * newItem.quantity))
      })
    }
  })
}

const updateItemQuantity = (item) => {
  item.subtotal = item.price * item.quantity
}

const removeItem = (item) => {
  const index = cartItems.value.indexOf(item)
  if (index > -1) {
    cartItems.value.splice(index, 1)
    ElMessage.success('已移除商品')
  }
}

const clearCart = () => {
  ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    cartItems.value = []
    ElMessage.success('购物车已清空')
  }).catch(() => {
    // 用户取消操作
  })
}

const handleCheckout = async () => {
  if (cartItems.value.length === 0) {
    ElMessage.warning('购物车为空，无法结账')
    return
  }

  // 检查优惠券使用条件
  if (selectedCoupon.value && selectedCoupon.value.minSpend > totalAmount.value) {
    ElMessage.warning(`优惠券使用条件：订单金额满${selectedCoupon.value.minSpend}元`)
    return
  }

  // 构建结账请求
  const checkoutRequest = {
    items: cartItems.value.map(item => ({
      productId: item.productId,
      productName: item.productName,
      quantity: item.quantity,
      unitPrice: item.price,
      subtotal: item.subtotal,
      barcode: item.barcode,
      rfidTag: item.rfidTag
    })),
    totalAmount: totalAmount.value,
    paymentMethod: paymentMethod.value,
    paymentInfo: buildPaymentInfo(),
    cashierId: 'current_cashier', // 实际应用中从登录信息获取
    terminalId: 'terminal_001',    // 实际应用中从配置获取
    couponId: selectedCoupon.value?.id,
    couponType: selectedCoupon.value?.type,
    discountAmount: selectedCoupon.value ? 
      (selectedCoupon.value.type === 'percentage' ? 
        totalAmount.value * selectedCoupon.value.discount : 
        selectedCoupon.value.discount) : 0,
    finalAmount: finalAmount.value
  }

  try {
    ElMessage.info('正在处理结账...')
    // 模拟API调用
    // const response = await api.checkout(checkoutRequest)
    
    // 模拟成功响应
    setTimeout(() => {
      const orderNo = 'ORD' + Date.now()
      checkoutResult.value = {
        orderId: orderNo,
        totalAmount: totalAmount.value,
        discountAmount: selectedCoupon.value ? 
          (selectedCoupon.value.type === 'percentage' ? 
            totalAmount.value * selectedCoupon.value.discount : 
            selectedCoupon.value.discount) : 0,
        actualAmount: finalAmount.value,
        paymentMethod: paymentMethod.value,
        createTime: new Date().toLocaleString()
      }
      showSuccessDialog.value = true
      cartItems.value = [] // 清空购物车
    }, 1500)
    
  } catch (error) {
    ElMessage.error('结账失败: ' + (error.message || '未知错误'))
    console.error('结账错误:', error)
  }
}

const handleQuickCheckout = async () => {
  // 构建快速结账请求
  const quickCheckoutRequest = {
    paymentMethod: paymentMethod.value,
    paymentInfo: buildPaymentInfo(),
    cashierId: 'current_cashier',
    terminalId: 'terminal_001',
    useRfidScan: true
  }

  try {
    ElMessage.info('开始快速结账流程...')
    const response = await api.quickCheckout(quickCheckoutRequest)
    
    if (response.orderId) {
      checkoutResult.value = response
      showSuccessDialog.value = true
    } else {
      ElMessage.error('快速结账失败: ' + response.error)
    }
  } catch (error) {
    ElMessage.error('快速结账失败: ' + (error.message || '未知错误'))
    console.error('快速结账错误:', error)
  }
}

const buildPaymentInfo = () => {
  const paymentInfo = {}
  if (paymentMethod.value === 'card') {
    paymentInfo.cardNumber = cardNumber.value
    paymentInfo.cardHolder = cardHolder.value
  }
  return paymentInfo
}

// 优惠券相关
const availableCoupons = ref([
  { id: 1, name: '满100减10', discount: 10, minSpend: 100 },
  { id: 2, name: '满50减5', discount: 5, minSpend: 50 },
  { id: 3, name: '新人立减15', discount: 15, minSpend: 0 },
  { id: 4, name: '九折优惠', discount: 0.1, minSpend: 20, type: 'percentage' }
])
const selectedCoupon = ref(null)

// 交易历史相关
const showHistory = ref(false)
const historyOrders = ref([])
const historyCurrentPage = ref(1)
const historyPageSize = ref(10)
const historyTotal = ref(0)
const historyDateRange = ref([])
const historyKeyword = ref('')
const showOrderDetail = ref(false)
const selectedOrder = ref(null)

// 计算总价
const cartTotalAmount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.subtotal, 0)
})

// 计算实付金额
const finalAmount = computed(() => {
  if (!selectedCoupon.value) return cartTotalAmount.value
  
  const coupon = selectedCoupon.value
  if (coupon.type === 'percentage') {
    // 百分比折扣
    return Math.max(0, cartTotalAmount.value * (1 - coupon.discount))
  } else {
    // 固定金额折扣
    return Math.max(0, cartTotalAmount.value - coupon.discount)
  }
})

const closeSuccessDialog = () => {
  showSuccessDialog.value = false
  checkoutResult.value = null
  selectedCoupon.value = null // 重置优惠券
  loadTodayStats() // 更新今日统计
}

const getPaymentMethodName = (method) => {
  const methods = {
    'cash': '现金',
    'alipay': '支付宝',
    'wechat': '微信支付',
    'card': '银行卡'
  }
  return methods[method] || method
}

// 添加手动输入商品
const addManualItem = async () => {
  if (!manualInput.value.trim()) {
    ElMessage.warning('请输入商品条码或RFID标签')
    return
  }
  
  try {
    // 模拟商品查询
    const mockProduct = {
      productId: `prod_${Date.now()}`,
      productName: `商品${Math.floor(Math.random() * 1000)}`,
      price: Math.random() * 50 + 5,
      quantity: 1,
      subtotal: 0,
      barcode: manualInput.value,
      rfidTag: manualInput.value.startsWith('RFID') ? manualInput.value : undefined
    }
    mockProduct.subtotal = mockProduct.price * mockProduct.quantity
    
    // 添加到购物车
    cartItems.value.push(mockProduct)
    ElMessage.success('商品添加成功')
    manualInput.value = ''
  } catch (error) {
    ElMessage.error('商品添加失败: ' + (error.message || '未知错误'))
  }
}

// 搜索商品
const searchProducts = async (keyword) => {
  if (!keyword.trim()) {
    searchResults.value = []
    return
  }
  
  searching.value = true
  try {
    // 模拟商品搜索
    setTimeout(() => {
      const mockResults = Array.from({ length: 5 }, (_, i) => ({
        productId: `prod_${i}`,
        productName: `${keyword}商品${i + 1}`,
        price: Math.random() * 50 + 5,
        barcode: `BAR${Math.floor(Math.random() * 1000000)}`,
        rfidTag: `RFID${Math.floor(Math.random() * 1000000)}`
      }))
      searchResults.value = mockResults
      searching.value = false
    }, 300)
  } catch (error) {
    searching.value = false
    ElMessage.error('搜索失败: ' + (error.message || '未知错误'))
  }
}

// 添加选中的商品
const addSelectedProduct = () => {
  if (!selectedProduct.value) {
    ElMessage.warning('请选择要添加的商品')
    return
  }
  
  const product = {
    ...selectedProduct.value,
    quantity: 1,
    subtotal: selectedProduct.value.price
  }
  
  // 检查是否已存在
  const existingItem = cartItems.value.find(item => item.productId === product.productId)
  if (existingItem) {
    existingItem.quantity++
    existingItem.subtotal = existingItem.price * existingItem.quantity
  } else {
    cartItems.value.push(product)
  }
  
  ElMessage.success('商品添加成功')
  selectedProduct.value = null
}

const loadTodayStats = async () => {
  try {
    const stats = await api.getTodayStats()
    todayStats.value = {
      orderCount: stats.todayOrderCount || 0,
      salesAmount: stats.todaySalesAmount || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    // 提供模拟数据以确保界面正常显示
    todayStats.value = {
      orderCount: Math.floor(Math.random() * 100),
      salesAmount: Math.random() * 10000
    }
  }
}

// 加载历史数据
const loadHistoryData = async () => {
  try {
    // 模拟从服务器加载历史订单数据
    const mockOrders = []
    const totalCount = 50 // 模拟总记录数
    
    // 生成模拟数据
    for (let i = 0; i < historyPageSize.value; i++) {
      const index = (historyCurrentPage.value - 1) * historyPageSize.value + i
      if (index >= totalCount) break
      
      const itemCount = Math.floor(Math.random() * 10) + 1
      const total = Math.random() * 200 + 10
      const discount = Math.random() < 0.5 ? Math.random() * 20 : 0
      const paymentMethods = ['cash', 'alipay', 'wechat', 'card']
      
      mockOrders.push({
        id: index + 1,
        orderNo: 'ORD' + (1000000 + index),
        totalAmount: total,
        discountAmount: discount,
        actualAmount: total - discount,
        paymentMethod: paymentMethods[Math.floor(Math.random() * paymentMethods.length)],
        createTime: new Date(Date.now() - Math.random() * 7 * 24 * 60 * 60 * 1000).toLocaleString(),
        itemCount: itemCount,
        items: Array.from({ length: itemCount }, (_, j) => ({
          productName: `商品${index}-${j}`,
          quantity: Math.floor(Math.random() * 5) + 1,
          unitPrice: Math.random() * 50 + 5,
          subtotal: (Math.random() * 50 + 5) * (Math.floor(Math.random() * 5) + 1)
        }))
      })
    }
    
    historyOrders.value = mockOrders
    historyTotal.value = totalCount
  } catch (error) {
    console.error('加载历史订单失败:', error)
    ElMessage.error('加载历史订单失败')
  }
}

// 处理分页大小变化
const handleHistorySizeChange = (size) => {
  historyPageSize.value = size
  historyCurrentPage.value = 1
  loadHistoryData()
}

// 处理页码变化
const handleHistoryCurrentChange = (current) => {
  historyCurrentPage.value = current
  loadHistoryData()
}

// 查看订单详情
const viewOrderDetails = (order) => {
  selectedOrder.value = order
  showOrderDetail.value = true
}

// 关闭历史记录对话框
const handleCloseHistory = () => {
  // 重置搜索条件
  historyDateRange.value = []
  historyKeyword.value = ''
  historyCurrentPage.value = 1
}

// 组件挂载时加载统计数据
onMounted(() => {
  loadTodayStats()
})

// 导出需要的响应式数据和方法
defineExpose({
  totalAmount,
  finalAmount,
  availableCoupons,
  selectedCoupon,
  showHistory,
  historyOrders,
  historyCurrentPage,
  historyPageSize,
  historyTotal,
  historyDateRange,
  historyKeyword,
  showOrderDetail,
  selectedOrder,
  loadHistoryData,
  handleHistorySizeChange,
  handleHistoryCurrentChange,
  viewOrderDetails,
  handleCloseHistory,
  manualInput,
  selectedProduct,
  searching,
  searchResults,
  addManualItem,
  searchProducts,
  addSelectedProduct
})
</script>

<style scoped>
.checkout-container {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #409EFF;
}

.header-section h1 {
  margin: 0;
  color: #303133;
}

.stats-info {
  display: flex;
  gap: 20px;
  font-size: 16px;
  color: #606266;
}

.scanner-section {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.scanner-section h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #303133;
}

.scanner-controls {
  display: flex;
  gap: 15px;
  align-items: center;
}

.main-content {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.cart-section {
  flex: 2;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.cart-section h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #303133;
}

.total-amount {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  text-align: right;
}

.total-amount h3 {
  margin: 0 0 5px 0;
  color: #f56c6c;
}

.total-amount p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.payment-section {
  flex: 1;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.payment-section h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #303133;
}

.card-info {
  margin-top: 15px;
  margin-bottom: 20px;
}

.card-info .el-input {
  margin-bottom: 10px;
}

.checkout-actions {
  margin-top: 30px;
}

.checkout-button {
  width: 100%;
  height: 50px;
    font-size: 18px;
  }
  
  .quick-checkout {
    margin-top: 15px;
    display: flex;
    justify-content: center;
  }
  
  /* 优惠券样式 */
  .coupon-section {
    margin: 20px 0;
    padding: 15px;
    background-color: #f9f9f9;
    border-radius: 8px;
  }
  
  .coupon-info {
    margin-top: 10px;
    display: flex;
    align-items: center;
    gap: 10px;
  }
  
  .coupon-condition {
    color: #666;
    font-size: 12px;
    margin-left: 5px;
  }
  
  .discount-amount {
    color: #ff4d4f;
    font-weight: bold;
  }
  
  /* 结算信息样式 */
  .checkout-summary {
    margin: 20px 0;
    padding: 15px;
    background-color: #f0f9ff;
    border-radius: 8px;
  }
  
  .summary-row {
    display: flex;
    justify-content: space-between;
    margin: 10px 0;
  }
  
  .summary-row.total {
    margin-top: 20px;
    padding-top: 10px;
    border-top: 1px solid #d9d9d9;
    font-weight: bold;
  }
  
  .discount {
    color: #ff4d4f;
  }
  
  .final-amount {
    color: #1890ff;
    font-size: 18px;
    font-weight: bold;
  }
  
  /* 交易历史样式 */
  .history-filters {
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .history-pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
  
  /* 订单详情样式 */
  .order-detail h4 {
    margin-bottom: 10px;
  }
  
  .order-summary {
    margin-top: 20px;
    padding: 15px;
    background-color: #f0f9ff;
    border-radius: 8px;
  }
  
  .success-content {
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  margin-bottom: 20px;
}

.success-content h2 {
  color: #f56c6c;
  margin: 10px 0;
}

.success-content p {
  color: #606266;
  margin: 5px 0;
}

@media (max-width: 768px) {
  .main-content {
    flex-direction: column;
  }
  
  .header-section {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .scanner-controls {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>