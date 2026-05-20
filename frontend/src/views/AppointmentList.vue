<template>
  <div>
    <el-card>
      <div style="display:flex;justify-content:space-between;margin-bottom:16px">
        <div>
          <el-date-picker v-model="searchDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" @change="fetchList" />
          <el-button type="primary" style="margin-left:10px" @click="fetchList">查询</el-button>
        </div>
        <el-button type="primary" @click="showCreateDialog" v-if="isReceptionist">
          <el-icon><Plus /></el-icon> 新建预约
        </el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="appointId" label="预约ID" width="100" />
        <el-table-column prop="patientId" label="患者ID" width="150" />
        <el-table-column prop="doctorId" label="医生ID" width="120" />
        <el-table-column prop="scheduleDate" label="预约日期" width="120" />
        <el-table-column prop="timeSlot" label="时段" width="140" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="row.status === 'CONFIRMED' ? 'success' : row.status === 'CANCELLED' ? 'danger' : 'info'">
              {{ row.status === 'PENDING' ? '待确认' : row.status === 'CONFIRMED' ? '已确认' : row.status === 'CANCELLED' ? '已取消' : '已完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{row}">
            <el-button size="small" type="warning" @click="showAdjustDialog(row)" v-if="row.status === 'CONFIRMED' && (isDoctor || isAdmin)">调整</el-button>
            <el-button size="small" type="danger" @click="handleCancel(row)" v-if="row.status === 'CONFIRMED'">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="page" v-model:page-size="size"
          :total="total" layout="total,prev,pager,next" @current-change="fetchList" />
      </div>
    </el-card>

    <el-dialog v-model="createVisible" title="新建预约" width="500px" @close="resetCreateForm">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="createForm.patientId" /></el-form-item>
        <el-form-item label="医生ID" prop="doctorId"><el-input v-model="createForm.doctorId" /></el-form-item>
        <el-form-item label="预约日期" prop="scheduleDate">
          <el-date-picker v-model="createForm.scheduleDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="时段" prop="timeSlot">
          <el-select v-model="createForm.timeSlot" style="width:100%">
            <el-option v-for="slot in timeSlots" :key="slot" :label="slot" :value="slot" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="createForm.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="submitting">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="adjustVisible" title="调整预约" width="500px">
      <el-form :model="adjustForm" label-width="100px">
        <el-form-item label="医生ID"><el-input v-model="adjustForm.doctorId" /></el-form-item>
        <el-form-item label="预约日期">
          <el-date-picker v-model="adjustForm.scheduleDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="时段">
          <el-select v-model="adjustForm.timeSlot" style="width:100%">
            <el-option v-for="slot in timeSlots" :key="slot" :label="slot" :value="slot" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdjust" :loading="submitting">确认调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'
import { createAppointment, adjustAppointment, cancelAppointment, getPatientAppointments } from '../api/appointment'

const userStore = useUserStore()
const isReceptionist = userStore.isReceptionist || userStore.isAdmin
const isDoctor = userStore.isDoctor
const isAdmin = userStore.isAdmin

const timeSlots = ['08:00-08:30', '08:30-09:00', '09:00-09:30', '09:30-10:00', '10:00-10:30', '10:30-11:00',
  '11:00-11:30', '14:00-14:30', '14:30-15:00', '15:00-15:30', '15:30-16:00', '16:00-16:30']

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const searchDate = ref('')
const searchPatientId = ref('')

const fetchList = async () => {
  loading.value = true
  try {
    // In a real scenario, we'd need a list-all endpoint. Using patient-based for now.
    const res = await getPatientAppointments(searchPatientId.value || 'P0001', { page: page.value, size: size.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    tableData.value = []
    total.value = 0
  } finally { loading.value = false }
}

const createVisible = ref(false)
const createFormRef = ref(null)
const submitting = ref(false)
const createForm = reactive({ patientId: '', doctorId: '', scheduleDate: '', timeSlot: '', remark: '' })
const createRules = {
  patientId: [{ required: true, message: '请输入患者ID' }],
  doctorId: [{ required: true, message: '请输入医生ID' }],
  scheduleDate: [{ required: true, message: '请选择日期' }],
  timeSlot: [{ required: true, message: '请选择时段' }]
}

const showCreateDialog = () => { createVisible.value = true }
const resetCreateForm = () => Object.assign(createForm, { patientId: '', doctorId: '', scheduleDate: '', timeSlot: '', remark: '' })

const handleCreate = async () => {
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createAppointment(createForm)
    ElMessage.success('预约创建成功')
    createVisible.value = false
    fetchList()
  } catch (e) { /* handled */ }
  finally { submitting.value = false }
}

const adjustVisible = ref(false)
const adjustForm = reactive({ appointId: null, doctorId: '', scheduleDate: '', timeSlot: '' })
const showAdjustDialog = (row) => {
  adjustForm.appointId = row.appointId
  adjustForm.doctorId = row.doctorId
  adjustForm.scheduleDate = row.scheduleDate
  adjustForm.timeSlot = row.timeSlot
  adjustVisible.value = true
}

const handleAdjust = async () => {
  submitting.value = true
  try {
    await adjustAppointment(adjustForm.appointId, adjustForm)
    ElMessage.success('预约调整成功')
    adjustVisible.value = false
    fetchList()
  } catch (e) { /* handled */ }
  finally { submitting.value = false }
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm('确认取消该预约？', '提示', { type: 'warning' })
  try {
    await cancelAppointment(row.appointId, { reason: '用户取消' })
    ElMessage.success('预约已取消')
    fetchList()
  } catch (e) { /* handled */ }
}
</script>
