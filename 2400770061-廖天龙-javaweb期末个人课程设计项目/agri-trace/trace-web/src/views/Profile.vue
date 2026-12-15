<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2>个人中心</h2>
        <div class="subtitle">维护个人资料与账号密码</div>
      </div>
    </div>

    <div class="profile-grid">
      <div class="card">
        <div class="card-title">基本资料</div>
        <div class="profile-head">
          <div class="big-avatar">{{ (form.realName || userInfo.username || 'U').slice(0, 1) }}</div>
          <div>
            <div class="uname">{{ userInfo.username }}</div>
            <el-tag effect="plain" size="small">{{ userInfo.roleName }}</el-tag>
          </div>
        </div>

        <el-form ref="profileRef" :model="form" :rules="profileRules" label-width="90px">
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model.trim="form.realName" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model.trim="form.phone" maxlength="11" />
          </el-form-item>
          <el-form-item label="所属机构">
            <el-input v-model.trim="form.orgName" />
          </el-form-item>
          <el-form-item label="头像">
            <ImageUpload v-model="form.avatar" :limit="1" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存资料</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="card">
        <div class="card-title">修改密码</div>
        <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="90px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwdForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="savingPwd" @click="savePassword">修改密码</el-button>
          </el-form-item>
        </el-form>

        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="修改密码后需要重新登录"
          description="系统采用 JWT 无状态认证，密码变更后建议立即退出并重新登录。"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { ElMessage } from 'element-plus'
import { mapState } from 'vuex'
import { updateProfile, changePassword } from '@/api/user'
import ImageUpload from '@/components/ImageUpload.vue'

export default {
  name: 'Profile',
  components: { ImageUpload },
  data() {
    const validateConfirm = (rule, value, callback) => {
      if (value !== this.pwdForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    return {
      savingProfile: false,
      savingPwd: false,
      form: { realName: '', phone: '', orgName: '', avatar: '' },
      pwdForm: { oldPassword: '', newPassword: '', confirmPassword: '' },
      profileRules: {
        realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
        phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
      },
      pwdRules: {
        oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, max: 32, message: '长度 6-32 位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请再次输入新密码', trigger: 'blur' },
          { validator: validateConfirm, trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    ...mapState(['userInfo'])
  },
  created() {
    this.form = {
      realName: this.userInfo.realName || '',
      phone: this.userInfo.phone || '',
      orgName: this.userInfo.orgName || '',
      avatar: this.userInfo.avatar || ''
    }
  },
  methods: {
    saveProfile() {
      this.$refs.profileRef.validate(async valid => {
        if (!valid) return
        this.savingProfile = true
        try {
          await updateProfile(this.form)
          await this.$store.dispatch('fetchUserInfo')
          ElMessage.success('资料已更新')
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.savingProfile = false
        }
      })
    },
    savePassword() {
      this.$refs.pwdRef.validate(async valid => {
        if (!valid) return
        this.savingPwd = true
        try {
          await changePassword({
            oldPassword: this.pwdForm.oldPassword,
            newPassword: this.pwdForm.newPassword
          })
          ElMessage.success('密码修改成功，请重新登录')
          await this.$store.dispatch('logout')
          this.$router.replace('/login')
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.savingPwd = false
        }
      })
    }
  }
}
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 16px;
  align-items: start;
}

@media (max-width: 1000px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 18px;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 18px;
  margin-bottom: 18px;
  border-bottom: 1px dashed var(--agri-border);
}

.big-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--agri-primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 600;
}

.uname {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 6px;
}
</style>
