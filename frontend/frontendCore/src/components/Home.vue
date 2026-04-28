<script setup>
import {userData} from '../stores/StoreUser'
const useUserData = userData()
import {ref,onMounted,computed} from 'vue'

import {useRouter} from 'vue-router'
const router = useRouter()
const goToLogin = ()=>{
    router.push('/toLogin')
}

import {Document,Search} from '@element-plus/icons-vue'
import {ElMessage,ElMessageBox} from 'element-plus'

import {noteData} from '../stores/StoreNote'
const useNoteData = noteData();

const goToNotes = ()=>{
    router.push("/ToNoteList")
}

const goToSearch = ()=>{
    router.push('/ToSearchPage')
}

const noteCount = ref(0)
const username = ref(null)

onMounted(()=>{
    loadUserData();
    getUsername();
})

const loadUserData = async()=>{
    try{
        const result = await useNoteData.getMyNoteCount();
        if(result.success){
            noteCount.value = result.data
        }else{
            noteCount.value = 0
        }

    }catch(error){

    }
}



const goToUnlogin = async()=>{
    try{
        await ElMessageBox.confirm("确定要退出登录吗？","提示",{
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        })
        await useUserData.unlogin();

    }catch(error){

    }
}

const getUsername = async()=>{
    try{
        username.value = await useUserData.getUsername();
    }catch(error){
        
    }
}
</script>

<template>
  <div class="home-container">
    <el-container>
        <el-header>
            <div class="header-container">

                <h1 class="header-title">
                    墨染花笺文的笔记
                </h1>
                <span class="font-logo">墨染花笺文</span>
                <el-link
                class="header-link"
                @click="goToUnlogin"
                >
                    退出登录
                </el-link>
            </div>
        </el-header>


        <el-main>
            <div class="main">
                <el-card class="main-card">
                    <template #header>
                            <span class="font welcome" shadow="hover" style="font-size:18px;">
                                欢迎回来，用户<i>{{username}}</i>
                            </span>  
                    </template>

                    <div class="main-bodyPre">
                        <div class="main-body">
                            <el-card class="main-body-card" shadow="never" @click="goToNotes" >
                                <el-icon :size="20" color="#409EFF"><Document /></el-icon>                            
                                <h3 class="font">我的笔记</h3>
                                <p class="font" style="font-size:18px;">创建、管理你的笔记</p>
                            </el-card>

                            <el-card class="main-body-card" shadow="never" @click="goToSearch">
                                <el-icon :size="20" color="#E6A23C"><Search /></el-icon>
                                <h3 class="font">搜索笔记</h3>
                                <p class="font" style="font-size:18px;">查找你的知识记录</p>
                            </el-card>
                        </div>
                        
                        <div class="main-right">
                            <el-divider>
                                <h3 class="font" style="white-space: nowrap; ">笔记统计</h3>
                            </el-divider>
                            <!--下划线-->

                            <el-row :gutter="20">
                                <!--行容器  :gutter="20"表示列间距为 20px-->
                                <el-col :span="24">
                                    <!--
                                    列容器  :span="24"表示占据 24 等份中的 24 份
                                    Element Plus 的栅格系统是 24 分栏
                                    -->
                                    <div class="stat-item">
                                        <span>
                                            <span class="font" style="font-size: 17px;margin-left:20px">笔记总数</span>
                                            <span class="stat-value">{{ noteCount }}</span>
                                        </span>
                                    </div>
                                </el-col>
                            </el-row>
                        </div>
                    </div>

                </el-card>
            </div>

        </el-main>


        <el-footer></el-footer>
    </el-container>
    <!--container header+main+footer是组合垂直布局容器-->
  </div>

</template>

<style scoped>
    @import url('https://fonts.loli.net/css2?family=Long+Cang&display=swap');
    @import url('https://fonts.loli.net/css2?family=ZCOOL+XiaoWei&display=swap');
    @import url('https://fonts.loli.net/css2?family=Ma+Shan+Zheng&display=swap');
    @import url('https://fonts.loli.net/css2?family=Liu+Jian+Mao+Cao&display=swap');

    .home-container{
        min-height: 100vh;
        background: linear-gradient(135deg, #8bb9ea 0%, #c396f1 100%);
    }

    .header-container{
        display:flex;
        align-items:center;
        justify-content: space-between;
        height:60px;
        border-bottom:3px solid #e0bbf1;
        background-color: rgb(223, 212, 232);
        padding: 0 20px;
        box-shadow: 0 8px 32px rgba(161, 59, 196, 0.2);
        border-radius: 10px; 
    }

    .header-title{
        
        font-family: 'Ma Shan Zheng', cursive;
        color:#4968f4;
        opacity: 0.8; 
        white-space: nowrap; 

    }

    .font{
        font-family: 'ZCOOL Xiao Wei',cursive;
        color: #686f7d;
    }

    .welcome{
        display:flex;
        justify-content: center;
        white-space: nowrap;
        margin-left:-30px;
    }

    
    .font-logo{
        color:black;
        font-family:'Liu Jian Mao Cao', cursive;
        font-size: 18px;
        font-weight: 200;
        margin-left:-970px;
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

    .header-link{
        text-decoration: underline;
        color:rgba(12, 120, 204, 0.9);
        justify-content: flex-end;
        white-space: nowrap; 
    }

    .main{
        max-width: 1200px;
        margin:auto;
        padding: 0 20px;
    }

    .main-card{
        border-radius: 10px; 
        shadow:"hover"      
    
    }

    
    .main-bodyPre{
        display: flex;
        gap: 20px;
        align-items: flex-start;
        /*所有子元素从容器顶部开始排列*/
        justify-content: space-between;
    }

    .main-body{
        display: flex;
        align-items: flex-start;
        /*所有子元素从容器顶部开始排列*/
        width:800px
    }

    .main-body-card{
        margin-top:20px;
        margin-left:30px;
        padding: 20px 30px;
        text-align: center;
        padding: 15px;
        cursor: pointer;
        /*改变鼠标光标为手型，表示元素可点击*/
        transition: all 0.3s ease;
        /*为所有CSS属性变化添加0.3秒的平滑过渡动画*/
        border: 2px solid transparent;
        /*边框透明*/
        width:250px;
        height:200px;
    }


    .main-right{
        flex: 1;  /* 新增：占据剩余空间 */
    }

    .stat-item {
        padding: 15px;
        background-color: #c5dcf4;
        border-radius: 8px;
        max-height: 30px; 
        }

    .stat-value {
        font-size: 18px;
        font-weight: bold;
        color: #409EFF;
        margin-left:100px
    }

</style>