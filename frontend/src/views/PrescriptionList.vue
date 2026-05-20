<template>
  <div>
    <el-card>
      <div style="display:flex;justify-content:space-between;margin-bottom:16px">
        <div>
          <el-input v-model="searchPatientId" placeholder="输入患者ID" style="width:200px" @keyup.enter="fetchList" />
          <el-button type="primary" style="margin-left:10px" @click="fetchList">查询</el-button>
        </div>
        <el-button type="primary" @click="showCreateDialog" v-if="isDoctor">
          <el-icon><Plus /></el-icon> 开具处方
        </el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="prescId" label="处方ID" width="100" />
        <el-table-column prop="patientId" label="患者ID" width="150" />
        <el-table-column prop="doctorId" label="医生ID" width="120" />
        <el-table-column prop="prescDate" label="开方日期" width="180" />
        <el-table-column prop="totalAmount" label="总金额" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="row.status === 'PRESCRIBED' ? 'warning' : row.status === 'CHECKED' ? 'success' : row.status === 'EXECUTED' ? 'primary' : 'info'">
              {{ { PRESCRIBED: '已开具', CHECKED: '已核对', EXECUTED: '已执行', CANCELLED: '已作废' }[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{row}">
            <el-button size="small" type="primary" @click="showDetail(row)">详情</el-button>
            <el-button size="small" type="success" @click="handleCheck(row, 'CHECKED')" v-if="row.status === 'PRESCRIBED' && isPharmacist">核对通过</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="page" v-model:page-size="size"
          :total="total" layout="total,prev,pager,next" @current-change="fetchList" />
      </div>
    </el-card>

    <el-dialog v-model="createVisible" title="开具处方" width="700px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="病历ID" prop="recordId"><el-input v-model="createForm.recordId" /></el-form-item>
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="createForm.patientId" /></el-form-item>
        <el-divider>药品列表</el-divider>
        <div v-for="(drug, idx) in createForm.drugList" :key="idx" style="margin-bottom:10px">
          <el-row :gutter="10">
            <el-col :span="6"><el-input v-model="drug.drugId" placeholder="药品ID" /></el-col>
            <el-col :span="4"><el-input v-model="drug.dosage" placeholder="用量" /></el-col>
            <el-col :span="4"><el-input v-model="drug.frequency" placeholder="频次" /></el-col>
            <el-col :span="4"><el-input-number v-model="drug.duration" placeholder="天数" :min="1" style="width:100%" /></el-col>
            <el-col :span="4"><el-input-number v-model="drug.quantity" placeholder="数量" :min="1" style="width:100%" /></el-col>
            <el-col :span="2"><el-button type="danger" @click="createForm.drugList.splice(idx,1)" circle size="small"><el-icon><Delete /></el-icon></el-button></el-col>
          </el-row>
        </div>
        <el-button type="primary" plain @click="createForm.drugList.push({drugId:'', dosage:'', frequency:'', duration:1, quantity:1})">
          + 添加药品
        </el-button>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="submitting">确认开具</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'
import { createPrescription, checkPrescription, getPrescription, getPatientPrescriptions } from '../api/prescription'

const userStore = useUserStore()
const isDoctor = userStore.isDoctor
const isPharmacist = userStore.isPharmacist || userStore.isAdmin

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchPatientId = ref('')

const fetchList = async () => {
  if (!searchPatientId.value) return
  loading.value = true
  try {
    const res = await getPatientPrescriptions(searchPatientId.value, { page: page.value, size: size.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}

const createVisible = ref(false)
const createFormRef = ref(null)
const submitting = ref(false)
const createForm = reactive({ recordId: '', patientId: '', drugList: [{ drugId: '', dosage: '', frequency: '', duration: 1, quantity: 1 }] })
const createRules = {
  recordId: [{ required: true, message: '请输入病历ID' }],
  patientId: [{ required: true, message: '请输入患者ID' }]
}

const showCreateDialog = () => {
  createForm.recordId = ''
  createForm.patientId = ''
  createForm.drugList = [{ drugId: '', dosage: '', frequency: '', duration: 1, quantity: 1 }]
  createVisible.value = true
}

const handleCreate = async () => {
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createPrescription(createForm)
    ElMessage.success('处方开具成功')
    createVisible.value = false
    if (searchPatientId.value) fetchList()
  } catch (e) { /* handled */ }
  finally { submitting.value = false }
}

const handleCheck = async (row, status) => {
  try {
    await checkPrescription(row.prescId, { status, userId: userStore.userId })
    ElMessage.success('核对完成')
    fetchList()
  } catch (e) { /* handled */ }
}

const showDetail = async (row) => {
  try {
    const res = await getPrescription(row.prescId)
    ElMessage.info(`处方ID: ${res.data.prescId}, 总金额: ${res.data.totalAmount}, 状态: ${res.data.status}`)
  } catch (e) { /* handled */ }
}
</script>
