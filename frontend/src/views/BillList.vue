<template>
  <div>
    <el-card>
      <div style="display:flex;justify-content:space-between;margin-bottom:16px">
        <div>
          <el-select v-model="searchStatus" placeholder="账单状态" style="width:150px" clearable @change="fetchList">
            <el-option label="待支付" value="UNPAID" />
            <el-option label="已支付" value="PAID" />
            <el-option label="已退款" value="REFUNDED" />
            <el-option label="保险理赔中" value="INSURANCE" />
          </el-select>
          <el-button type="primary" style="margin-left:10px" @click="fetchList">查询</el-button>
        </div>
        <div>
          <el-input v-model="generatePatientId" placeholder="输入患者ID" style="width:180px" />
          <el-button type="success" style="margin-left:10px" @click="handleGenerate">生成账单</el-button>
        </div>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="billId" label="账单ID" width="100" />
        <el-table-column prop="billNumber" label="账单号" width="200" />
        <el-table-column prop="patientId" label="患者ID" width="150" />
        <el-table-column prop="totalAmount" label="总金额" width="100" />
        <el-table-column prop="insuranceAmount" label="医保金额" width="100" />
        <el-table-column prop="selfPayAmount" label="自付金额" width="100" />
        <el-table-column prop="paidAmount" label="实付金额" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="row.status === 'PAID' ? 'success' : row.status === 'UNPAID' ? 'danger' : 'info'">
              {{ { UNPAID: '待支付', PAID: '已支付', REFUNDED: '已退款', INSURANCE: '理赔中' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="generateTime" label="生成时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{row}">
            <el-button size="small" type="primary" @click="showSettleDialog(row)" v-if="row.status === 'UNPAID'">结算</el-button>
            <el-button size="small" type="warning" @click="showInsuranceDialog(row)" v-if="row.status === 'UNPAID' || row.status === 'PAID'">保险理赔</el-button>
            <el-button size="small" type="danger" @click="showRefundDialog(row)" v-if="row.status === 'PAID'">退款</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="page" v-model:page-size="size"
          :total="total" layout="total,prev,pager,next" @current-change="fetchList" />
      </div>
    </el-card>

    <el-dialog v-model="settleVisible" title="费用结算" width="400px">
      <el-form :model="settleForm">
        <el-form-item label="总金额"><span>¥{{ settleForm.totalAmount }}</span></el-form-item>
        <el-form-item label="支付金额"><el-input-number v-model="settleForm.amount" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="医保金额"><el-input-number v-model="settleForm.insuranceAmount" :min="0" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="settleVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSettle">确认结算</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="insuranceVisible" title="保险索赔" width="400px">
      <el-form :model="insuranceForm">
        <el-form-item label="索赔金额"><el-input-number v-model="insuranceForm.claimAmount" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="理赔材料"><el-input v-model="insuranceForm.materials" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="insuranceVisible = false">取消</el-button>
        <el-button type="primary" @click="handleInsurance">提交索赔</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="refundVisible" title="退款处理" width="400px">
      <el-form :model="refundForm">
        <el-form-item label="退款金额"><el-input-number v-model="refundForm.refundAmount" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="退款原因"><el-input v-model="refundForm.reason" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRefund">确认退款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { listBills, generateBill, settleBill, refundBill } from '../api/bill'
import { submitClaim } from '../api/insurance'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const searchStatus = ref('')
const generatePatientId = ref('')

const fetchList = async () => {
  loading.value = true
  try {
    const res = await listBills({ page: page.value, size: size.value, status: searchStatus.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}
fetchList()

const handleGenerate = async () => {
  if (!generatePatientId.value) { ElMessage.warning('请输入患者ID'); return }
  try {
    await generateBill(generatePatientId.value)
    ElMessage.success('账单生成成功')
    fetchList()
  } catch (e) { /* handled */ }
}

const settleVisible = ref(false)
const settleForm = reactive({ billId: null, totalAmount: 0, amount: 0, insuranceAmount: 0 })
const showSettleDialog = (row) => {
  settleForm.billId = row.billId
  settleForm.totalAmount = row.totalAmount
  settleForm.amount = row.totalAmount
  settleForm.insuranceAmount = 0
  settleVisible.value = true
}
const handleSettle = async () => {
  try {
    await settleBill(settleForm.billId, { amount: settleForm.amount, payMethod: 'CASH', insuranceAmount: settleForm.insuranceAmount })
    ElMessage.success('结算成功')
    settleVisible.value = false
    fetchList()
  } catch (e) { /* handled */ }
}

const insuranceVisible = ref(false)
const insuranceForm = reactive({ billId: null, claimAmount: 0, materials: '' })
const showInsuranceDialog = (row) => {
  insuranceForm.billId = row.billId
  insuranceForm.claimAmount = row.insuranceAmount || row.totalAmount
  insuranceVisible.value = true
}
const handleInsurance = async () => {
  try {
    await submitClaim({ billId: insuranceForm.billId, claimAmount: insuranceForm.claimAmount, materials: insuranceForm.materials })
    ElMessage.success('保险索赔已提交')
    insuranceVisible.value = false
    fetchList()
  } catch (e) { /* handled */ }
}

const refundVisible = ref(false)
const refundForm = reactive({ billId: null, refundAmount: 0, reason: '' })
const showRefundDialog = (row) => {
  refundForm.billId = row.billId
  refundForm.refundAmount = 0
  refundForm.reason = ''
  refundVisible.value = true
}
const handleRefund = async () => {
  try {
    await refundBill(refundForm.billId, { refundAmount: refundForm.refundAmount, reason: refundForm.reason })
    ElMessage.success('退款成功')
    refundVisible.value = false
    fetchList()
  } catch (e) { /* handled */ }
}
</script>
