<template>
  <div>
    <el-card>
      <div style="margin-bottom:16px">
        <el-select v-model="roleFilter" placeholder="按角色筛选" style="width:150px" clearable @change="fetchList">
          <el-option label="接待人员" value="RECEPTIONIST" />
          <el-option label="医生" value="DOCTOR" />
          <el-option label="护士" value="NURSE" />
          <el-option label="药师" value="PHARMACIST" />
          <el-option label="财务人员" value="FINANCE" />
          <el-option label="管理员" value="ADMIN" />
          <el-option label="管理者" value="MANAGER" />
        </el-select>
        <el-button type="primary" style="margin-left:10px" @click="fetchList">查询</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="userId" label="用户ID" width="120" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="department" label="科室" width="120" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{row}">
            <el-tag>{{ roleMap[row.role] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : row.status === 'LOCKED' ? 'warning' : 'danger'">
              {{ row.status === 'ACTIVE' ? '正常' : row.status === 'LOCKED' ? '锁定' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{row}">
            <el-button size="small" type="warning" @click="handleStatus(row, 'LOCKED')" v-if="row.status === 'ACTIVE'">锁定</el-button>
            <el-button size="small" type="success" @click="handleStatus(row, 'ACTIVE')" v-if="row.status !== 'ACTIVE'">启用</el-button>
            <el-button size="small" type="danger" @click="handleStatus(row, 'DISABLED')" v-if="row.status !== 'DISABLED'">禁用</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="page" v-model:page-size="size"
          :total="total" layout="total,prev,pager,next" @current-change="fetchList" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listUsersByRole, updateUserStatus } from '../api/user'

const roleMap = {
  RECEPTIONIST: '接待人员', DOCTOR: '医生', NURSE: '护士',
  PHARMACIST: '药师', FINANCE: '财务人员', ADMIN: '管理员', MANAGER: '管理者'
}

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const roleFilter = ref('')

const fetchList = async () => {
  loading.value = true
  try {
    const res = await listUsersByRole(roleFilter.value || 'ALL', { page: page.value, size: size.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}
fetchList()

const handleStatus = async (row, status) => {
  try {
    await updateUserStatus(row.userId, { status })
    ElMessage.success('状态更新成功')
    fetchList()
  } catch (e) { /* handled */ }
}
</script>
