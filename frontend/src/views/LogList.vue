<template>
  <div>
    <el-card>
      <div style="margin-bottom:16px">
        <el-input v-model="searchUserId" placeholder="用户ID" style="width:150px" clearable />
        <el-date-picker v-model="timeRange" type="datetimerange" start-placeholder="开始时间" end-placeholder="结束时间"
          style="margin-left:10px" value-format="YYYY-MM-DD HH:mm:ss" />
        <el-button type="primary" style="margin-left:10px" @click="fetchList">查询</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="logId" label="日志ID" width="100" />
        <el-table-column prop="userId" label="用户ID" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="120">
          <template #default="{row}">
            <el-tag :type="row.operationType === 'LOGIN' ? 'success' : row.operationType === 'DELETE' ? 'danger' : 'info'" size="small">
              {{ row.operationType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetTable" label="目标表" width="120" />
        <el-table-column prop="targetId" label="目标ID" width="120" />
        <el-table-column prop="ipAddress" label="IP地址" width="140" />
        <el-table-column prop="createTime" label="操作时间" width="180" />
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
import { queryLogs } from '../api/log'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const searchUserId = ref('')
const timeRange = ref([])

const fetchList = async () => {
  loading.value = true
  try {
    const [startTime, endTime] = timeRange.value || []
    const res = await queryLogs({ page: page.value, size: size.value, userId: searchUserId.value, startTime, endTime })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}
fetchList()
</script>
