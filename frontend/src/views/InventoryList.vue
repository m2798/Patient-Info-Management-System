<template>
  <div>
    <el-card>
      <div style="display:flex;justify-content:space-between;margin-bottom:16px">
        <div>
          <el-input v-model="searchKeyword" placeholder="搜索药品名称" style="width:200px" clearable @clear="fetchList" />
          <el-select v-model="searchCategory" placeholder="药品类别" style="width:150px;margin-left:10px" clearable @change="fetchList">
            <el-option label="抗生素" value="抗生素" />
            <el-option label="解热镇痛" value="解热镇痛" />
            <el-option label="止咳化痰" value="止咳化痰" />
            <el-option label="输液" value="输液" />
            <el-option label="心血管" value="心血管" />
          </el-select>
          <el-button type="primary" style="margin-left:10px" @click="fetchList">查询</el-button>
        </div>
        <div>
          <el-button type="danger" @click="fetchAlerts">库存预警</el-button>
          <el-button type="warning" @click="showCheckDialog">库存盘点</el-button>
        </div>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="drugId" label="药品ID" width="100" />
        <el-table-column prop="drugName" label="药品名称" width="180" />
        <el-table-column prop="category" label="类别" width="100" />
        <el-table-column prop="specification" label="规格" width="150" />
        <el-table-column prop="unit" label="单位" width="60" />
        <el-table-column prop="stockQty" label="库存数量" width="100">
          <template #default="{row}">
            <span :style="{ color: row.stockQty <= row.threshold ? '#F56C6C' : '' }">
              {{ row.stockQty }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="预警值" width="80" />
        <el-table-column prop="unitPrice" label="单价" width="80" />
        <el-table-column prop="location" label="库位" width="100" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
      </el-table>

      <div style="margin-top:16px;text-align:right">
        <el-pagination v-model:current-page="page" v-model:page-size="size"
          :total="total" layout="total,sizes,prev,pager,next" @size-change="fetchList" @current-change="fetchList" />
      </div>
    </el-card>

    <el-dialog v-model="checkVisible" title="库存盘点" width="400px">
      <el-form :model="checkForm">
        <el-form-item label="药品ID"><el-input v-model="checkForm.drugId" /></el-form-item>
        <el-form-item label="实际库存"><el-input-number v-model="checkForm.actualStock" :min="0" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCheck">确认盘</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { listInventory, checkInventory, getAlerts } from '../api/inventory'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const searchKeyword = ref('')
const searchCategory = ref('')

const fetchList = async () => {
  loading.value = true
  try {
    const res = await listInventory({ page: page.value, size: size.value, keyword: searchKeyword.value, category: searchCategory.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}
fetchList()

const fetchAlerts = async () => {
  try {
    const res = await getAlerts({ page: 1, size: 50 })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
    if (tableData.value.length === 0) ElMessage.success('暂无库存预警')
  } catch (e) { /* handled */ }
}

const checkVisible = ref(false)
const checkForm = reactive({ drugId: '', actualStock: 0 })
const showCheckDialog = () => { checkVisible.value = true }

const handleCheck = async () => {
  try {
    await checkInventory({ drugId: checkForm.drugId, actualStock: checkForm.actualStock })
    ElMessage.success('盘点完成')
    checkVisible.value = false
    fetchList()
  } catch (e) { /* handled */ }
}
</script>
