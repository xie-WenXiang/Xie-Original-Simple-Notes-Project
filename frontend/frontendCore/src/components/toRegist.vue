<script setup>
import {ref} from 'vue'

const registExists = ref(true)

const userForm = ref({
    username:"",
    password:"",
    passwordAgain:"",
})

const registForm = ref(null)
const loading = ref(false)

import {userData} from '../stores/StoreUser'
const useUserData = userData();
import {useRouter} from 'vue-router'
const router = useRouter();
import {ElMessage} from 'element-plus';
import {User,Lock} from "@element-plus/icons-vue";



const validConfirm = (rule,value,callback)=>{
    if(value!=userForm.value.password){
        callback(new Error("两次密码输入不一致"))
    }else{
        callback()
    }
}
/*
注意1:
Element Plus 的 validator是同步调用的
userForm必须是ref，这是安全的，保证值在每一刻都相等
注意2：三个参数必须全写
注意3：validConfirm函数必须写在rules的前面
*/
/*
rule是element自带的属性，规则
value是element自带的值，返回的是对应prop的字段值
callback是element自带的方法，验证通过调用，反之new Error()
*/

const rules = {
    username:[
        {required:true,message:"",trigger:'blur'},
        {min:3,max:20,message:"用户名长度为3-20个字符",trigger:'blur'},
        { 
        pattern: /^[\u4e00-\u9fa5a-zA-Z0-9!@#$%^&*()_+\-=\[\]{}|;:'",.<>?/~]+$/, 
        message: "用户名只能包含汉字、英文、数字和常见符号", 
        trigger: 'blur' 
        },
    ],
    password:[
        {required:true,message:"",trigger:'blur'},
        {min:9,max:20,message:"密码长度为9-20个字符",trigger:"blur"},
        {
        pattern: /^(?=.*[a-zA-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{}|;:'",.<>?/~])[a-zA-Z\d!@#$%^&*()_+\-=\[\]{}|;:'",.<>?/~]+$/,
        message: "密码必须包含字母、数字和特殊符号", 
        trigger: "blur"
        },
    ],
    passwordAgain:[
        {required:true,message:"",trigger:'blur'},
        {validator:validConfirm,trigger:"blur"},
    ],
}


const handleRegist = async()=>{
    if(!registForm.value) return;

    const valid = await registForm.value.validate();
    if(!valid) return;

    loading.value = true;

    try{
        const result = await useUserData.regist(userForm.value.username,userForm.value.password);
        if(result.success){
            ElMessage.success("注册成功，请登录");
            router.push("/toLogin");
        }else{
            ElMessage.error(result.message);
        }

    }finally{
        loading.value = false
    }


}

const goToLogin = ()=>{
    router.push('/toLogin')
}


</script>

<template>
  
<div class="regist-container">
        <el-card class="regist-card">
            <template #header>
                <div>
                    <div class="title-header">
                        <h2>墨染花笺文的笔记</h2>
                        <img src="../assets/logoNew.jpeg" alt="logo" class="logo" v-if="registExists" >

                    </div>
                    <div class="font-title">
                        <p class="regist1">注册区域：</p>

                        <span class="font-logo">
                        墨染花笺文
                        </span>
                    </div>
                    
             
                </div>
            </template>



            <el-form
            :rules="rules"
            :model="userForm"
            ref="registForm"
            @submit.prevent="handleRegist"
            class="regist-form"
            >
                <el-form-item prop="username">
                    <!--prop是关联rules验证字段-->
                    <el-input
                    v-model="userForm.username"
                    placeholder="请输入用户名"
                    size="large"
                    :prefix-icon="User"
                    @keyup.enter="handleRegist"
                    clearable
                    />
                </el-form-item>

                <el-form-item prop="password">
                    <el-input
                    v-model="userForm.password"
                    placeholder="请输入密码"
                    size="large"
                    :prefix-icon="Lock"
                    show-password
                    @keyup.enter="handleRegist"
                    clearable
                    />
                </el-form-item>

                <el-form-item prop="passwordAgain">
                    <el-input
                    v-model="userForm.passwordAgain"
                    placeholder="请再次输入密码"
                    size="large"
                    :prefix-icon="Lock"
                    show-password
                    @keyup.enter="handleRegist"
                    clearable
                    />
                </el-form-item>

                <el-form-item>
                    <el-button
                    type="warning"
                    size="large"
                    style="width:100%"
                    :loading="loading"
                    @click="handleRegist"
                    round
                    >
                    {{ loading?'注册中':'注册' }}
                    </el-button>
                </el-form-item>

                <div>
                    <el-link 
                    style="margin-left:300px;text-decoration: underline;color:rgba(51, 204, 204, 0.9)"
                    @click="goToLogin"
                    >
                    返回登录
                    </el-link>
                    
                </div>
        
            </el-form>
            
    </el-card>
</div>

</template>

<style scoped>


    @import url('https://fonts.loli.net/css2?family=Long+Cang&display=swap');
    @import url('https://fonts.loli.net/css2?family=ZCOOL+XiaoWei&display=swap');
    @import url('https://fonts.loli.net/css2?family=Ma+Shan+Zheng&display=swap');
    @import url('https://fonts.loli.net/css2?family=Liu+Jian+Mao+Cao&display=swap');


    .regist-container{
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

    .regist-card{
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
        /* 左右分布 */
        justify-content: space-between;

    }

    .title-header h2{
        color: #303133;
        margin-bottom: 8px;
        font-size: 26px;
        font-family: 'Ma Shan Zheng', cursive;
        white-space: nowrap; 

    }

    .logo {
        width: 60px;
        height: 60px;
    }

    .font-title{
        display:flex;
        justify-content: flex-end;
    }


    .font-logo{
        color:black;
        font-family:'Liu Jian Mao Cao', cursive;
        font-size: 18px;
        font-weight: 200;
        white-space: nowrap; 
        margin-top:10px;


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

    .regist1{
        margin-right:200px;
        color: #909399;
        font-size: 16px;
    }

    .regist-form {
        margin-top: 5px;
        margin-bottom:30px;
    }


</style>