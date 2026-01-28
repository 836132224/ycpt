<template>
  <div class="login">
    <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form">
      <h3 class="title">{{ title }}</h3>
      <el-form-item prop="username">
        <el-input v-model="loginForm.username" type="text" size="large" auto-complete="off" placeholder="账号">
          <template #prefix><svg-icon icon-class="user" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input v-model="loginForm.password" type="password" size="large" auto-complete="off" placeholder="密码"
          @keyup.enter="handleLogin">
          <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <!-- <el-form-item prop="code" v-if="captchaEnabled"> -->
      <el-form-item prop="code" v-if="false">
        <el-input v-model="loginForm.code" size="large" auto-complete="off" placeholder="验证码" style="width: 63%"
          @keyup.enter="handleLogin">
          <template #prefix><svg-icon icon-class="validCode" class="el-input__icon input-icon" /></template>
        </el-input>
        <div class="login-code">
          <img :src="codeUrl" @click="getCode" class="login-code-img" />
        </div>
      </el-form-item>
      <!-- <el-checkbox v-model="loginForm.rememberMe" style="margin:0px 0px 25px 0px;">记住密码</el-checkbox> -->
      <el-form-item style="width:100%;">
        <el-button :loading="loading" size="large" type="primary" style="width:100%;" @click.prevent="handleLogin">
          <span v-if="!loading">登 录</span>
          <span v-else>登 录 中...</span>
        </el-button>
        <div style="float: right;" v-if="register">
          <router-link class="link-type" :to="'/register'">立即注册</router-link>
        </div>
      </el-form-item>
    </el-form>
    <!--  底部  -->
    <div class="el-login-footer">
      <span>Copyright @ 2022 西安巨子生物基因技术股份有限公司 <a href="https://beian.miit.gov.cn" target="_blank">陕ICP备09009629号-1</a>
      </span>
    </div>
  </div>
</template>

<script setup>
import { getCodeImg } from "@/api/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from "@/utils/jsencrypt";
import useUserStore from '@/store/modules/user'
import { ElLoading } from 'element-plus'
import { ElNotification } from 'element-plus'
import {
  getToken,
  setToken,
  removeToken
} from '@/utils/auth'
const title = import.meta.env.VITE_APP_TITLE;
const userStore = useUserStore();
const route = useRoute();
const router = useRouter();
const { proxy } = getCurrentInstance();

const loginForm = ref({
  username: "",
  password: "",
  rememberMe: false,
  code: "",
  uuid: ""
});

const loginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
  password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};

const codeUrl = ref("");
const loading = ref(false);
// 验证码开关
const captchaEnabled = ref(true);
// 注册开关
const register = ref(false);
const redirect = ref(undefined);
const eLoading = ref(false)
watch(route, (newRoute) => {
  redirect.value = newRoute.query && newRoute.query.redirect;
}, { immediate: true });

async function handleLogin () {
  proxy.$refs["loginRef"].validate(valid => {
    if (valid) {
      const form = { username: loginForm.value.username, password: loginForm.value.password }
      userStore.login(form).then(() => {
        const query = route.query;
        console.log(route.query, 'redirect');
        const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
          if (cur !== "redirect") {
            acc[cur] = query[cur];
          }
          return acc;
        }, {});
        const queryString = route.query.redirect.split('?')
        if (queryString.length > 1) {
          const keyValuePairs = queryString[1].split('&');
          keyValuePairs.forEach(pair => {
            const [key, value] = pair.split('=');
            if (key) {
              otherQueryParams[key] = value;
            }
          });
        }
        console.log(otherQueryParams, '路由参数');

        router.push({ path: redirect.value || "/", query: otherQueryParams });
      }).catch(() => {
        loading.value = false;
      });
    } else {

    }
  });
}
onMounted(() => {
  nextTick(() => {
    const res = window.navigator.userAgent.match(/Lark/i)?.[0] === "Lark"
    if (res) {
      console.log('测试飞书登陆跳转');
      eLoading.value = ElLoading.service({
        lock: true,
        text: 'Loading',
        background: 'rgba(0, 0, 0, 0.7)',
      })
      window.h5sdk.error(err => {
        throw ('h5sdk error:', JSON.stringify(err));
      });
      // 通过ready接口确认环境准备就绪后才能调用API
      window.h5sdk.ready(() => {
        console.log("window.h5sdk.ready==========测试测试");
        console.log(window.tt.requestAccess);

        window.tt.requestAccess({
          scopeList: ["contact:user.base:readonly"],
          appID: "cli_a76b450c2fe3100c", // 正式
          // appID: 'cli_a8f5db7e64bfd00d', // 测试
          success: (res) => {
            console.log(res, '飞书测试success');
            userStore.feishuLogin(res).then(() => {
              const query = route.query;
              const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
                if (cur !== "redirect") {
                  acc[cur] = query[cur];
                }
                return acc;
              }, {});
              const queryString = route.query.redirect.split('?')
              console.log(route.query, queryString, '飞书测试');

              if (queryString.length > 1) {
                const keyValuePairs = queryString[1].split('&');
                keyValuePairs.forEach(pair => {
                  const [key, value] = pair.split('=');
                  if (key) {
                    otherQueryParams[key] = value;
                  }
                });
              }
              // ElNotification({
              //   title: 'Prompt',
              //   message: otherQueryParams,
              //   duration: 60000,
              // })
              console.log(otherQueryParams, '路由参数飞书');
              eLoading.value.close()
              router.push({ path: redirect.value || "/", query: otherQueryParams });
              proxy.$message.success('登录成功')
            }).catch((err) => {
              console.log('err===========>', err);
              eLoading.value.close()
            });
          },
          fail: (error) => {
            console.log('fail===========>', error);
            console.log(`requestAccess fail: ${error.errMsg}`);
            ElNotification({
              title: '飞书登录失败',
              message: `错误编码: ${error.errno}, 错误详情: ${JSON.stringify(error)}`,
              duration: 60000,
            })
            proxy.$message.error(error.errMsg)
            eLoading.value.close()
          },
        });
      });
    } else {
      console.log('非飞书环境');
      const query = route.query;
      console.log(route.query, '非飞书环境route.query');
      const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
        if (cur !== "redirect") {
          acc[cur] = query[cur];
        }
        return acc;
      }, {});
      if (!route.query.redirect) {
        router.push({ path: '/index' || "/", });
        return
      }
      const queryString = route.query.redirect.split('?')
      if (queryString.length > 1) {
        const keyValuePairs = queryString[1].split('&');
        keyValuePairs.forEach(pair => {
          const [key, value] = pair.split('=');
          if (key) {
            otherQueryParams[key] = value;
          }
        });
      }
      console.log(otherQueryParams, '非飞书环境路由参数');
      if (otherQueryParams.token) {
        console.log('token存在', otherQueryParams.token);
        setToken(otherQueryParams.token)
      }
      router.push({ path: redirect.value || "/", query: otherQueryParams });
    }
  })
})
function getCode () {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
    if (captchaEnabled.value) {
      codeUrl.value = "data:image/gif;base64," + res.img;
      loginForm.value.uuid = res.uuid;
    }
  });
}

function getCookie () {
  const username = Cookies.get("username");
  const password = Cookies.get("password");
  const rememberMe = Cookies.get("rememberMe");
  loginForm.value = {
    username: username === undefined ? loginForm.value.username : username,
    password: password === undefined ? loginForm.value.password : decrypt(password),
    rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
  };
}

// getCode();
getCookie();
</script>

<style lang='scss' scoped>
.login {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-image: url("../assets/images/login-background.jpg");
  background-size: cover;
}

.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #707070;
}

.login-form {
  border-radius: 6px;
  background: #ffffff;
  width: 400px;
  padding: 25px 25px 5px 25px;

  .el-input {
    height: 40px;

    input {
      height: 40px;
    }
  }

  .input-icon {
    height: 39px;
    width: 14px;
    margin-left: 0px;
  }
}

.login-tip {
  font-size: 13px;
  text-align: center;
  color: #bfbfbf;
}

.login-code {
  width: 33%;
  height: 40px;
  float: right;

  img {
    cursor: pointer;
    vertical-align: middle;
  }
}

.el-login-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 40px;
  width: 100%;
  text-align: center;
  color: #fff;
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}

.login-code-img {
  height: 40px;
  padding-left: 12px;
}
</style>
