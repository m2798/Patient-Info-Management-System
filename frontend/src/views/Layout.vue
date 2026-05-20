<template>
  <el-container style="height:100vh">
    <el-aside width="220px" style="background:#304156">
      <div class="logo">
        <h3>患者管理系统</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
        :collapse="false"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>工作台</span>
        </el-menu-item>

        <template v-if="canAccess(['RECEPTIONIST', 'DOCTOR', 'ADMIN', 'NURSE'])">
          <el-menu-item index="/patients">
            <el-icon><User /></el-icon>
            <span>患者档案</span>
          </el-menu-item>
        </template>

        <template v-if="canAccess(['RECEPTIONIST', 'DOCTOR', 'NURSE', 'ADMIN'])">
          <el-menu-item index="/appointments">
            <el-icon><Calendar /></el-icon>
            <span>预约调度</span>
          </el-menu-item>
        </template>

        <template v-if="canAccess(['DOCTOR', 'NURSE', 'ADMIN'])">
          <el-menu-item index="/medical-records">
            <el-icon><Document /></el-icon>
            <span>医疗记录</span>
          </el-menu-item>
        </template>

        <template v-if="canAccess(['DOCTOR', 'PHARMACIST', 'NURSE', 'ADMIN'])">
          <el-menu-item index="/prescriptions">
            <el-icon><Notebook /></el-icon>
            <span>药物管理</span>
          </el-menu-item>
        </template>

        <template v-if="canAccess(['PHARMACIST', 'ADMIN'])">
          <el-menu-item index="/inventory">
            <el-icon><Box /></el-icon>
            <span>库存管理</span>
          </el-menu-item>
        </template>

        <template v-if="canAccess(['FINANCE', 'ADMIN'])">
          <el-menu-item index="/bills">
            <el-icon><Money /></el-icon>
            <span>财务管理</span>
          </el-menu-item>
        </template>

        <template v-if="canAccess(['ADMIN', 'MANAGER'])">
          <el-menu-item index="/reports">
            <el-icon><DataAnalysis /></el-icon>
            <span>统计报表</span>
          </el-menu-item>
        </template>

        <template v-if="canAccess(['ADMIN'])">
          <el-menu-item index="/users">
            <el-icon><Setting /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/logs">
            <el-icon><Files /></el-icon>
            <span>操作日志</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="background:#fff;border-bottom:1px solid #dcdfe6;display:flex;align-items:center;justify-content:space-between;padding:0 20px">
        <span style="font-size:16px;font-weight:bold">{{ currentTitle }}</span>
        <div>
          <el-dropdown @command="handleCommand">
            <span style="cursor:pointer">
              {{ userStore.realName }} ({{ roleName }})
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main style="background:#f0f2f5;overflow-y:auto">
        <router-view />
      </el-main>
    </el-container>

    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="400px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确认</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { computed, ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '')

const roleMap = {
  RECEPTIONIST: '接待人员', DOCTOR: '医生', NURSE: '护士',
  PHARMACIST: '药师', FINANCE: '财务人员', ADMIN: '系统管理员', MANAGER: '医院管理者'
}
const roleName = computed(() => roleMap[userStore.role] || userStore.role)

const canAccess = (roles) => roles.includes(userStore.role)

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'password') {
    passwordDialogVisible.value = true
  }
}

const passwordDialogVisible = ref(false)
const passwordFormRef = ref(null)
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码' }],
  newPassword: [{ required: true, message: '请输入新密码', min: 6 }],
  confirmPassword: [
    { required: true, message: '请确认新密码' },
    { validator: (rule, value, cb) => value === passwordForm.newPassword ? cb() : cb(new Error('两次密码不一致')) }
  ]
}

const handleChangePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await userStore.changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    ElMessage.success('密码修改成功')
    passwordDialogVisible.value = false
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (e) { /* handled */ }
}
</script>

<style scoped>
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.logo h3 { font-size: 18px; }
.el-menu { border-right: none; }
</style>
