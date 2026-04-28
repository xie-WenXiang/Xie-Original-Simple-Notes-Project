<script setup>
import {ref,reactive,onMounted} from 'vue'
const logoExists = ref(true);

const userForm = reactive({
    username:'',
    password:''
})
/*表单数据*/

const rules = {
    username:[
        {required:true,message:"",trigger:'blur'},
        {min:3,max:20,message:"用户名长度为3-20个字符",trigger:'blur'},
    ],
    password:[
        {required:true,message:"",trigger:'blur'},
        {min:9,max:20,message:"密码长度为9-20个字符",trigger:"blur"},
    ]
}
/*验证规则：
字段:[{规则1},{规则2}]

验证规则属性：
required  必填
min  最小长度
max  最大长度
type  格式
pattern  正则表达式
validator  自定义验证函数

message  错误提示信息
trigger  触发条件
*/

const loginForm = ref(null)
/*表单赋值ref时，这里的loginForm就绑定了表单，不为null*/
const loading = ref(false)
/*按钮的 加载与加载中 属性*/
const usernameStorage = ref(false)
/*相对用户来说，这个是保存用户记录浏览器登录状态，true选择记住，下次自动填充用户名*/
import {userData} from '../stores/StoreUser'
const useUserData = userData()

import {ElMessage} from 'element-plus'
import {useRouter} from 'vue-router'
const router = useRouter()

const handleLogin = async()=>{
    if(!loginForm.value) return;

    const valid = await loginForm.value.validate()
    /*validate这是element-plus自带的方法，用于触发表单验证rules*/
    if(!valid) return;

    loading.value = true

    try{
        const result = await useUserData.login(userForm.username,userForm.password)
        if(result.success){
            if(usernameStorage.value){
                localStorage.setItem('usernameSaved',userForm.username)
            }else{
                localStorage.removeItem('usernameSaved')
            }

            ElMessage.success("登录成功");
            router.push('/');
        }else{
            ElMessage.error(result.message)
        }
    }finally{
        loading.value = false;
    }

}

import {User,Lock} from "@element-plus/icons-vue"

const goToRegist = ()=>{
    router.push("/toRegist")
}

onMounted(()=>{
    const name = localStorage.getItem('usernameSaved')
    if(name){
        userForm.username = name;
        usernameStorage.value = true
    }
})

</script>

<template>
    <div class="login-container">
        
        <el-card class="login-card">
            <template #header>
                <div>
                    <div class="title-header">
                        <h2>墨染花笺文的笔记</h2>
                        <img src="../assets/logoNew.jpeg" alt="logo" class="logo" v-if="logoExists" >
                        <!--alt属性是当图片无法显示时的代替文本-->
                    </div>

                    <div class="title2-header">
                        <span class="font-ps">
                            <i>ps：作者姓谢，墨染花笺文是作者的笔名</i><br>
                            <i>(如果可以，请记住我的名字哦)</i>
                        </span>

                        <span 
                        class="font-logo">
                            墨染花笺文
                        </span>

                    </div>
                    
                    <p class="login1">请登录你的账户：</p>
                </div>
            </template>
        

            <el-form
            :rules="rules"
            :model="userForm"
            ref="loginForm"
            @submit.prevent="handleLogin"
            class="login-form"
            >
            <!--
            :rules="rules"  验证规则
            ref="loginForm"  给表单取名
            @submit.prevent="handleLogin"  提交表单的同时页面不会刷新(数据不会丢失)   
            -->
                <el-form-item prop="username">
                    <!--prop是关联rules验证字段-->
                    <el-input
                    v-model="userForm.username"
                    placeholder="用户名"
                    size="large"
                    :prefix-icon="User"
                    @keyup.enter="handleLogin"
                    clearable
                    />  
                </el-form-item>

                <el-form-item prop="password">
                    <el-input
                    v-model="userForm.password"
                    placeholder="密码"
                    size="large"
                    :prefix-icon="Lock"
                    show-password
                    @keyup.enter="handleLogin"
                    clearable
                    />
                </el-form-item>
                <!--
                size  输入框大小
                :prefix-icon  前缀图标
                show-password  显示或者隐藏密码
                @keyup.enter="handleLogin"  回车键调用事件
                clearable  一键清除功能
                -->

                <el-form-item>
                    <el-button
                    type="warning"
                    size="large"
                    style="width:100%"
                    :loading="loading"
                    @click="handleLogin"
                    round
                    >
                    {{ loading?'登录中':'登录' }}
                    </el-button>
                </el-form-item>

                <div class="form-option">
                    <el-checkbox v-model="usernameStorage" style="color:rgba(51, 204, 204, 0.9)">
                    记住用户名
                    </el-checkbox>

                    <el-link 
                    style="margin-left:225px;text-decoration: underline;color:rgba(51, 204, 204, 0.9)"
                    @click="goToRegist"
                    class="alink"
                    >
                    去注册
                    </el-link>
                    
                </div>

            </el-form>

            <div class="version">
                <span class="font-logo">墨</span>
                <span class="version-font"><i>version:1.1.0v</i></span>
            </div>

        </el-card>

    </div>
  

</template>

<style scoped>

    /*
    flex布局常用属性：
    display: flex​ - 开启flex布局 - flex,grid(网格)
    justify-content​ - 水平排列（主轴） - center(居中),space-between(两端)
    align-items​ - 垂直对齐（交叉轴） - center(居中)
    flex-direction​ - 排列方向 - row(左到右),column(上到下)
    */

    @import url('https://fonts.loli.net/css2?family=Long+Cang&display=swap');
    @import url('https://fonts.loli.net/css2?family=ZCOOL+XiaoWei&display=swap');
    @import url('https://fonts.loli.net/css2?family=Ma+Shan+Zheng&display=swap');
    @import url('https://fonts.loli.net/css2?family=Liu+Jian+Mao+Cao&display=swap');

    .login-container{
        display: flex;
        justify-content: center;
        align-items: center;
        min-height: 100vh;
        /*
        vh是百分比单位
        */
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        /*
        渐变色：
        linear-gradient 创建线性渐变背景
        参数：
        135deg 135度渐变角度，从左下到右上的对角线
        起始颜色--开始位置--终止颜色--终止位置
        */
        padding: 20px;
    }

    .login-card{
        width: 420px;
        border-radius: 12px;
        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
        /*
        box-shadow  创建柔和阴影
        参数：
        阴影偏移x，y坐标，模糊半径，颜色+透明度
        */
        overflow: hidden;
    }

    .title-header{
        display: flex;               
        justify-content: space-between; 
        /* 左右分布 */
    }

    .title-header h2{
        color: #303133;
        margin-bottom: 8px;
        font-size: 26px;
        font-family: 'Ma Shan Zheng', cursive;
    }

    .title2-header{
        display:flex;
    }

    .font-logo{
        color:black;
        font-family:'Liu Jian Mao Cao', cursive;
        font-size: 18px;
        font-weight: 200;
        margin-left:50px;
        margin-top:10px;
        margin-right:5px;

        background: linear-gradient(
        45deg,
        #5f3563, #ff9900,
        #0000ff, #9900ff, #ff00ff
        );
        /*渐变背景(不会动)：
        参数：渐变角度+颜色(顺序)
        */
        background-size: 400% 100%;
        /*让背景是容器的4倍大小，动画可以通过改变位置来制造流动效果*/
        background-clip: text;
        /*将背景裁剪到文本内部*/
        color: transparent;
        /*文字透明效果*/
        
        
        animation: rainbow 3s linear infinite;
        /*定义动画
        参数：动画名称，总时长，匀速，循环
        */
    }

    @keyframes rainbow {
        0% { background-position: 0% 50%; }
        100% { background-position: 400% 50%; }
    }
    /*定义动画序列
    参数：进度% {背景图片位置：水平位置 垂直位置}
    */

    .logo {
        width: 60px;
        height: 60px;
        margin-bottom: 0px;
        float: right;
        margin-left: 15px;
    }


    .font-ps{
        color: #399645;
        font-size: 15px;
        font-family: 'Ma Shan Zheng', cursive;   
        white-space: nowrap; 
        /*禁止换行*/
    }


    .login1{
        color: #909399;
        font-size: 16px;
    }


    .login-form {
        margin-top: 5px;
        margin-bottom:30px;
    }

    .form-option{
        display:flex;
        margin-top:10px;
        margin-bottom:20px;
        
    }
    .version{
        margin-top:-20px;
    }
    
    .version-font{
        font-size: 17px;
        font-weight: 200;
        font-family: cursive;

        background: linear-gradient(
        45deg,
        #9900ff, #ff00ff
        );

        background-clip: text;
        /*将背景裁剪到文本内部*/
        color: transparent;
        /*文字透明效果*/
        
    }

    .alink{
    white-space: nowrap; 
    }

</style>