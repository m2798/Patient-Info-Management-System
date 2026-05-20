<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in cards" :key="card.title">
        <el-card :body-style="{ padding: '20px' }">
          <div style="display:flex;align-items:center;justify-content:space-between">
            <div>
              <p style="color:#909399;font-size:14px">{{ card.title }}</p>
              <h2 style="margin:10px 0;font-size:28px">{{ card.value }}</h2>
            </div>
            <el-icon :size="40" :color="card.color"><component :is="card.icon" /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px" v-if="userStore.isAdmin || userStore.isManager">
      <el-col :span="12">
        <el-card>
          <template #header>入院出院统计</template>
          <div ref="admissionChart" style="height:300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>药物库存概览</template>
          <div ref="inventoryChart" style="height:300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="24">
        <el-card>
          <template #header>快捷操作</template>
          <el-space wrap>
            <el-button type="primary" @click="$router.push('/patients')">患者档案管理</el-button>
            <el-button type="success" @click="$router.push('/appointments')" v-if="userStore.isReceptionist || userStore.isDoctor">预约管理</el-button>
            <el-button type="warning" @click="$router.push('/medical-records')" v-if="userStore.isDoctor">医疗记录</el-button>
            <el-button type="info" @click="$router.push('/inventory')" v-if="userStore.isPharmacist">库存管理</el-button>
            <el-button type="danger" @click="$router.push('/bills')" v-if="userStore.isFinance">财务管理</el-button>
            <el-button @click="$router.push('/reports')" v-if="userStore.isAdmin || userStore.isManager">统计报表</el-button>
          </el-space>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import * as echarts from 'echarts'
import { admissionReport, inventoryReport } from '../api/report'

const userStore = useUserStore()
const admissionChart = ref(null)
const inventoryChart = ref(null)

const cards = ref([
  { title: '今日预约', value: 0, icon: 'Calendar', color: '#409EFF' },
  { title: '在院患者', value: 0, icon: 'UserFilled', color: '#67C23A' },
  { title: '待处理处方', value: 0, icon: 'Notebook', color: '#E6A23C' },
  { title: '待结算账单', value: 0, icon: 'Money', color: '#F56C6C' }
])

onMounted(async () => {
  try {
    const res = await admissionReport()
    cards.value[0].value = res.data.admissionCount || 0
    cards.value[1].value = res.data.hospitalizedCount || 0
  } catch (e) { /* ignore */ }

  if (userStore.isAdmin || userStore.isManager) {
    setTimeout(() => {
      if (admissionChart.value) {
        const chart = echarts.init(admissionChart.value)
        chart.setOption({
          tooltip: { trigger: 'axis' },
          xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
          yAxis: { type: 'value' },
          series: [
            { name: '入院', type: 'bar', data: [12, 15, 18, 14, 20, 8, 5], itemStyle: { color: '#409EFF' } },
            { name: '出院', type: 'bar', data: [10, 13, 16, 12, 18, 6, 4], itemStyle: { color: '#67C23A' } }
          ]
        })
      }
      if (inventoryChart.value) {
        const chart = echarts.init(inventoryChart.value)
        chart.setOption({
          tooltip: { trigger: 'item' },
          series: [{
            type: 'pie', radius: ['40%', '70%'],
            data: [
              { value: 500, name: '抗生素' },
              { value: 300, name: '解热镇痛' },
              { value: 200, name: '止咳化痰' },
              { value: 1000, name: '输液' },
              { value: 400, name: '心血管' }
            ]
          }]
        })
      }
    }, 100)
  }
})
</script>
