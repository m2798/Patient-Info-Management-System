<template>
  <div>
    <el-card>
      <div style="display:flex;justify-content:space-between;margin-bottom:16px">
        <div>
          <el-input v-model="searchName" placeholder="搜索患者姓名" style="width:200px" clearable @clear="fetchList" @keyup.enter="fetchList" />
          <el-select v-model="searchStatus" placeholder="患者状态" style="width:150px;margin-left:10px" clearable @change="fetchList">
            <el-option label="门诊" value="OUTPATIENT" />
            <el-option label="住院" value="HOSPITALIZED" />
            <el-option label="已出院" value="DISCHARGED" />
          </el-select>
          <el-button type="primary" style="margin-left:10px" @click="fetchList">查询</el-button>
        </div>
        <el-button type="primary" @click="showDialog()" v-if="isReceptionist">
          <el-icon><Plus /></el-icon> 新建档案
        </el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="patientId" label="患者ID" width="150" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="60">
          <template #default="{row}">{{ row.gender === 'M' ? '男' : row.gender === 'F' ? '女' : '其他' }}</template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="row.status === 'HOSPITALIZED' ? 'danger' : row.status === 'DISCHARGED' ? 'info' : 'success'">
              {{ row.status === 'OUTPATIENT' ? '门诊' : row.status === 'HOSPITALIZED' ? '住院' : '已出院' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" min-width="200" fixed="right">
          <template #default="{row}">
            <el-button size="small" type="primary" @click="showDetail(row)">详情</el-button>
            <el-button size="small" type="warning" @click="showDialog(row)" v-if="isReceptionist || isDoctor">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)" v-if="isAdmin">注销</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;text-align:right">
        <el-pagination
          v-model:current-page="page" v-model:page-size="size"
          :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next"
          @size-change="fetchList" @current-change="fetchList"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑患者档案' : '新建患者档案'" width="600px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="form.gender" style="width:100%">
                <el-option label="男" value="M" /><el-option label="女" value="F" /><el-option label="其他" value="O" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard"><el-input v-model="form.idCard" :disabled="isEdit" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker v-model="form.birthDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="电话" prop="phone"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="地址" prop="address"><el-input v-model="form.address" /></el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="紧急联系人"><el-input v-model="form.emergencyContact" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急联系电话"><el-input v-model="form.emergencyPhone" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="既往病史"><el-input v-model="form.medicalHistory" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="患者详情" width="600px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="患者ID">{{ detail.patientId }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ detail.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ detail.gender === 'M' ? '男' : detail.gender === 'F' ? '女' : '其他' }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ detail.birthDate }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ detail.idCard }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人">{{ detail.emergencyContact }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系电话">{{ detail.emergencyPhone }}</el-descriptions-item>
        <el-descriptions-item label="既往病史" :span="2">{{ detail.medicalHistory }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detail.status === 'HOSPITALIZED' ? 'danger' : 'success'">{{ detail.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'
import { listPatients, createPatient, updatePatient, getPatient, deletePatient } from '../api/patient'

const userStore = useUserStore()
const isReceptionist = userStore.isReceptionist || userStore.isAdmin
const isDoctor = userStore.isDoctor
const isAdmin = userStore.isAdmin

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const searchName = ref('')
const searchStatus = ref('')

const fetchList = async () => {
  loading.value = true
  try {
    const res = await listPatients({ page: page.value, size: size.value, name: searchName.value, status: searchStatus.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}
fetchList()

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitting = ref(false)
const form = reactive({
  patientId: '', name: '', gender: 'M', birthDate: '', idCard: '',
  phone: '', address: '', emergencyContact: '', emergencyPhone: '', medicalHistory: ''
})
const rules = {
  name: [{ required: true, message: '请输入姓名' }],
  gender: [{ required: true, message: '请选择性别' }],
  idCard: [{ required: true, message: '请输入身份证号' }]
}

const showDialog = (row) => {
  if (row) {
    isEdit.value = true
    Object.assign(form, row)
  } else {
    isEdit.value = false
    resetForm()
  }
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(form, { patientId: '', name: '', gender: 'M', birthDate: '', idCard: '',
    phone: '', address: '', emergencyContact: '', emergencyPhone: '', medicalHistory: '' })
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePatient(form.patientId, form)
      ElMessage.success('更新成功')
    } else {
      await createPatient(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchList()
  } catch (e) { /* handled */ }
  finally { submitting.value = false }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认注销该患者档案？', '提示', { type: 'warning' })
  try {
    await deletePatient(row.patientId)
    ElMessage.success('已注销')
    fetchList()
  } catch (e) { /* handled */ }
}

const detailVisible = ref(false)
const detail = ref(null)
const showDetail = async (row) => {
  try {
    const res = await getPatient(row.patientId)
    detail.value = res.data
    detailVisible.value = true
  } catch (e) { /* handled */ }
}
</script>
