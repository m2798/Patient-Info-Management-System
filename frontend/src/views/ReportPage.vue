<template>
  <div>
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <el-tab-pane label="入院出院统计" name="admission">
        <el-card>
          <div style="margin-bottom:16px">
            <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" />
            <el-button type="primary" style="margin-left:10px" @click="loadAdmission">查询</el-button>
          </div>
          <el-row :gutter="20">
            <el-col :span="8" v-for="item in admissionCards" :key="item.label">
              <el-statistic :title="item.label" :value="item.value" />
            </el-col>
          </el-row>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="药物库存统计" name="inventory">
        <el-card>
          <div style="margin-bottom:16px">
            <el-select v-model="invCategory" placeholder="药品类别" clearable style="width:150px" @change="loadInventory">
              <el-option label="抗生素" value="抗生素" />
              <el-option label="解热镇痛" value="解热镇痛" />
              <el-option label="止咳化痰" value="止咳化痰" />
            </el-select>
            <el-button type="primary" style="margin-left:10px" @click="loadInventory">查询</el-button>
          </div>
          <el-row :gutter="20">
            <el-col :span="6"><el-statistic title="药品种类" :value="invData.totalDrugs || 0" /></el-col>
            <el-col :span="6"><el-statistic title="总库存量" :value="invData.totalStock || 0" /></el-col>
            <el-col :span="6"><el-statistic title="库存总价值" :value="'¥' + (invData.totalStockValue || 0)" /></el-col>
            <el-col :span="6"><el-statistic title="预警药品数" :value="invData.alertCount || 0" value-style="color:#F56C6C" /></el-col>
          </el-row>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="财务统计" name="finance">
        <el-card>
          <div style="margin-bottom:16px">
            <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" />
            <el-button type="primary" style="margin-left:10px" @click="loadFinance">查询</el-button>
          </div>
          <el-row :gutter="20">
            <el-col :span="6"><el-statistic title="总收入" :value="'¥' + (finData.totalIncome || 0)" /></el-col>
            <el-col :span="6"><el-statistic title="医保金额" :value="'¥' + (finData.insuranceAmount || 0)" /></el-col>
            <el-col :span="6"><el-statistic title="自付金额" :value="'¥' + (finData.selfPayAmount || 0)" /></el-col>
            <el-col :span="6"><el-statistic title="账单数" :value="finData.billCount || 0" /></el-col>
          </el-row>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="就诊统计" name="visit">
        <el-card>
          <div style="margin-bottom:16px">
            <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" />
            <el-button type="primary" style="margin-left:10px" @click="loadVisit">查询</el-button>
          </div>
          <el-row :gutter="20">
            <el-col :span="8"><el-statistic title="就诊次数" :value="visitData.visitCount || 0" /></el-col>
            <el-col :span="8"><el-statistic title="就诊人数" :value="visitData.patientCount || 0" /></el-col>
            <el-col :span="8"><el-statistic title="统计周期" :value="visitData.period || '-'" /></el-col>
          </el-row>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { admissionReport, inventoryReport, financeReport, visitReport } from '../api/report'

const activeTab = ref('admission')
const dateRange = ref([])
const invCategory = ref('')

const admissionCards = ref([{ label: '入院人数', value: 0 }, { label: '出院人数', value: 0 }, { label: '在院人数', value: 0 }])
const invData = reactive({})
const finData = reactive({})
const visitData = reactive({})

const loadAdmission = async () => {
  try {
    const [startDate, endDate] = dateRange.value || []
    const res = await admissionReport({ startDate, endDate })
    admissionCards.value = [
      { label: '入院人数', value: res.data.admissionCount || 0 },
      { label: '出院人数', value: res.data.dischargeCount || 0 },
      { label: '在院人数', value: res.data.hospitalizedCount || 0 }
    ]
  } catch (e) { /* handled */ }
}
const loadInventory = async () => {
  try {
    const res = await inventoryReport({ category: invCategory.value })
    Object.assign(invData, res.data)
  } catch (e) { /* handled */ }
}
const loadFinance = async () => {
  try {
    const [startDate, endDate] = dateRange.value || []
    const res = await financeReport({ startDate, endDate })
    Object.assign(finData, res.data)
  } catch (e) { /* handled */ }
}
const loadVisit = async () => {
  try {
    const [startDate, endDate] = dateRange.value || []
    const res = await visitReport({ startDate, endDate })
    Object.assign(visitData, res.data)
  } catch (e) { /* handled */ }
}

const handleTabClick = (tab) => {
  if (tab.paneName === 'admission') loadAdmission()
  else if (tab.paneName === 'inventory') loadInventory()
  else if (tab.paneName === 'finance') loadFinance()
  else if (tab.paneName === 'visit') loadVisit()
}
loadAdmission()
</script>
