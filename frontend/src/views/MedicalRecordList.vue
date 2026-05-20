<template>
  <div>
    <el-card>
      <div style="display:flex;justify-content:space-between;margin-bottom:16px">
        <div>
          <el-input v-model="searchPatientId" placeholder="输入患者ID" style="width:200px" @keyup.enter="fetchList" />
          <el-button type="primary" style="margin-left:10px" @click="fetchList">查询</el-button>
        </div>
        <el-button type="primary" @click="showCreateDialog" v-if="isDoctor">
          <el-icon><Plus /></el-icon> 新建医疗记录
        </el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="recordId" label="记录ID" width="100" />
        <el-table-column prop="patientId" label="患者ID" width="150" />
        <el-table-column prop="doctorId" label="医生ID" width="120" />
        <el-table-column prop="visitDate" label="就诊时间" width="180" />
        <el-table-column prop="chiefComplaint" label="主诉" min-width="200" show-overflow-tooltip />
        <el-table-column prop="diagnosis" label="诊断结果" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{row}">
            <el-button size="small" type="primary" @click="showDetail(row)">详情</el-button>
            <el-button size="small" type="warning" @click="showEditDialog(row)" v-if="isDoctor">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)" v-if="isAdmin">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="page" v-model:page-size="size"
          :total="total" layout="total,prev,pager,next" @current-change="fetchList" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑医疗记录' : '新建医疗记录'" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="患者ID" prop="patientId"><el-input v-model="form.patientId" :disabled="isEdit" /></el-form-item>
        <el-form-item label="就诊时间" prop="visitDate">
          <el-date-picker v-model="form.visitDate" type="datetime" style="width:100%" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="主诉"><el-input v-model="form.chiefComplaint" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="生命体征"><el-input v-model="form.vitalSigns" placeholder="如: 血压120/80, 心率72" /></el-form-item>
        <el-form-item label="诊断结果"><el-input v-model="form.diagnosis" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="治疗方案"><el-input v-model="form.treatmentPlan" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="医疗记录详情" width="700px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="记录ID">{{ detail.recordId }}</el-descriptions-item>
        <el-descriptions-item label="患者ID">{{ detail.patientId }}</el-descriptions-item>
        <el-descriptions-item label="医生ID">{{ detail.doctorId }}</el-descriptions-item>
        <el-descriptions-item label="就诊时间">{{ detail.visitDate }}</el-descriptions-item>
        <el-descriptions-item label="生命体征" :span="2">{{ detail.vitalSigns }}</el-descriptions-item>
        <el-descriptions-item label="主诉" :span="2">{{ detail.chiefComplaint }}</el-descriptions-item>
        <el-descriptions-item label="诊断结果" :span="2">{{ detail.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="治疗方案" :span="2">{{ detail.treatmentPlan }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'
import { createMedicalRecord, updateMedicalRecord, getMedicalRecord, getPatientRecords, deleteMedicalRecord } from '../api/medicalRecord'

const userStore = useUserStore()
const isDoctor = userStore.isDoctor
const isAdmin = userStore.isAdmin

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
    const res = await getPatientRecords(searchPatientId.value, { page: page.value, size: size.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitting = ref(false)
const form = reactive({ recordId: null, patientId: '', visitDate: '', chiefComplaint: '', diagnosis: '', treatmentPlan: '', vitalSigns: '' })
const rules = { patientId: [{ required: true, message: '请输入患者ID' }] }

const showCreateDialog = () => { isEdit.value = false; resetForm(); dialogVisible.value = true }
const showEditDialog = (row) => { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }
const resetForm = () => Object.assign(form, { recordId: null, patientId: '', visitDate: '', chiefComplaint: '', diagnosis: '', treatmentPlan: '', vitalSigns: '' })

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateMedicalRecord(form.recordId, form)
      ElMessage.success('更新成功')
    } else {
      await createMedicalRecord(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    if (searchPatientId.value) fetchList()
  } catch (e) { /* handled */ }
  finally { submitting.value = false }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该医疗记录？', '提示', { type: 'warning' })
  try {
    await deleteMedicalRecord(row.recordId)
    ElMessage.success('已删除')
    fetchList()
  } catch (e) { /* handled */ }
}

const detailVisible = ref(false)
const detail = ref(null)
const showDetail = async (row) => {
  try {
    const res = await getMedicalRecord(row.recordId)
    detail.value = res.data
    detailVisible.value = true
  } catch (e) { /* handled */ }
}
</script>
